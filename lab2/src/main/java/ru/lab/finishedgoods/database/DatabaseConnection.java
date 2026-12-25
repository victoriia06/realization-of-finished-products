package ru.lab.finishedgoods.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Приватный конструктор запрещает создание объектов извне.
    private DatabaseConnection() {}

    // Вложенный класс создаёт Singleton при первом обращении к getInstance().
    private static class Holder {
        private static final DatabaseConnection INSTANCE = new DatabaseConnection();
    }

    // Получение единственного экземпляра класса.
    public static DatabaseConnection getInstance() {
        return Holder.INSTANCE;
    }

    // Создание нового подключения к базе данных.
    public Connection getConnection(String url, String username, String password)
            throws SQLException {

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL базы данных не может быть пустым");
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым");
        }

        if (password == null) {
            throw new IllegalArgumentException("Пароль не может быть null");
        }

        return DriverManager.getConnection(url, username, password);
    }
}
