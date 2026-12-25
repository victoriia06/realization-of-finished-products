package ru.lab.finishedgoods.web.view;

import java.util.Map;

public final class CustomerDetailsView {
    public String render(Map<String, String> fields) {
        StringBuilder body = new StringBuilder("<h1>Карточка покупателя</h1><dl>");

        for (Map.Entry<String, String> field : fields.entrySet()) {
            body.append("<dt>").append(Html.escape(field.getKey())).append("</dt><dd>")
                    .append(Html.escape(field.getValue())).append("</dd>");
        }

        body.append("</dl><p>Для возврата к списку закройте вкладку.</p>");
        return Html.page("Карточка покупателя", body.toString());
    }
}
