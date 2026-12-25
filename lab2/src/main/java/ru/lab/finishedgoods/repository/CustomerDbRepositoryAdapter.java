package ru.lab.finishedgoods.repository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;

/**
 * Адаптер, позволяющий использовать DB-репозиторий
 * через общий интерфейс CustomerRepository.
 *
 * <p>Хранит ссылку на переданный DB-репозиторий
 * и делегирует ему выполнение операций.
 *
 * <p>Преобразует SQLException в IOException.
 */
public class CustomerDbRepositoryAdapter implements CustomerRepository {

    private final CustomerDbRepository dbRepository;

    public CustomerDbRepositoryAdapter(CustomerDbRepository dbRepository) {
        if (dbRepository == null) {
            throw new IllegalArgumentException(
                    "DB-репозиторий не может быть null.");
        }

        this.dbRepository = dbRepository;
    }

    @Override
    public Optional<Customer> findById(long customerId) throws IOException {
        return execute(() -> dbRepository.findById(customerId));
    }

    @Override
    public List<ShortCustomer> getShortList(int limit, int offset)
            throws IOException {

        return execute(() -> dbRepository.getShortList(limit, offset));
    }

    @Override
    public List<Customer> getAllSortedByName() throws IOException {
        return execute(dbRepository::getAllSortedByName);
    }

    @Override
    public Customer add(Customer customer) throws IOException {
        return execute(() -> dbRepository.add(customer));
    }

    @Override
    public boolean replaceById(long customerId, Customer customer)
            throws IOException {

        return execute(() -> dbRepository.replaceById(customerId, customer));
    }

    @Override
    public boolean deleteById(long customerId) throws IOException {
        return execute(() -> dbRepository.deleteById(customerId));
    }

    @Override
    public int count() throws IOException {
        return execute(dbRepository::count);
    }

    /**
     * Выполняет операцию DB-репозитория
     * и преобразует SQL-исключение.
     */
    private <T> T execute(SqlOperation<T> operation) throws IOException {
        try {
            return operation.execute();
        } catch (SQLException exception) {
            throw new IOException(
                    "Ошибка выполнения операции с базой данных.",
                    exception);
        }
    }

    @FunctionalInterface
    private interface SqlOperation<T> {
        T execute() throws SQLException;
    }
}