package ru.lab.finishedgoods.web.view;

public final class AddCustomerView {
    public String render(CustomerFormData data, String error, String token) {
        String errorHtml = error.isEmpty() ? ""
                : "<p class=\"error\" role=\"alert\">" + Html.escape(error) + "</p>";

        String body = """
                <h1>Добавление покупателя</h1>
                %s
                <form action="/customers/add" method="post" novalidate>
                    <input type="hidden" name="token" value="%s">
                    <label>Название
                        <input name="name" value="%s" required>
                    </label>
                    <label>Адрес
                        <input name="address" value="%s" required>
                    </label>
                    <label>Телефон
                        <input name="phone" type="tel" value="%s" required>
                    </label>
                    <label>Контактное лицо
                        <input name="contactPerson" value="%s" required>
                    </label>
                    <div class="actions">
                        <button class="button" type="submit">Сохранить</button>
                        <button class="button secondary" type="button" onclick="window.close()">Отмена</button>
                    </div>
                </form>
                """.formatted(errorHtml, Html.escape(token), Html.escape(data.name()), Html.escape(data.address()),
                        Html.escape(data.phone()), Html.escape(data.contactPerson()));

        return Html.page("Добавление покупателя", body);
    }

    public String success(long customerId) {
        String body = """
                <h1>Покупатель добавлен</h1>
                <p>Присвоен ID: %d</p>
                <button class="button" type="button" onclick="window.close()">Закрыть вкладку</button>
                <p>После закрытия вкладки список покупателей обновится.</p>
                """.formatted(customerId);
        return Html.page("Покупатель добавлен", body);
    }
}
