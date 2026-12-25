package ru.lab.finishedgoods.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;
import ru.lab.finishedgoods.repository.CustomerFileRepository;

/** Общая демонстрация операций файлового репозитория. */
public final class CustomerRepositoryDemo {

    private CustomerRepositoryDemo() {
    }

    public static void run(Path filePath) throws IOException {

        CustomerFileRepository repository =
                new CustomerFileRepository();

        // 1. Создание начального списка покупателей.
        System.out.println("\n1. Создание списка покупателей");

        repository.add(new Customer(
                1,
                "ООО Ромашка",
                "г. Москва, ул. Ленина, 10",
                "+79991234567",
                "Иванов Иван"));

        repository.add(new Customer(
                1,
                "ООО Василёк",
                "г. Казань, ул. Центральная, 5",
                "+79991234568",
                "Петров Петр"));

        repository.add(new Customer(
                1,
                "ООО Звезда",
                "г. Санкт-Петербург, Невский проспект, 20",
                "+79991234569",
                "Сидоров Сергей"));

        repository.save(filePath);

        check(Files.exists(filePath), "Файл создан");

        // 2. Чтение всех покупателей.
        System.out.println("\n2. Чтение всех покупателей");

        repository.load(filePath);

        printCustomers(repository.readAll());

        check(repository.count() == 3,
                "Загружены три покупателя");

        // 3. Поиск по ID.
        System.out.println("\n3. Поиск покупателя с ID = 2");

        Customer foundCustomer = repository.findById(2)
                .orElseThrow(() -> new IllegalStateException(
                        "Покупатель не найден"));

        System.out.println(foundCustomer.toFullString());

        check(foundCustomer.getName().equals("ООО Василёк"),
                "Покупатель найден");

        // 4. Получение краткого списка.
        System.out.println("\n4. Краткий список покупателей");

        List<ShortCustomer> firstPage =
                repository.getShortList(2, 0);

        List<ShortCustomer> secondPage =
                repository.getShortList(2, 2);

        System.out.println("Первая страница:");

        for (ShortCustomer customer : firstPage) {
            System.out.println(customer.toShortString());
        }

        System.out.println("Вторая страница:");

        for (ShortCustomer customer : secondPage) {
            System.out.println(customer.toShortString());
        }

        check(firstPage.size() == 2 && secondPage.size() == 1,
                "Пагинация работает корректно");

        // 5. Сортировка по названию.
        System.out.println("\n5. Сортировка по названию");

        List<Customer> sortedCustomers =
                repository.getAllSortedByName();

        for (Customer customer : sortedCustomers) {
            System.out.println(customer.getName());
        }

        check(
                sortedCustomers.get(0).getName().equals("ООО Василёк")
                        && sortedCustomers.get(1).getName().equals("ООО Звезда")
                        && sortedCustomers.get(2).getName().equals("ООО Ромашка"),
                "Сортировка выполнена корректно");

        // 6. Добавление покупателя.
        System.out.println("\n6. Добавление покупателя");

        Customer newCustomer = new Customer(
                100,
                "ООО Новый клиент",
                "г. Тверь, ул. Советская, 7",
                "+79991234570",
                "Смирнов Алексей");

        Customer addedCustomer = repository.add(newCustomer);

        System.out.println(addedCustomer.toFullString());

        check(addedCustomer.getCustomerId() == 4,
                "Новому покупателю присвоен ID = 4");

        // 7. Замена данных покупателя.
        System.out.println("\n7. Замена покупателя с ID = 2");

        Customer replacement = new Customer(
                200,
                "ООО Василёк Обновлённый",
                "г. Казань, ул. Новая, 15",
                "+79991234571",
                "Петров Пётр");

        check(repository.replaceById(2, replacement),
                "Покупатель успешно заменён");

        Customer replacedCustomer = repository.findById(2)
                .orElseThrow();

        check(
                replacedCustomer.getCustomerId() == 2
                        && replacedCustomer.getName()
                        .equals("ООО Василёк Обновлённый"),
                "Данные обновлены, исходный ID сохранён");

        System.out.println(replacedCustomer.toFullString());

        // 8. Удаление покупателя.
        System.out.println("\n8. Удаление покупателя с ID = 1");

        check(repository.deleteById(1),
                "Покупатель успешно удалён");

        check(repository.findById(1).isEmpty(),
                "Удалённый покупатель отсутствует");

        // 9. Подсчёт количества покупателей.
        System.out.println("\n9. Количество покупателей");

        System.out.println("Количество: " + repository.count());

        check(repository.count() == 3,
                "Количество покупателей корректно");

        // 10. Сохранение и повторное чтение.
        System.out.println("\n10. Сохранение итогового списка");

        repository.save(filePath);
        repository.load(filePath);

        check(
                repository.count() == 3
                        && repository.findById(1).isEmpty()
                        && repository.findById(4).isPresent()
                        && repository.findById(2)
                        .orElseThrow()
                        .getName()
                        .equals("ООО Василёк Обновлённый"),
                "Все изменения сохранены в файле");

        printCustomers(repository.readAll());

        System.out.println("\nФайл: " + filePath.toAbsolutePath());

        System.out.println("\nВсе проверки успешно пройдены!");
    }

    private static void printCustomers(List<Customer> customers) {

        for (Customer customer : customers) {
            System.out.println(customer.toFullString());
        }
    }

    private static void check(boolean condition, String message) {

        if (!condition) {
            throw new IllegalStateException(
                    "Проверка не пройдена: " + message);
        }

        System.out.println("[OK] " + message);
    }
}