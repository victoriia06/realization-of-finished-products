package ru.lab.finishedgoods.demo;

import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.repository.CustomerFileRepository;

public class CustomerDuplicateDemo {

    public static void main(String[] args) {

        CustomerFileRepository repository =
                new CustomerFileRepository();

        System.out.println(
                "=== ПРОВЕРКА ДУБЛИРОВАНИЯ ПОКУПАТЕЛЕЙ ===");

        // 1. Добавление первого покупателя.
        System.out.println("\n1. Добавление первого покупателя");

        Customer first = new Customer(
                1,
                "ООО Альфа",
                "г. Краснодар",
                "+79991234567",
                "Иванов Иван");

        Customer addedFirst = repository.add(first);

        System.out.println(addedFirst.toFullString());
        System.out.println("[OK] Покупатель добавлен");

        // 2. Попытка добавить дубликат с другим ID.
        System.out.println("\n2. Добавление дубликата с другим ID");

        Customer duplicate = new Customer(
                100,
                "ООО Альфа",
                "г. Краснодар",
                "+79991234567",
                "Иванов Иван");

        System.out.println(
                "Сравнение через equals: "
                        + first.equals(duplicate));

        System.out.println(
                "Сравнение через hasSameData: "
                        + first.hasSameData(duplicate));

        try {
            repository.add(duplicate);

            throw new IllegalStateException(
                    "[ERROR] Дубликат был добавлен");

        } catch (IllegalArgumentException e) {
            System.out.println("[OK] Дубликат отклонён");
            System.out.println("Причина: " + e.getMessage());
        }

        if (repository.count() != 1) {
            throw new IllegalStateException(
                    "[ERROR] Количество покупателей изменилось");
        }

        // 3. Одинаковое название, но другой адрес.
        System.out.println(
                "\n3. Одинаковое название, но другой адрес");

        Customer another = new Customer(
                1,
                "ООО Альфа",
                "г. Москва",
                "+79991234567",
                "Иванов Иван");

        Customer addedAnother = repository.add(another);

        System.out.println(addedAnother.toFullString());
        System.out.println("[OK] Покупатель добавлен");

        // 4. Проверка итогового количества.
        System.out.println("\n4. Проверка количества покупателей");

        System.out.println(
                "Всего покупателей: " + repository.count());

        if (repository.count() != 2) {
            throw new IllegalStateException(
                    "[ERROR] Неверное количество покупателей");
        }

        System.out.println("[OK] Количество корректно");

        System.out.println("\nИтоговый список:");

        for (Customer customer : repository.readAll()) {
            System.out.println(customer.toFullString());
        }

        System.out.println(
                "\n=== ВСЕ ПРОВЕРКИ УСПЕШНО ПРОЙДЕНЫ ===");
    }
}