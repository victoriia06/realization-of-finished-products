package ru.lab.finishedgoods.web.observer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;
import ru.lab.finishedgoods.repository.CustomerRepository;
import ru.lab.finishedgoods.repository.CustomerRepositoryDecorator;
import ru.lab.finishedgoods.repository.CustomerSort;

public final class ObservableCustomerRepository {
    private final CustomerRepository repository;
    private final List<CustomerObserver> observers = new ArrayList<>();

    public ObservableCustomerRepository(CustomerRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public CustomerRepository createListRepository(String filter, CustomerSort sort) {
        return new CustomerRepositoryDecorator(repository, filter, sort);
    }

    public void subscribe(CustomerObserver observer) {
        Objects.requireNonNull(observer);
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(CustomerObserver observer) {
        observers.remove(observer);
    }

    public List<ShortCustomer> getShortList(int limit, int offset) throws IOException {
        return repository.getShortList(limit, offset);
    }

    public Customer add(Customer customer) throws IOException {
        return repository.add(customer);
    }

    public boolean replaceById(long customerId, Customer customer) throws IOException {
        List<Customer> customers = repository.getAllSortedByName();
        if (customers.stream().noneMatch(existing -> existing.getCustomerId() == customerId)) {
            return false;
        }
        boolean duplicate = customers.stream()
                .anyMatch(existing -> existing.getCustomerId() != customerId
                        && existing.hasSameData(customer));
        if (duplicate) {
            throw new IllegalArgumentException("Покупатель с такими данными уже существует.");
        }
        return repository.replaceById(customerId, customer);
    }

    public boolean deleteById(long customerId) throws IOException {
        return repository.deleteById(customerId);
    }

    public int count() throws IOException {
        return repository.count();
    }

    // Не возвращает клиента: результат передаётся подписчикам через update().
    public void requestById(long customerId) throws IOException {
        Optional<Customer> customer = repository.findById(customerId);
        notifyObservers(customer);
    }

    private void notifyObservers(Optional<Customer> customer) {
        for (CustomerObserver observer : List.copyOf(observers)) {
            observer.update(customer);
        }
    }
}
