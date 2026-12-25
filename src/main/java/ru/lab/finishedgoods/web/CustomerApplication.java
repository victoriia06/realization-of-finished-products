package ru.lab.finishedgoods.web;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import ru.lab.finishedgoods.repository.CustomerRepository;
import ru.lab.finishedgoods.web.controller.AddCustomerController;
import ru.lab.finishedgoods.web.controller.CustomerDetailsController;
import ru.lab.finishedgoods.web.controller.MainController;
import ru.lab.finishedgoods.web.controller.EditCustomerController;
import ru.lab.finishedgoods.web.observer.ObservableCustomerRepository;
import ru.lab.finishedgoods.web.view.CustomerFormView;
import ru.lab.finishedgoods.web.view.CustomerDetailsView;
import ru.lab.finishedgoods.web.view.Html;
import ru.lab.finishedgoods.web.view.MainView;

public final class CustomerApplication {
    private static final int MAX_FORM_BYTES = 65536;
    private final ObservableCustomerRepository repository;
    private final MainController mainController;
    private final AddCustomerController addController;
    private final EditCustomerController editController;

    public CustomerApplication(CustomerRepository repository) {
        this.repository = new ObservableCustomerRepository(repository);
        this.mainController = new MainController(this.repository, new MainView());
        CustomerFormView formView = new CustomerFormView();
        this.addController = new AddCustomerController(this.repository, formView);
        this.editController = new EditCustomerController(this.repository, formView);
    }

    public Response dispatch(String method, String path, String query) throws IOException {
        return dispatch(method, path, query, "");
    }

    public Response dispatch(String method, String path, String query, String body) throws IOException {
        // Специальный маршрут проверяем до общего маршрута /customers/{id}.
        if ("/customers/add".equals(path)) {
            return switch (method) {
                case "GET" -> addController.show();
                case "POST" -> addController.add(body);
                default -> new Response(405, Html.message("Метод не поддерживается"));
            };
        }

        if (isEditPath(path)) {
            String id = path.substring("/customers/".length(), path.length() - "/edit".length());
            return switch (method) {
                case "GET" -> editController.show(id);
                case "POST" -> editController.edit(id, body);
                default -> new Response(405, Html.message("Метод не поддерживается"));
            };
        }

        if (isDeletePath(path)) {
            String id = path.substring("/customers/".length(), path.length() - "/delete".length());
            return "POST".equals(method)
                    ? mainController.delete(id, query, body)
                    : new Response(405, Html.message("Метод не поддерживается"));
        }

        if (!"GET".equals(method)) {
            return new Response(405, Html.message("Метод не поддерживается"));
        }

        if ("/".equals(path) || "/customers".equals(path)) {
            return mainController.index(query);
        }

        if (path.matches("/customers/[^/]+")) {
            CustomerDetailsController controller =
                    new CustomerDetailsController(repository, new CustomerDetailsView());
            return controller.show(path.substring("/customers/".length()));
        }

        return new Response(404, Html.message("Страница не найдена"));
    }

    private boolean isEditPath(String path) {
        return path.matches("/customers/[^/]+/edit");
    }

    private boolean isDeletePath(String path) {
        return path.matches("/customers/[^/]+/delete");
    }

    private boolean isFormPath(String path) {
        return "/customers/add".equals(path) || isEditPath(path) || isDeletePath(path);
    }

    private Response readRequest(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String body = "";

        if ("POST".equals(method) && isFormPath(path)) {
            String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
            if (contentType == null || !contentType.split(";", 2)[0].trim()
                    .toLowerCase(Locale.ROOT).equals("application/x-www-form-urlencoded")) {
                return new Response(415, Html.message("Неподдерживаемый формат формы"));
            }

            byte[] bytes = exchange.getRequestBody().readNBytes(MAX_FORM_BYTES + 1);
            if (bytes.length > MAX_FORM_BYTES) {
                return new Response(413, Html.message("Слишком большой запрос"));
            }

            body = new String(bytes, StandardCharsets.UTF_8);
        }

        return dispatch(method, path, exchange.getRequestURI().getRawQuery(), body);
    }

    public void handle(HttpExchange exchange) throws IOException {
        try {
            Response response;
            try {
                response = readRequest(exchange);
            } catch (IOException | RuntimeException exception) {
                exception.printStackTrace();
                response = new Response(500, Html.message("Ошибка обработки запроса"));
            }

            byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            if (!response.location().isEmpty()) {
                exchange.getResponseHeaders().set("Location", response.location());
            }
            if (response.status() == 405) {
                exchange.getResponseHeaders().set("Allow",
                        isDeletePath(exchange.getRequestURI().getPath()) ? "POST"
                                : isFormPath(exchange.getRequestURI().getPath()) ? "GET, POST" : "GET");
            }
            exchange.sendResponseHeaders(response.status(), body.length == 0 ? -1 : body.length);
            if (body.length > 0) {
                exchange.getResponseBody().write(body);
            }
        } finally {
            exchange.close();
        }
    }
}
