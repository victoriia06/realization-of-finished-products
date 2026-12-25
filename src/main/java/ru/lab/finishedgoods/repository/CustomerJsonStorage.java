package ru.lab.finishedgoods.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ru.lab.finishedgoods.Customer;

/** Обработчик файлов покупателей в формате JSON. */
public final class CustomerJsonStorage implements CustomerFileStorage {

    private final Gson gson =
            new GsonBuilder().setPrettyPrinting().create();

    @Override
    public List<Customer> readAll(Path filePath) throws IOException {
        filePath = validatePath(filePath);

        if (Files.notExists(filePath)) {
            return new ArrayList<>();
        }

        String json = Files.readString(filePath, StandardCharsets.UTF_8);

        if (json.isBlank()) {
            throw new IOException("JSON-файл пуст: " + filePath);
        }

        try {
            JsonElement root = JsonParser.parseString(json);

            if (!root.isJsonArray()) {
                throw new IOException(
                        "Корень JSON должен быть массивом покупателей.");
            }

            List<Customer> customers = new ArrayList<>();
            Set<Long> customerIds = new HashSet<>();

            for (JsonElement element : root.getAsJsonArray()) {
                if (!element.isJsonObject()) {
                    throw new IOException(
                            "Каждый элемент JSON должен быть объектом покупателя.");
                }

                Customer customer = parseCustomer(element.getAsJsonObject());

                if (!customerIds.add(customer.getCustomerId())) {
                    throw new IOException(
                            "Повторяющийся ID: " + customer.getCustomerId());
                }

                customers.add(customer);
            }

            return customers;

        } catch (JsonParseException
                 | IllegalStateException
                 | IllegalArgumentException exception) {

            throw new IOException(
                    "Ошибка чтения данных покупателей из JSON.", exception);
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

        JsonArray jsonArray = new JsonArray();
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

            jsonArray.add(customerToJson(validatedCustomer));
        }

        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.writeString(
                filePath,
                gson.toJson(jsonArray),
                StandardCharsets.UTF_8);
    }

    private Customer parseCustomer(JsonObject jsonObject)
            throws IOException {

        return new Customer(
                getLongValue(jsonObject, "customerId"),
                getStringValue(jsonObject, "name"),
                getStringValue(jsonObject, "address"),
                getStringValue(jsonObject, "phone"),
                getStringValue(jsonObject, "contactPerson"));
    }

    private JsonObject customerToJson(Customer customer) {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("customerId", customer.getCustomerId());
        jsonObject.addProperty("name", customer.getName());
        jsonObject.addProperty("address", customer.getAddress());
        jsonObject.addProperty("phone", customer.getPhone());
        jsonObject.addProperty("contactPerson", customer.getContactPerson());

        return jsonObject;
    }

    private long getLongValue(JsonObject object, String fieldName)
            throws IOException {

        JsonElement element = object.get(fieldName);

        if (element == null || !element.isJsonPrimitive()) {
            throw new IOException(
                    "Отсутствует числовое поле JSON: " + fieldName);
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();

        if (!primitive.isNumber()) {
            throw new IOException(
                    "Поле JSON должно быть числом: " + fieldName);
        }

        try {
            return primitive.getAsBigDecimal().longValueExact();
        } catch (NumberFormatException | ArithmeticException exception) {
            throw new IOException(
                    "Некорректное значение поля: " + fieldName, exception);
        }
    }

    private String getStringValue(JsonObject object, String fieldName)
            throws IOException {

        JsonElement element = object.get(fieldName);

        if (element == null
                || !element.isJsonPrimitive()
                || !element.getAsJsonPrimitive().isString()) {

            throw new IOException(
                    "Поле JSON должно быть строкой: " + fieldName);
        }

        return element.getAsString();
    }

    private Path validatePath(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException(
                    "Путь к файлу не может быть null.");
        }

        return filePath.toAbsolutePath().normalize();
    }
}