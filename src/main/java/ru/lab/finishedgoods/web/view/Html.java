package ru.lab.finishedgoods.web.view;

public final class Html {
    private Html() {}

    public static String escape(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String page(String title, String body) {
        return """
                <!doctype html>
                <html lang="ru">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>%s</title>
                <style>
                * { box-sizing: border-box; }
                body { margin: 0; background: #f3f5f8; color: #263248;
                       font-family: system-ui, sans-serif; line-height: 1.5; }
                main { max-width: 900px; margin: 48px auto; padding: 32px;
                       background: white; border: 1px solid #dce2eb; border-radius: 12px; }
                h1 { margin: 0 0 24px; font-size: 30px; }
                table { border-collapse: collapse; width: 100%%; }
                th, td { padding: 12px; border-bottom: 1px solid #dce2eb; text-align: left; }
                th { background: #eff3f9; }
                a { color: #2257a1; }
                .heading { display: flex; justify-content: space-between; align-items: baseline; gap: 12px; }
                .button { display: inline-block; background: #2257a1; color: white; text-decoration: none;
                          border: 0; border-radius: 6px; padding: 9px 16px; font: inherit; cursor: pointer; }
                .secondary { background: #e7edf5; color: #263248; }
                .filter-form { display: flex; flex-wrap: wrap; align-items: end;
                               gap: 10px; max-width: none; margin-bottom: 20px; }
                .filter-form label { flex: 1 1 220px; }
                .inline-form { display: inline-block; margin: 0 0 0 8px; }
                .delete-link { padding: 0; border: 0; background: transparent; color: #a02222;
                               text-decoration: underline; font: inherit; cursor: pointer; }
                form { display: grid; gap: 16px; max-width: 600px; }
                label { display: grid; gap: 5px; font-weight: 500; }
                input, select { width: 100%%; border: 1px solid #aebbd0; border-radius: 6px; padding: 10px; font: inherit; }
                .actions { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 8px; }
                .error { background: #fff1f1; color: #a02222; padding: 12px; border-radius: 6px; }
                .pager { display: flex; gap: 18px; align-items: center; flex-wrap: wrap; margin-top: 20px; }
                dl { display: grid; grid-template-columns: minmax(100px, 185px) 1fr; gap: 16px; }
                dt { color: #526179; } dd { margin: 0; overflow-wrap: anywhere; }
                @media (max-width: 600px) { main { margin: 12px; padding: 16px; overflow-x: auto; } }
                </style>
                </head>
                <body><main>%s</main></body>
                </html>
                """.formatted(escape(title), body);
    }

    public static String message(String message) {
        return page("Покупатели", "<h1>" + escape(message)
                + "</h1><p><a href='/customers'>К списку покупателей</a></p>");
    }
}
