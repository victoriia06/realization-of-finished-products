package ru.lab.finishedgoods.web.view;

/** Только браузерная логика открытия вкладки и обновления текущего URL. */
public final class WindowRefresh {
    private WindowRefresh() {}

    public static String script() {
        return """
                <script>
                (() => {
                    let child = null;
                    let timer = null;
                    let fallback = false;
                    const links = document.querySelectorAll("[data-customer-form]");

                    function refreshWhenClosed() {
                        if (child && child.closed) {
                            clearInterval(timer);
                            child = null;
                            location.reload();
                        }
                    }

                    links.forEach(link => link.addEventListener("click", event => {
                        if (child && !child.closed) {
                            event.preventDefault();
                            child.focus();
                            return;
                        }
                        child = window.open(link.href, link.target);
                        if (!child) {
                            fallback = true;
                            return;
                        }
                        event.preventDefault();
                        clearInterval(timer);
                        timer = setInterval(refreshWhenClosed, 250);
                    }));

                    window.addEventListener("focus", () => {
                        if (fallback) {
                            location.reload();
                            return;
                        }
                        refreshWhenClosed();
                    });
                })();
                </script>
                """;
    }
}
