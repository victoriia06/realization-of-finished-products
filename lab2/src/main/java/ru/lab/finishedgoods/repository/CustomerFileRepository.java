package ru.lab.finishedgoods.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.CustomerMapper;
import ru.lab.finishedgoods.ShortCustomer;

/**
 * Единый файловый репозиторий покупателей.
 *
 * <p>Управляет списком покупателей и делегирует
 * чтение и запись обработчикам файловых форматов.
 */
public final class CustomerFileRepository implements CustomerRepository {

    private final List<Customer> customers = new ArrayList<>();

    private final Map<String, CustomerFileStorage> storages;

    public CustomerFileRepository() {
        CustomerFileStorage jsonStorage = new CustomerJsonStorage();
        CustomerFileStorage yamlStorage = new CustomerYamlStorage();

        storages = Map.of(
                "json", jsonStorage,
                "yaml", yamlStorage,
                "yml", yamlStorage);
    }

    /** Загружает покупателей из указанного файла. */
    public void load(Path filePath) throws IOException {
        CustomerFileStorage storage = getStorage(filePath);

        List<Customer> loadedCustomers = storage.readAll(filePath);

        customers.clear();
        customers.addAll(loadedCustomers);
    }

    /** Сохраняет текущий список покупателей в указанный файл. */
    public void save(Path filePath) throws IOException {
        CustomerFileStorage storage = getStorage(filePath);

        storage.writeAll(filePath, customers);
    }

    /** Возвращает копию списка покупателей. */
    public List<Customer> readAll() {
        return customers.stream()
                .map(this::copyCustomer)
                .toList();
    }

    @Override
    public Optional<Customer> findById(long customerId) {
        Customer.validateCustomerId(customerId);

        return customers.stream()
                .filter(customer -> customer.getCustomerId() == customerId)
                .findFirst()
                .map(this::copyCustomer);
    }

    @Override
    public List<ShortCustomer> getShortList(int limit, int offset) {
        validatePagination(limit, offset);

        return customers.stream()
                .skip(offset)
                .limit(limit)
                .map(CustomerMapper::toShortCustomer)
                .toList();
    }

    @Override
    public List<Customer> getAllSortedByName() {
        return customers.stream()
                .sorted(Comparator.comparing(
                        Customer::getName,
                        String.CASE_INSENSITIVE_ORDER))
                .map(this::copyCustomer)
                .toList();
    }

    @Override
    public Customer add(Customer customer) {
        validateCustomer(customer);

        long maxId = customers.stream()
                .mapToLong(Customer::getCustomerId)
                .max()
                .orElse(0);

        if (maxId == Long.MAX_VALUE) {
            throw new IllegalStateException(
                    "Достигнут максимальный ID покупателя.");
        }

        long newId = maxId + 1;

        Customer newCustomer = new Customer(
                newId,
                customer.getName(),
                customer.getAddress(),
                customer.getPhone(),
                customer.getContactPerson());

        customers.add(newCustomer);

        return copyCustomer(newCustomer);
    }

    @Override
    public boolean replaceById(long customerId, Customer customer) {
        Customer.validateCustomerId(customerId);
        validateCustomer(customer);

        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getCustomerId() == customerId) {
                Customer replacement = new Customer(
                        customerId,
                        customer.getName(),
                        customer.getAddress(),
                        customer.getPhone(),
                        customer.getContactPerson());

                customers.set(i, replacement);

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean deleteById(long customerId) {
        Customer.validateCustomerId(customerId);

        return customers.removeIf(
                customer -> customer.getCustomerId() == customerId);
    }

    @Override
    public int count() {
        return customers.size();
    }

    /** Определяет обработчик по расширению файла. */
    private CustomerFileStorage getStorage(Path filePath) {
        if (filePath == null || filePath.getFileName() == null) {
            throw new IllegalArgumentException(
                    "Не указан корректный путь к файлу.");
        }

        String fileName = filePath.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex <= 0 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException(
                    "Файл не имеет корректного расширения: " + fileName);
        }

        String extension = fileName.substring(dotIndex + 1);

        CustomerFileStorage storage = storages.get(extension);

        if (storage == null) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый формат файла: " + extension);
        }

        return storage;
    }

    private Customer copyCustomer(Customer customer) {
        return new Customer(
                customer.getCustomerId(),
                customer.getName(),
                customer.getAddress(),
                customer.getPhone(),
                customer.getContactPerson());
    }

    private void validateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException(
                    "Покупатель не может быть null.");
        }
    }

    private void validatePagination(int limit, int offset) {
        if (limit < 0) {
            throw new IllegalArgumentException(
                    "Лимит не может быть отрицательным.");
        }

        if (offset < 0) {
            throw new IllegalArgumentException(
                    "Смещение не может быть отрицательным.");
        }
    }
}