package ru.lab.finishedgoods.demo;

import java.io.IOException;
import java.nio.file.Path;

/** Демонстрация операций репозитория с YAML-файлом. */
public class CustomerYamlRepositoryDemo {

    public static void main(String[] args) throws IOException {

        System.out.println(
                "========== ТЕСТ YAML-РЕПОЗИТОРИЯ ==========");

        CustomerRepositoryDemo.run(
                Path.of("data", "customers_demo.yaml"));
    }
}