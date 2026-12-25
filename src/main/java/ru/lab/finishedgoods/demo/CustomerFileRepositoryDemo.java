package ru.lab.finishedgoods.demo;

import java.io.IOException;
import java.nio.file.Path;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.repository.CustomerFileRepository;

/** Демонстрация единого репозитория и делегирования. */
public class CustomerFileRepositoryDemo {

    public static void main(String[] args) throws IOException {

        Path jsonPath = Path.of("data", "customers.json");
        Path yamlPath = Path.of("data", "customers.yaml");

        CustomerFileRepository repository =
                new CustomerFileRepository();

        System.out.println("=== ДЕМОНСТРАЦИЯ ДЕЛЕГИРОВАНИЯ ===");

        // 1. Загрузка данных из JSON.
        System.out.println("\n1. Загрузка покупателей из JSON");

        repository.load(jsonPath);

        printCustomers(repository);

        check(
                repository.count() == 3,
                "Из JSON загружены три покупателя");

        // 2. Удаление покупателя.
        System.out.println("\n2. Удаление покупателя с ID = 2");

        boolean deleted = repository.deleteById(2);

        check(deleted, "Покупатель удален");

        check(
                repository.findById(2).isEmpty(),
                "Покупатель с ID = 2 отсутствует");

        printCustomers(repository);

        // 3. Добавление нового покупателя.
        System.out.println("\n3. Добавление нового покупателя");

        Customer newCustomer = new Customer(
                100,
                "ООО Дельта",
                "г. Краснодар, ул. Мира, 40",
                "+79991234564",
                "Смирнова Анна");

        Customer addedCustomer = repository.add(newCustomer);

        check(
                addedCustomer.getCustomerId() == 4,
                "Новому покупателю присвоен ID = 4");

        printCustomers(repository);

        // 4. Сохранение измененного списка в YAML.
        System.out.println("\n4. Сохранение покупателей в YAML");

        repository.save(yamlPath);

        System.out.println("Файл сохранен: "
                + yamlPath.toAbsolutePath());

        // 5. Повторное чтение из YAML тем же репозиторием.
        System.out.println("\n5. Загрузка покупателей из YAML");

        repository.load(yamlPath);

        printCustomers(repository);

        check(
                repository.count() == 3,
                "Из YAML загружены три покупателя");

        check(
                repository.findById(2).isEmpty(),
                "Удаленный покупатель отсутствует в YAML");

        check(
                repository.findById(4).isPresent(),
                "Добавленный покупатель присутствует в YAML");

        // 6. Проверка обратного переноса из YAML в JSON.
        System.out.println("\n6. Сохранение данных обратно в JSON");

        Path resultJsonPath = Path.of(
                "data", "customers_result.json");

        repository.save(resultJsonPath);

        repository.load(resultJsonPath);

        check(
                repository.count() == 3,
                "Обратный перенос в JSON выполнен");

        check(
                repository.findById(2).isEmpty()
                        && repository.findById(4).isPresent(),
                "Изменения сохранились после обратного переноса");

        printCustomers(repository);

        System.out.println(
                "\nВсе проверки успешно пройдены!");
    }

    private static void printCustomers(
            CustomerFileRepository repository) {

        System.out.println(
                "Количество покупателей: " + repository.count());

        for (Customer customer : repository.readAll()) {
            System.out.println(customer.toFullString());
        }
    }

    private static void check(
            boolean condition, String message) {

        if (!condition) {
            throw new IllegalStateException(
                    "Проверка не пройдена: " + message);
        }

        System.out.println("[OK] " + message);
    }
}