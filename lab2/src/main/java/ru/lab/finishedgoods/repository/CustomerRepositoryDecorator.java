package ru.lab.finishedgoods.repository;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.CustomerMapper;
import ru.lab.finishedgoods.ShortCustomer;

public class CustomerRepositoryDecorator implements CustomerRepository {

    private final CustomerRepository repository;
    private final String filter;
    private final CustomerSort sort;

    public CustomerRepositoryDecorator(
            CustomerRepository repository, String filter, CustomerSort sort) {

        this.repository = Objects.requireNonNull(repository);

        this.filter = filter == null ? "" : filter.strip().toLowerCase(Locale.ROOT);

        this.sort = Objects.requireNonNull(sort);
    }

    // Получение клиента по ID.
    @Override
    public Optional<Customer> findById(long customerId) throws IOException {

        return repository.findById(customerId);
    }

    // Получение краткого списка с фильтрацией,
    // сортировкой и пагинацией.
    @Override
    public List<ShortCustomer> getShortList(int limit, int offset) throws IOException {

        if (limit <= 0) {
            throw new IllegalArgumentException("Количество записей должно быть больше нуля");
        }

        if (offset < 0) {
            throw new IllegalArgumentException("Смещение не может быть отрицательным");
        }

        return getFilteredCustomers().stream()
                .sorted(getComparator())
                .skip(offset)
                .limit(limit)
                .map(CustomerMapper::toShortCustomer)
                .toList();
    }

    // Получение полного списка по имени.
    @Override
    public List<Customer> getAllSortedByName() throws IOException {

        return repository.getAllSortedByName();
    }

    // Добавление клиента.
    @Override
    public Customer add(Customer customer) throws IOException {

        return repository.add(customer);
    }

    // Замена клиента по ID.
    @Override
    public boolean replaceById(long customerId, Customer customer) throws IOException {

        return repository.replaceById(customerId, customer);
    }

    // Удаление клиента.
    @Override
    public boolean deleteById(long customerId) throws IOException {

        return repository.deleteById(customerId);
    }

    // Подсчёт клиентов с учётом фильтра.
    @Override
    public int count() throws IOException {

        return getFilteredCustomers().size();
    }

    // Фильтрация покупателей по названию.
    private List<Customer> getFilteredCustomers() throws IOException {

        return repository.getAllSortedByName().stream()
                .filter(customer -> customer.getName().toLowerCase(Locale.ROOT).contains(filter))
                .toList();
    }

    // Выбор способа сортировки.
    private Comparator<Customer> getComparator() {

        Comparator<Customer> byId = Comparator.comparingLong(Customer::getCustomerId);

        Comparator<Customer> byName =
                Comparator.comparing(Customer::getName, String.CASE_INSENSITIVE_ORDER);

        return switch (sort) {
            case ID_ASC -> byId;
            case ID_DESC -> byId.reversed();
            case NAME_ASC -> byName.thenComparing(byId);
            case NAME_DESC -> byName.reversed().thenComparing(byId);
        };
    }
}
