package ru.lab.finishedgoods.web;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import ru.lab.finishedgoods.web.model.PersistentCustomerRepository;

public final class CustomerWebMain {
    private CustomerWebMain() {}

    public static void main(String[] args) throws IOException {
        Path path = Path.of(args.length == 0 ? "data/customers.json" : args[0]);
        PersistentCustomerRepository repository = new PersistentCustomerRepository(path);

        CustomerApplication application = new CustomerApplication(repository);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", application::handle);
        // Последовательная обработка запросов, чтобы подписки не пересекались.
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.start();

        System.out.println("Источник данных: " + path.toAbsolutePath());
        System.out.println("Приложение запущено: http://127.0.0.1:8080/customers");
    }
}
