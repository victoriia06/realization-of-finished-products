package ru.lab.finishedgoods.web.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.web.Response;
import ru.lab.finishedgoods.web.observer.ObservableCustomerRepository;
import ru.lab.finishedgoods.web.view.CustomerFormView;
import ru.lab.finishedgoods.web.view.CustomerFormData;

public final class AddCustomerController {
    private final ObservableCustomerRepository repository;
    private final CustomerFormView view;
    private final String token = UUID.randomUUID().toString();

    public AddCustomerController(ObservableCustomerRepository repository, CustomerFormView view) {
        this.repository = repository;
        this.view = view;
    }

    public Response show() {
        return new Response(200, renderForm(new CustomerFormData("", "", "", ""), ""));
    }

    public Response add(String body) throws IOException {
        Map<String, String> fields;

        try {
            fields = parseForm(body);
        } catch (IllegalArgumentException exception) {
            return new Response(400,
                    renderForm(new CustomerFormData("", "", "", ""), "Некорректные данные формы."));
        }

        CustomerFormData data = new CustomerFormData(
                fields.getOrDefault("name", ""),
                fields.getOrDefault("address", ""),
                fields.getOrDefault("phone", ""),
                fields.getOrDefault("contactPerson", ""));
        if (!token.equals(fields.get("token"))) {
            return new Response(403, renderForm(data, "Откройте форму заново."));
        }

        try {
            // Конструктор из ЛР1 требует положительный ID. Репозиторий заменит его новым.
            Customer customer = new Customer(
                    1L, data.name(), data.address(), data.phone(), data.contactPerson());
            Customer added = repository.add(customer);
            return new Response(201, view.success("Покупатель добавлен", "Присвоен ID: " + added.getCustomerId()));
        } catch (IllegalArgumentException exception) {
            return new Response(400, renderForm(data, exception.getMessage()));
        } catch (IOException exception) {
            exception.printStackTrace();
            return new Response(500, renderForm(data, "Не удалось сохранить покупателя."));
        }
    }

    private String renderForm(CustomerFormData data, String error) {
        return view.render("Добавление покупателя", "", "/customers/add", data, error, token);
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
