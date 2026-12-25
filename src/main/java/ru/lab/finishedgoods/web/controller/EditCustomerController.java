package ru.lab.finishedgoods.web.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.web.Response;
import ru.lab.finishedgoods.web.observer.CustomerObserver;
import ru.lab.finishedgoods.web.observer.ObservableCustomerRepository;
import ru.lab.finishedgoods.web.view.CustomerFormData;
import ru.lab.finishedgoods.web.view.CustomerFormView;
import ru.lab.finishedgoods.web.view.Html;

public final class EditCustomerController implements CustomerObserver {
    private final ObservableCustomerRepository repository;
    private final CustomerFormView view;
    private final String token = UUID.randomUUID().toString();
    private Optional<Customer> customer = Optional.empty();

    public EditCustomerController(ObservableCustomerRepository repository, CustomerFormView view) {
        this.repository = repository;
        this.view = view;
    }

    @Override
    public void update(Optional<Customer> customer) {
        this.customer = customer;
    }

    public Response show(String rawId) throws IOException {
        long id;
        try {
            id = parseId(rawId);
        } catch (IllegalArgumentException exception) {
            return new Response(400, Html.message("Некорректный ID покупателя"));
        }

        customer = Optional.empty();
        repository.subscribe(this);
        try {
            repository.requestById(id);
        } finally {
            repository.unsubscribe(this);
        }

        if (customer.isEmpty()) {
            return new Response(404, Html.message("Покупатель не найден"));
        }

        Customer found = customer.orElseThrow();
        CustomerFormData data = new CustomerFormData(
                found.getName(), found.getAddress(), found.getPhone(), found.getContactPerson());
        return new Response(200, renderForm(id, data, ""));
    }

    public Response edit(String rawId, String body) throws IOException {
        long id;
        Map<String, String> fields;
        try {
            id = parseId(rawId);
            fields = parseForm(body);
        } catch (IllegalArgumentException exception) {
            return new Response(400, Html.message("Некорректные данные запроса"));
        }

        CustomerFormData data = new CustomerFormData(
                fields.getOrDefault("name", ""),
                fields.getOrDefault("address", ""),
                fields.getOrDefault("phone", ""),
                fields.getOrDefault("contactPerson", ""));
        if (!token.equals(fields.get("token"))) {
            return new Response(403, renderForm(id, data, "Откройте форму заново."));
        }

        try {
            Customer replacement = new Customer(
                    id, data.name(), data.address(), data.phone(), data.contactPerson());

            if (!repository.replaceById(id, replacement)) {
                return new Response(404, Html.message("Покупатель не найден"));
            }

            return new Response(200, view.success("Изменения сохранены", "ID покупателя: " + id));
        } catch (IllegalArgumentException exception) {
            return new Response(400, renderForm(id, data, exception.getMessage()));
        } catch (IOException exception) {
            exception.printStackTrace();
            return new Response(500, renderForm(id, data, "Не удалось сохранить изменения."));
        }
    }

    private String renderForm(long id, CustomerFormData data, String error) {
        return view.render("Редактирование покупателя", "ID: " + id, actionUrl(id), data, error, token);
    }

    private long parseId(String rawId) {
        long id = Long.parseLong(rawId);
        Customer.validateCustomerId(id);
        return id;
    }

    private String actionUrl(long id) {
        return "/customers/" + id + "/edit";
    }

    private Map<String, String> parseForm(String body) {
        Map<String, String> fields = new HashMap<>();

        for (String part : body.split("&", -1)) {
            String[] pair = part.split("=", 2);
            if (pair.length != 2) {
                throw new IllegalArgumentException("Invalid form");
            }

            String name = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
            String value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8).trim();
            if (fields.putIfAbsent(name, value) != null) {
                throw new IllegalArgumentException("Duplicate form field");
            }
        }

        return fields;
    }
}
