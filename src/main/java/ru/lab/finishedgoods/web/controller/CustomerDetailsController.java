package ru.lab.finishedgoods.web.controller;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.web.Response;
import ru.lab.finishedgoods.web.observer.CustomerObserver;
import ru.lab.finishedgoods.web.observer.ObservableCustomerRepository;
import ru.lab.finishedgoods.web.view.CustomerDetailsView;
import ru.lab.finishedgoods.web.view.Html;

public final class CustomerDetailsController implements CustomerObserver {
    private final ObservableCustomerRepository repository;
    private final CustomerDetailsView view;
    private Optional<Customer> customer = Optional.empty();

    public CustomerDetailsController(
            ObservableCustomerRepository repository, CustomerDetailsView view) {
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
            id = Long.parseLong(rawId);
            Customer.validateCustomerId(id);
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
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("ID", Long.toString(found.getCustomerId()));
        fields.put("Название", found.getName());
        fields.put("Адрес", found.getAddress());
        fields.put("Телефон", found.getPhone());
        fields.put("Контактное лицо", found.getContactPerson());
        return new Response(200, view.render(fields));
    }
}
