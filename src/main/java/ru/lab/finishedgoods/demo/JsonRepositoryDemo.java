package ru.lab.finishedgoods.demo;

import java.io.IOException;
import java.nio.file.Path;

/** Демонстрация операций репозитория с JSON-файлом. */
public class JsonRepositoryDemo {

    public static void main(String[] args) throws IOException {

        System.out.println(
                "========== ТЕСТ JSON-РЕПОЗИТОРИЯ ==========");

        CustomerRepositoryDemo.run(
                Path.of("data", "customers_demo.json"));
    }
}