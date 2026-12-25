package ru.lab.finishedgoods.demo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;
import ru.lab.finishedgoods.repository.CustomerDbRepository;
import ru.lab.finishedgoods.repository.CustomerDbRepositoryAdapter;
import ru.lab.finishedgoods.repository.CustomerRepository;
import ru.lab.finishedgoods.repository.CustomerRepositoryDecorator;
import ru.lab.finishedgoods.repository.CustomerSort;

public class CustomerDbDecoratorDemo {

    public static void main(String[] args) throws IOException {

        String url = "jdbc:postgresql://localhost:5432/finished_goods";

        String username = "lab_user";
        String password = "lab_password";

        CustomerDbRepository dbRepository = new CustomerDbRepository(url, username, password);

        CustomerRepository repository = new CustomerDbRepositoryAdapter(dbRepository);

        List<Long> testIds = new ArrayList<>();

        String marker = "DecoratorTest" + System.currentTimeMillis();

        try {
            String[] names = {"Альфа", "Гамма", "Бета"};

            for (String name : names) {
                Customer customer =
                        repository.add(
                                new Customer(
                                        1,
                                        "ООО " + name + " " + marker,
                                        "г. Москва",
                                        "+79991234567",
                                        "Иван Иванов"));

                testIds.add(customer.getCustomerId());
            }

            System.out.println("1. Общее количество покупателей: " + repository.count());

            CustomerRepository ascending =
                    new CustomerRepositoryDecorator(repository, marker, CustomerSort.NAME_ASC);

            System.out.println("\n2. Фильтрация тестовых покупателей:");

            System.out.println("Найдено: " + ascending.count());

            if (ascending.count() != 3) {
                throw new IllegalStateException("Ошибка фильтрации");
            }

            System.out.println("\n3. Сортировка по возрастанию:");

            List<ShortCustomer> ascList = ascending.getShortList(10, 0);

            printCustomers(ascList);

            if (!ascList.get(0).getName().contains("Альфа")) {
                throw new IllegalStateException("Ошибка сортировки по возрастанию");
            }

            CustomerRepository descending =
                    new CustomerRepositoryDecorator(repository, marker, CustomerSort.NAME_DESC);

            System.out.println("\n4. Сортировка по убыванию:");

            List<ShortCustomer> descList = descending.getShortList(10, 0);

            printCustomers(descList);

            if (!descList.get(0).getName().contains("Гамма")) {
                throw new IllegalStateException("Ошибка сортировки по убыванию");
            }

            System.out.println("\n5. Пагинация: первая страница:");

            List<ShortCustomer> firstPage = ascending.getShortList(2, 0);

            printCustomers(firstPage);

            System.out.println("\n6. Пагинация: вторая страница:");

            List<ShortCustomer> secondPage = ascending.getShortList(2, 2);

            printCustomers(secondPage);

            if (firstPage.size() != 2
                    || secondPage.size() != 1
                    || !secondPage.get(0).getName().contains("Гамма")) {

                throw new IllegalStateException("Ошибка пагинации");
            }

            System.out.println("\nВсе проверки успешно пройдены!");

        } finally {
            for (Long id : testIds) {
                repository.deleteById(id);
            }

            System.out.println("Тестовые записи удалены.");
        }
    }

    private static void printCustomers(List<ShortCustomer> customers) {

        for (ShortCustomer customer : customers) {
            System.out.println(customer.toShortString());
        }
    }
}
