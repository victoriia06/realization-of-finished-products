package ru.lab.finishedgoods.web.view;

import java.util.List;

public final class MainView {
    public String render(
            List<CustomerRow> rows, int count, int page, int pages,
            String previousUrl, String nextUrl, String token, String filter, String sort) {
        StringBuilder body = new StringBuilder("""
                <div class="heading">
                  <h1>Покупатели</h1>
                  <a class="button" data-customer-form href="/customers/add" target="customerForm">+ Добавить</a>
                </div>
                <form class="filter-form" action="/customers" method="get">
                  <label>Название покупателя
                    <input type="search" name="filter" value="%s" placeholder="Введите название">
                  </label>
                  <label>Сортировка
                    <select name="sort">
                      %s
                      %s
                      %s
                      %s
                    </select>
                  </label>
                  <button class="button" type="submit">Применить</button>
                  <a class="button secondary" href="/customers">Сбросить</a>
                </form>
                <table>
                <thead><tr><th>ID</th><th>Название</th><th>Телефон</th><th>Действия</th></tr></thead>
                <tbody>
                """.formatted(
                        Html.escape(filter),
                        sortOption("ID_ASC", "ID по возрастанию", sort),
                        sortOption("ID_DESC", "ID по убыванию", sort),
                        sortOption("NAME_ASC", "Название: А — Я", sort),
                        sortOption("NAME_DESC", "Название: Я — А", sort)));

        for (CustomerRow row : rows) {
            body.append("<tr><td>").append(row.id())
                    .append("</td><td><a href=\"").append(Html.escape(row.detailsUrl()))
                    .append("\" target=\"_blank\" rel=\"noopener\">")
                    .append(Html.escape(row.name())).append("</a></td><td>")
                    .append(Html.escape(row.phone())).append("</td><td><a href=\"")
                    .append(Html.escape(row.editUrl()))
                    .append("\" target=\"customerForm\" data-customer-form>Редактировать</a>")
                    .append(" <form class=\"inline-form\" method=\"post\" action=\"")
                    .append(Html.escape(row.deleteUrl()))
                    .append("\" onsubmit=\"return confirm('Удалить покупателя?')\">")
                    .append("<input type=\"hidden\" name=\"token\" value=\"")
                    .append(Html.escape(token))
                    .append("\"><button type=\"submit\" class=\"delete-link\">Удалить</button>")
                    .append("</form></td></tr>");
        }

        if (rows.isEmpty()) {
            body.append("<tr><td colspan='4'>Покупатели не найдены</td></tr>");
        }

        body.append("</tbody></table><div class='pager'>")
                .append(filter.isEmpty() ? "Всего покупателей: " : "Найдено покупателей: ")
                .append(count).append(" · Страница ").append(page).append(" из ").append(pages);

        if (!previousUrl.isEmpty()) {
            body.append(" <a href=\"").append(Html.escape(previousUrl)).append("\">Назад</a>");
        }
        if (!nextUrl.isEmpty()) {
            body.append(" <a href=\"").append(Html.escape(nextUrl)).append("\">Вперёд</a>");
        }

        body.append("</div>");
        body.append(WindowRefresh.script());
        return Html.page("Покупатели", body.toString());
    }

    private String sortOption(String value, String label, String selectedSort) {
        return "<option value=\"" + Html.escape(value) + "\""
                + (value.equals(selectedSort) ? " selected" : "")
                + ">" + Html.escape(label) + "</option>";
    }
}
