package ru.lab.finishedgoods.demo;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;
import ru.lab.finishedgoods.repository.CustomerDbRepository;
import ru.lab.finishedgoods.repository.CustomerDbRepositoryAdapter;
import ru.lab.finishedgoods.repository.CustomerRepository;

public class CustomerDbRepositoryDemo {

    public static void main(String[] args) throws IOException {

        // Данные для подключения к PostgreSQL.
        String url = "jdbc:postgresql://localhost:5432/finished_goods";
        String username = "lab_user";
        String password = "lab_password";

        // Создание DB-репозитория.
        CustomerDbRepository dbRepository =
                new CustomerDbRepository(url, username, password);

        // Использование DB-репозитория через общий интерфейс.
        CustomerRepository repository =
                new CustomerDbRepositoryAdapter(dbRepository);

        // Запоминаем исходное количество клиентов.
        int initialCount = repository.count();

        Customer addedCustomer = null;
        Customer addedDuplicate = null;

        try {
            // 1. Добавление клиента.
            System.out.println("1. Добавление клиента:");

            Customer newCustomer =
                    new Customer(
                            1,
                            "ООО Тестовая организация",
                            "г. Москва, ул. Тестовая, д. 10",
                            "+79991234567",
                            "Иван Иванов");

            addedCustomer = repository.add(newCustomer);

            long customerId = addedCustomer.getCustomerId();

            System.out.println(addedCustomer.toFullString());

            if (customerId <= 0) {
                throw new IllegalStateException(
                        "База данных не сгенерировала корректный ID");
            }

            System.out.println(
                    "Получен ID от базы данных: " + customerId);

            // 2. Проверка добавления дубликата.
            System.out.println("\n2. Проверка добавления дубликата:");

            Customer duplicate =
                    new Customer(
                            customerId + 1,
                            "ООО Тестовая организация",
                            "г. Москва, ул. Тестовая, д. 10",
                            "+79991234567",
                            "Иван Иванов");

            System.out.println(
                    "ID существующего клиента: " + customerId);

            System.out.println(
                    "ID дубликата: " + duplicate.getCustomerId());

            System.out.println(
                    "Сравнение через equals: "
                            + addedCustomer.equals(duplicate));

            System.out.println(
                    "Сравнение через hasSameData: "
                            + addedCustomer.hasSameData(duplicate));

            if (addedCustomer.equals(duplicate)) {
                throw new IllegalStateException(
                        "Объекты с разными ID признаны равными");
            }

            if (!addedCustomer.hasSameData(duplicate)) {
                throw new IllegalStateException(
                        "Одинаковые данные не распознаны");
            }

            int countBeforeDuplicate = repository.count();

            try {
                addedDuplicate = repository.add(duplicate);

                throw new IllegalStateException(
                        "[ERROR] Дубликат был добавлен в базу данных");

            } catch (IllegalArgumentException e) {
                if (!"Покупатель с такими данными уже существует."
                        .equals(e.getMessage())) {
                    throw e;
                }

                System.out.println("[OK] Дубликат отклонён");
                System.out.println("Причина: " + e.getMessage());
            }

            int countAfterDuplicate = repository.count();

            if (countBeforeDuplicate != countAfterDuplicate) {
                throw new IllegalStateException(
                        "Количество клиентов изменилось после попытки "
                                + "добавления дубликата");
            }

            System.out.println(
                    "[OK] Количество клиентов не изменилось");

            // 3. Получение клиента по ID.
            System.out.println("\n3. Получение клиента по ID:");

            Optional<Customer> foundCustomer =
                    repository.findById(customerId);

            if (foundCustomer.isEmpty()) {
                throw new IllegalStateException(
                        "Добавленный клиент не найден");
            }

            System.out.println(foundCustomer.get().toFullString());

            // 4. Получение краткого списка с пагинацией.
            System.out.println("\n4. Краткий список клиентов:");

            List<ShortCustomer> shortCustomers =
                    repository.getShortList(10, 0);

            for (ShortCustomer customer : shortCustomers) {
                System.out.println(customer.toShortString());
            }

            boolean customerInList =
                    shortCustomers.stream()
                            .anyMatch(
                                    customer ->
                                            customer.getCustomerId()
                                                    == customerId);

            if (!customerInList) {
                throw new IllegalStateException(
                        "Добавленный клиент отсутствует в кратком списке");
            }

            // 5. Получение всех клиентов, отсортированных по имени.
            System.out.println("\n5. Список клиентов по имени:");

            List<Customer> sortedCustomers =
                    repository.getAllSortedByName();

            for (Customer customer : sortedCustomers) {
                System.out.println(customer.toShortString());
            }

            for (int i = 1; i < sortedCustomers.size(); i++) {

                String previousName =
                        sortedCustomers.get(i - 1).getName();

                String currentName =
                        sortedCustomers.get(i).getName();

                if (previousName.compareToIgnoreCase(currentName) > 0) {
                    throw new IllegalStateException(
                            "Клиенты отсортированы неправильно");
                }
            }

            // 6. Изменение клиента.
            System.out.println("\n6. Изменение клиента:");

            Customer updatedCustomer =
                    new Customer(
                            customerId,
                            "ООО Обновленная организация",
                            "г. Санкт-Петербург, Невский проспект, д. 20",
                            "+79997654321",
                            "Петр Петров");

            boolean replaced =
                    repository.replaceById(customerId, updatedCustomer);

            if (!replaced) {
                throw new IllegalStateException(
                        "Не удалось изменить клиента");
            }

            System.out.println(
                    repository.findById(customerId)
                            .orElseThrow()
                            .toFullString());

            // 7. Подсчёт количества клиентов.
            System.out.println("\n7. Количество клиентов:");

            int currentCount = repository.count();

            System.out.println(
                    "Количество до добавления: " + initialCount);

            System.out.println(
                    "Количество после добавления: " + currentCount);

            if (currentCount != initialCount + 1) {
                throw new IllegalStateException(
                        "Количество клиентов рассчитано неправильно");
            }

            // 8. Удаление клиента.
            System.out.println("\n8. Удаление клиента:");

            boolean deleted = repository.deleteById(customerId);

            if (!deleted) {
                throw new IllegalStateException(
                        "Не удалось удалить клиента");
            }

            if (repository.findById(customerId).isPresent()) {
                throw new IllegalStateException(
                        "Клиент не был удалён из базы данных");
            }

            System.out.println("Клиент успешно удалён.");

            addedCustomer = null;

        } finally {
            // Удаляем дубликат, если он ошибочно был добавлен.
            try {
                if (addedDuplicate != null) {
                    repository.deleteById(
                            addedDuplicate.getCustomerId());
                }
            } finally {
                // Удаляем тестового клиента при прерывании проверки.
                if (addedCustomer != null) {
                    repository.deleteById(
                            addedCustomer.getCustomerId());
                }
            }
        }

        // Проверяем восстановление исходного состояния базы.
        int finalCount = repository.count();

        if (finalCount != initialCount) {
            throw new IllegalStateException(
                    "После тестирования количество записей изменилось");
        }

        System.out.println("\nВсе проверки успешно пройдены!");

        System.out.println(
                "Исходное количество клиентов восстановлено: "
                        + finalCount);
    }
}