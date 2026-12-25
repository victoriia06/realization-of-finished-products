package ru.lab.finishedgoods.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;
import ru.lab.finishedgoods.database.DatabaseConnection;

public class CustomerDbRepository {

    private final String url;
    private final String username;
    private final String password;

    public CustomerDbRepository(String url, String username, String password) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL базы данных не может быть пустым");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым");
        }
        if (password == null) {
            throw new IllegalArgumentException("Пароль не может быть null");
        }

        this.url = url;
        this.username = username;
        this.password = password;
    }

    // Получение подключения через Singleton DatabaseConnection.
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection(url, username, password);
    }

    // Получение клиента по идентификатору.
    public Optional<Customer> findById(long customerId) throws SQLException {
        Customer.validateCustomerId(customerId);

        String sql =
                """
                SELECT customer_id, name, address, phone, contact_person
                FROM customers
                WHERE customer_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Customer customer = mapCustomer(resultSet);
                    return Optional.of(customer);
                }
            }
        }

        return Optional.empty();
    }

    // Получение краткого списка клиентов с пагинацией.
    public List<ShortCustomer> getShortList(int limit, int offset) throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException("Количество записей должно быть больше нуля");
        }
        if (offset < 0) {
            throw new IllegalArgumentException("Смещение не может быть отрицательным");
        }

        String sql =
                """
                SELECT customer_id, name, phone
                FROM customers
                ORDER BY customer_id
                LIMIT ? OFFSET ?
                """;

        List<ShortCustomer> customers = new ArrayList<>();

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);
            statement.setInt(2, offset);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ShortCustomer customer =
                            new ShortCustomer(
                                    resultSet.getLong("customer_id"),
                                    resultSet.getString("name"),
                                    resultSet.getString("phone"));

                    customers.add(customer);
                }
            }
        }

        return customers;
    }

    // Получение всех клиентов, отсортированных по имени.
    public List<Customer> getAllSortedByName() throws SQLException {
        String sql =
                """
                SELECT customer_id, name, address, phone, contact_person
                FROM customers
                ORDER BY LOWER(name), customer_id
                """;

        List<Customer> customers = new ArrayList<>();

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                customers.add(mapCustomer(resultSet));
            }
        }

        return customers;
    }

    // Добавление клиента с получением автоматически созданного ID.
    public Customer add(Customer customer) throws SQLException {
        if (customer == null) {
            throw new IllegalArgumentException("Клиент не может быть null");
        }

        String sql =
                """
                INSERT INTO customers (name, address, phone, contact_person)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getAddress());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getContactPerson());

            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long generatedId = generatedKeys.getLong(1);

                    return new Customer(
                            generatedId,
                            customer.getName(),
                            customer.getAddress(),
                            customer.getPhone(),
                            customer.getContactPerson());
                }
            }
        }

        throw new SQLException("Не удалось получить сгенерированный ID клиента");
    }

    // Замена данных клиента по идентификатору.
    public boolean replaceById(long customerId, Customer customer) throws SQLException {

        Customer.validateCustomerId(customerId);

        if (customer == null) {
            throw new IllegalArgumentException("Клиент не может быть null");
        }

        String sql =
                """
                UPDATE customers
                SET name = ?, address = ?, phone = ?, contact_person = ?
                WHERE customer_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getAddress());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getContactPerson());
            statement.setLong(5, customerId);

            return statement.executeUpdate() > 0;
        }
    }

    // Удаление клиента по идентификатору.
    public boolean deleteById(long customerId) throws SQLException {
        Customer.validateCustomerId(customerId);

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, customerId);

            return statement.executeUpdate() > 0;
        }
    }

    // Подсчёт количества клиентов.
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    // Преобразование строки результата SQL-запроса в объект Customer.
    private Customer mapCustomer(ResultSet resultSet) throws SQLException {
        return new Customer(
                resultSet.getLong("customer_id"),
                resultSet.getString("name"),
                resultSet.getString("address"),
                resultSet.getString("phone"),
                resultSet.getString("contact_person"));
    }
}
