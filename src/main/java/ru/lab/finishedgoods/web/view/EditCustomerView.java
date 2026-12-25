package ru.lab.finishedgoods.web.view;

public final class EditCustomerView {
    public String render(long id, String actionUrl, CustomerFormData data, String error, String token) {
        String errorHtml = error.isEmpty() ? ""
                : "<p class=\"error\" role=\"alert\">" + Html.escape(error) + "</p>";

        String body = """
                <h1>Редактирование покупателя</h1>
                <p>ID: %d</p>
                %s
                <form action="%s" method="post" novalidate>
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
                """.formatted(id, errorHtml, Html.escape(actionUrl), Html.escape(token),
                        Html.escape(data.name()), Html.escape(data.address()),
                        Html.escape(data.phone()), Html.escape(data.contactPerson()));

        return Html.page("Редактирование покупателя", body);
    }

    public String success(long id) {
        String body = """
                <h1>Изменения сохранены</h1>
                <p>ID покупателя: %d</p>
                <button class="button" type="button" onclick="window.close()">Закрыть вкладку</button>
                <p>После закрытия вкладки список покупателей обновится.</p>
                """.formatted(id);
        return Html.page("Изменения сохранены", body);
    }
}
