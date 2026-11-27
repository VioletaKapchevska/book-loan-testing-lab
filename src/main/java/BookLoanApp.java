import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class BookLoanApp {
    private static final int MAX_DAYS = 21; //14-21 used for regression testing
    private final Map<String, Integer> stock = new LinkedHashMap<>(
            Map.of("Dune", 1, "The Hobbit", 2));
    private final Map<Integer, Loan> loans = new LinkedHashMap<>();
    private int nextId = 1;

    private record Loan(String book, int days) {}
    private record Result(String message, boolean success) {}

    public static void main(String[] args) throws IOException {
        var app = new BookLoanApp();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8086), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                String path = exchange.getRequestURI().getPath();
                String method = exchange.getRequestMethod();
                if ("GET".equals(method) && "/".equals(path)) {
                    String notice = exchange.getRequestURI().getQuery();
                    Result result = switch (notice == null ? "" : notice) {
                        case "borrowed" -> new Result("Book borrowed", true);
                        case "returned" -> new Result("Book returned", true);
                        default -> null;
                    };
                    byte[] html = app.page(result).getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                    exchange.getResponseHeaders().set("Cache-Control", "no-store");
                    exchange.sendResponseHeaders(200, html.length);
                    exchange.getResponseBody().write(html);
                } else if ("POST".equals(method) && ("/borrow".equals(path) || "/return".equals(path))) {
                    Map<String, String> fields = readFields(exchange.getRequestBody().readAllBytes());
                    Result result = "/borrow".equals(path) ? app.borrow(fields) : app.returnBook(fields);
                    if (result.success()) {
                        exchange.getResponseHeaders().set("Location",
                                "/borrow".equals(path) ? "/?borrowed" : "/?returned");
                        exchange.sendResponseHeaders(303, -1);
                    } else {
                        byte[] html = app.page(result).getBytes(StandardCharsets.UTF_8);
                        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                        exchange.sendResponseHeaders(200, html.length);
                        exchange.getResponseBody().write(html);
                    }
                } else {
                    exchange.sendResponseHeaders(404, -1);
                }
            }
        });
        server.start();
        System.out.println("Open http://127.0.0.1:8086 in Chrome.");
    }

    private Result borrow(Map<String, String> fields) {
        String book = fields.getOrDefault("book", "");
        if (!stock.containsKey(book)) {
            return new Result("Select a book", false);
        }
        int days = readNumber(fields.get("days"));
        if (days < 1 || days > MAX_DAYS) {
            return new Result("Enter a whole number from 1 to " + MAX_DAYS, false);
        }
        int available = stock.get(book);
        if (available == 0) {
            return new Result("No copies available", false);
        }
        loans.put(nextId++, new Loan(book, days));
        stock.put(book, available - 1);
        return new Result("Book borrowed", true);
    }

    private Result returnBook(Map<String, String> fields) {
        Loan loan = loans.remove(readNumber(fields.get("loanId")));
        if (loan == null) {
            return new Result("Loan not found", false);
        }
        stock.put(loan.book(), stock.get(loan.book()) + 1);
        return new Result("Book returned", true);
    }

    private static int readNumber(String value) {
        try {
            return Integer.parseInt(value == null ? "" : value.strip());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static Map<String, String> readFields(byte[] body) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (String field : new String(body, StandardCharsets.UTF_8).split("&")) {
            String[] pair = field.split("=", 2);
            if (pair.length == 2) {
                fields.put(pair[0], URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
            }
        }
        return fields;
    }

    private String page(Result result) {
        StringBuilder books = new StringBuilder();
        StringBuilder options = new StringBuilder();
        stock.forEach((book, available) -> {
            books.append("<li>").append(book).append(" — ").append(available).append(" available</li>");
            options.append("<option>").append(book).append("</option>");
        });
        StringBuilder entries = new StringBuilder();
        loans.forEach((id, loan) -> entries.append("""
                <li data-loan-id="%d">%s — %d days
                  <form method="post" action="/return">
                    <input type="hidden" name="loanId" value="%d">
                    <button type="submit">Return</button>
                  </form>
                </li>
                """.formatted(id, loan.book(), loan.days(), id)));
        String message = result == null ? "" : (result.success()
                ? "<p id='success-message' role='status'>" + result.message() + "</p>"
                : "<p id='error-message' role='alert'>" + result.message() + "</p>");
        return """
                <!doctype html>
                <html lang="en">
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Book Loan Lab</title>
                <style>
                  body { margin: 0; background: #f5f2ea; color: #25291f; font: 1rem system-ui, sans-serif; }
                  main { max-width: 38rem; margin: 2rem auto; padding: 0 1rem; }
                  h1, h2 { font-family: Georgia, serif; }
                  section { background: #fff; padding: 1rem 1.4rem; margin-bottom: 1rem; border-radius: .65rem; }
                  label { display: block; margin: .75rem 0 .25rem; font-weight: 600; }
                  input, select, button { font: inherit; padding: .55rem; }
                  button { background: #294c3a; color: white; border: 0; border-radius: .35rem; margin: .5rem 0; }
                  [role=alert] { color: #a12b25; }
                </style>
                <main>
                  <h1>Book Loan Lab</h1>
                  <section><h2>Catalog</h2><ul id="catalog">%s</ul></section>
                  <section>
                    <h2>Borrow a book</h2>
                    <form method="post" action="/borrow">
                      <label for="book">Book</label>
                      <select id="book" name="book"><option value="">Select a book</option>%s</select>
                      <label for="days">Loan period (1–%d days)</label>
                      <input id="days" name="days" inputmode="numeric">
                      <div><button id="borrow" type="submit">Borrow</button></div>
                    </form>
                    %s
                  </section>
                  <section><h2>Active loans</h2><ul id="loans">%s</ul></section>
                </main>
                </html>
                """.formatted(books, options, MAX_DAYS, message, entries);
    }
}
