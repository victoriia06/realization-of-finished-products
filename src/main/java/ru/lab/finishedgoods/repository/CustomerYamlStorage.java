package ru.lab.finishedgoods.repository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import ru.lab.finishedgoods.Customer;

/** Обработчик файлов покупателей в формате YAML. */
public final class CustomerYamlStorage implements CustomerFileStorage {

    private final Yaml yaml =
            new Yaml(new SafeConstructor(new LoaderOptions()));

    @Override
    public List<Customer> readAll(Path filePath) throws IOException {
        filePath = validatePath(filePath);

        if (Files.notExists(filePath)) {
            return new ArrayList<>();
        }

        String content = Files.readString(
                filePath, StandardCharsets.UTF_8);

        if (content.isBlank()) {
            throw new IOException("YAML-файл пуст: " + filePath);
        }

        try {
            Object loadedData = yaml.load(content);

            if (!(loadedData instanceof List<?> records)) {
                throw new IOException(
                        "Корень YAML должен быть списком покупателей.");
            }

            List<Customer> customers = new ArrayList<>();
            Set<Long> customerIds = new HashSet<>();

            for (Object record : records) {
                if (!(record instanceof Map<?, ?> customerData)) {
                    throw new IOException(
                            "Каждый элемент YAML должен быть объектом покупателя.");
                }

                Customer customer = mapToCustomer(customerData);

                if (!customerIds.add(customer.getCustomerId())) {
                    throw new IOException(
                            "Повторяющийся ID: " + customer.getCustomerId());
                }

                customers.add(customer);
            }

            return customers;

        } catch (YAMLException | IllegalArgumentException exception) {
            throw new IOException(
                    "Ошибка чтения данных покупателей из YAML.", exception);
        }
    }

    @Override
    public void writeAll(Path filePath, List<Customer> customers)
            throws IOException {

        filePath = validatePath(filePath);

        if (customers == null) {
            throw new IllegalArgumentException(
                    "Список покупателей не может быть null.");
        }

        List<Map<String, Object>> records = new ArrayList<>();
        Set<Long> customerIds = new HashSet<>();

        for (Customer customer : customers) {
            if (customer == null) {
                throw new IllegalArgumentException(
                        "Список не должен содержать null.");
            }

            Customer validatedCustomer =
                    new Customer(
                            customer.getCustomerId(),
                            customer.getName(),
                            customer.getAddress(),
                            customer.getPhone(),
                            customer.getContactPerson());

            if (!customerIds.add(validatedCustomer.getCustomerId())) {
                throw new IllegalArgumentException(
                        "Повторяющийся ID: "
                                + validatedCustomer.getCustomerId());
            }

            records.add(customerToMap(validatedCustomer));
        }

        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        String yamlContent = new Yaml().dump(records);

        Files.writeString(
                filePath,
                yamlContent,
                StandardCharsets.UTF_8);
    }

    private Customer mapToCustomer(Map<?, ?> customerData)
            throws IOException {

        return new Customer(
                getLongValue(customerData, "customerId"),
                getStringValue(customerData, "name"),
                getStringValue(customerData, "address"),
                getStringValue(customerData, "phone"),
                getStringValue(customerData, "contactPerson"));
    }

    private Map<String, Object> customerToMap(Customer customer) {
        Map<String, Object> customerData = new LinkedHashMap<>();

        customerData.put("customerId", customer.getCustomerId());
        customerData.put("name", customer.getName());
        customerData.put("address", customer.getAddress());
        customerData.put("phone", customer.getPhone());
        customerData.put("contactPerson", customer.getContactPerson());

        return customerData;
    }

    private long getLongValue(Map<?, ?> customerData, String fieldName)
            throws IOException {

        Object value = customerData.get(fieldName);

        if (value == null) {
            throw new IOException(
                    "Отсутствует числовое поле YAML: " + fieldName);
        }

        try {
            if (value instanceof Number number) {
                return new BigDecimal(number.toString()).longValueExact();
            }

            if (value instanceof String stringValue) {
                return Long.parseLong(stringValue);
            }

        } catch (NumberFormatException | ArithmeticException exception) {
            throw new IOException(
                    "Некорректное значение поля: " + fieldName, exception);
        }

        throw new IOException(
                "Поле YAML должно быть числом: " + fieldName);
    }

    private String getStringValue(
            Map<?, ?> customerData, String fieldName)
            throws IOException {

        Object value = customerData.get(fieldName);

        if (!(value instanceof String stringValue)) {
            throw new IOException(
                    "Поле YAML должно быть строкой: " + fieldName);
        }

        return stringValue;
    }

    private Path validatePath(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException(
                    "Путь к файлу не может быть null.");
        }

        return filePath.toAbsolutePath().normalize();
    }
}