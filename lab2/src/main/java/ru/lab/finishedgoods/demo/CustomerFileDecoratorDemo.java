package ru.lab.finishedgoods.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;
import ru.lab.finishedgoods.repository.CustomerFileRepository;
import ru.lab.finishedgoods.repository.CustomerRepository;
import ru.lab.finishedgoods.repository.CustomerRepositoryDecorator;
import ru.lab.finishedgoods.repository.CustomerSort;

/** Проверка декоратора единого файлового репозитория. */
public class CustomerFileDecoratorDemo {

    public static void main(String[] args) throws IOException {

        Path directory =
                Files.createTempDirectory("customer-decorator-");

        Path jsonPath = directory.resolve("customers.json");
        Path yamlPath = directory.resolve("customers.yaml");

        try {
            CustomerFileRepository repository =
                    new CustomerFileRepository();

            String[] names = {
                    "ООО Альфа",
                    "ООО Гамма",
                    "ООО Бета",
                    "ИП Иванов"
            };

            for (String name : names) {
                repository.add(new Customer(
                        1,
                        name,
                        "г. Москва",
                        "+79991234567",
                        "Иван Иванов"));
            }

            // Проверка работы с JSON.
            repository.save(jsonPath);
            repository.load(jsonPath);

            testRepository("JSON", repository);

            // Проверка работы с YAML.
            // Используется тот же экземпляр репозитория.
            repository.save(yamlPath);
            repository.load(yamlPath);

            testRepository("YAML", repository);

            System.out.println(
                    "\nВсе проверки успешно пройдены!");

        } finally {
            Files.deleteIfExists(jsonPath);
            Files.deleteIfExists(yamlPath);
            Files.deleteIfExists(directory);

            System.out.println(
                    "Временные тестовые файлы удалены.");
        }
    }

    private static void testRepository(
            String format, CustomerRepository repository)
            throws IOException {

        System.out.println(
                "\n========== " + format + " ==========");

        // 1. Общее количество покупателей.
        System.out.println(
                "1. Общее количество покупателей: "
                        + repository.count());

        check(repository.count() == 4,
                "Общее количество покупателей корректно");

        // 2. Фильтрация и сортировка по возрастанию.
        CustomerRepository ascending =
                new CustomerRepositoryDecorator(
                        repository,
                        "ооо",
                        CustomerSort.NAME_ASC);

        System.out.println(
                "\n2. Количество после фильтрации: "
                        + ascending.count());

        check(ascending.count() == 3,
                "Фильтрация выполнена корректно");

        System.out.println(
                "\n3. Сортировка по возрастанию:");

        List<ShortCustomer> ascList =
                ascending.getShortList(10, 0);

        printCustomers(ascList);

        check(
                ascList.size() == 3
                        && ascList.get(0).getName().equals("ООО Альфа")
                        && ascList.get(1).getName().equals("ООО Бета")
                        && ascList.get(2).getName().equals("ООО Гамма"),
                "Сортировка по возрастанию корректна");

        // 3. Сортировка по убыванию.
        CustomerRepository descending =
                new CustomerRepositoryDecorator(
                        repository,
                        "ооо",
                        CustomerSort.NAME_DESC);

        System.out.println(
                "\n4. Сортировка по убыванию:");

        List<ShortCustomer> descList =
                descending.getShortList(10, 0);

        printCustomers(descList);

        check(
                descList.size() == 3
                        && descList.get(0).getName().equals("ООО Гамма")
                        && descList.get(1).getName().equals("ООО Бета")
                        && descList.get(2).getName().equals("ООО Альфа"),
                "Сортировка по убыванию корректна");

        // 4. Пагинация.
        System.out.println("\n5. Первая страница:");

        List<ShortCustomer> firstPage =
                ascending.getShortList(2, 0);

        printCustomers(firstPage);

        System.out.println("\n6. Вторая страница:");

        List<ShortCustomer> secondPage =
                ascending.getShortList(2, 2);

        printCustomers(secondPage);

        check(
                firstPage.size() == 2
                        && firstPage.get(0).getName().equals("ООО Альфа")
                        && firstPage.get(1).getName().equals("ООО Бета")
                        && secondPage.size() == 1
                        && secondPage.get(0).getName().equals("ООО Гамма"),
                "Пагинация работает корректно");

        // 5. Проверка пустого результата.
        CustomerRepository emptyResult =
                new CustomerRepositoryDecorator(
                        repository,
                        "Несуществующий покупатель",
                        CustomerSort.NAME_ASC);

        check(
                emptyResult.count() == 0
                        && emptyResult.getShortList(10, 0).isEmpty(),
                "Пустой результат обработан корректно");

        // 6. Проверка исходного репозитория.
        check(repository.count() == 4,
                "Декоратор не изменил исходный список");

        System.out.println(
                "\nПроверки " + format + " успешно пройдены!");
    }

    private static void printCustomers(
            List<ShortCustomer> customers) {

        for (ShortCustomer customer : customers) {
            System.out.println(customer.toShortString());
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