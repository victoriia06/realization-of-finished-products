package ru.lab.finishedgoods.web.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.repository.CustomerRepository;
import ru.lab.finishedgoods.repository.CustomerSort;
import ru.lab.finishedgoods.web.Response;
import ru.lab.finishedgoods.web.observer.ObservableCustomerRepository;
import ru.lab.finishedgoods.web.view.CustomerRow;
import ru.lab.finishedgoods.web.view.Html;
import ru.lab.finishedgoods.web.view.MainView;

public final class MainController {
    private static final int PAGE_SIZE = 5;
    private final ObservableCustomerRepository repository;
    private final MainView view;
    private final String token = UUID.randomUUID().toString();

    public MainController(ObservableCustomerRepository repository, MainView view) {
        this.repository = repository;
        this.view = view;
    }

    public Response index(String query) throws IOException {
        ListQuery options;
        try {
            options = parseQuery(query);
        } catch (IllegalArgumentException exception) {
            return new Response(400, Html.message("Некорректные параметры списка"));
        }

        // Декоратор из ЛР2 используется только для чтения списка.
        CustomerRepository listRepository =
                repository.createListRepository(options.filter(), options.sort());
        int count = listRepository.count();
        int pages = Math.max(1, (int) Math.ceil(count / (double) PAGE_SIZE));
        int page = Math.min(options.page(), pages);
        int offset = (page - 1) * PAGE_SIZE;

        List<CustomerRow> rows =
                listRepository.getShortList(PAGE_SIZE, offset).stream()
                        .map(customer -> new CustomerRow(
                                customer.getCustomerId(),
                                customer.getName(),
                                customer.getPhone(),
                                "/customers/" + customer.getCustomerId(),
                                "/customers/" + customer.getCustomerId() + "/edit",
                                "/customers/" + customer.getCustomerId() + "/delete?" + queryString(page, options.filter(), options.sort())))
                        .toList();

        String previousUrl = page > 1 ? "/customers?" + queryString(page - 1, options.filter(), options.sort()) : "";
        String nextUrl = page < pages ? "/customers?" + queryString(page + 1, options.filter(), options.sort()) : "";

        return new Response(200, view.render(rows, count, page, pages, previousUrl, nextUrl, token, options.filter(), options.sort().name()));
    }

    public Response delete(String rawId, String query, String body) throws IOException {
        long id;
        ListQuery options;
        try {
            id = Long.parseLong(rawId);
            Customer.validateCustomerId(id);
            options = parseQuery(query);
        } catch (IllegalArgumentException exception) {
            return new Response(400, Html.message("Некорректный ID или параметры списка"));
        }

        // В форме удаления передаётся только один параметр — UUID-токен.
        if (!("token=" + token).equals(body)) {
            return new Response(403, Html.message("Откройте список покупателей заново"));
        }

        if (!repository.deleteById(id)) {
            return new Response(404, Html.message("Покупатель не найден"));
        }

        // После POST браузер запросит список заново методом GET.
        return Response.redirect("/customers?" + queryString(options.page(), options.filter(), options.sort()));
    }

    private ListQuery parseQuery(String query) {
        Map<String, String> parameters = new HashMap<>();
        if (query != null && !query.isEmpty()) {
            for (String part : query.split("&", -1)) {
                String[] pair = part.split("=", 2);
                if (pair.length != 2) {
                    throw new IllegalArgumentException("Invalid query");
                }
                String name = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
                if ((!name.equals("page") && !name.equals("filter") && !name.equals("sort"))
                        || parameters.putIfAbsent(name, value) != null) {
                    throw new IllegalArgumentException("Invalid query parameter");
                }
            }
        }

        int page = Integer.parseInt(parameters.getOrDefault("page", "1"));
        if (page < 1) {
            throw new IllegalArgumentException("Invalid page");
        }
        String filter = parameters.getOrDefault("filter", "").strip();
        CustomerSort sort = CustomerSort.valueOf(
                parameters.getOrDefault("sort", CustomerSort.ID_ASC.name()));
        return new ListQuery(page, filter, sort);
    }

    private String queryString(int page, String filter, CustomerSort sort) {
        return "page=" + page
                + (filter.isEmpty() ? "" : "&filter=" + URLEncoder.encode(filter, StandardCharsets.UTF_8))
                + (sort == CustomerSort.ID_ASC ? "" : "&sort=" + sort.name());
    }

    private record ListQuery(int page, String filter, CustomerSort sort) {}
}
