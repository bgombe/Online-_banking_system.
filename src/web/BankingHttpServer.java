package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientFundsException;
import model.Account;
import model.Transaction;
import model.User;
import service.AuthenticationService;
import service.BankingService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;



public class BankingHttpServer {

    private static final int PORT = 8080; // http://localhost:8080

    private final BankingService bankingService;
    private final AuthenticationService authService;

    public BankingHttpServer() {
        this.bankingService = new BankingService();
        this.authService = new AuthenticationService();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", this::handleStaticFiles);
        server.createContext("/api/login", this::handleLogin);
        server.createContext("/api/logout", this::handleLogout);
        server.createContext("/api/register", this::handleRegister);
        server.createContext("/api/balance", this::handleBalance);
        server.createContext("/api/deposit", this::handleDeposit);
        server.createContext("/api/withdraw", this::handleWithdraw);
        server.createContext("/api/transfer", this::handleTransfer);
        server.createContext("/api/transactions", this::handleTransactions);

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("HTTP server started at http://localhost:" + PORT);
    }

    private void handleStaticFiles(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            serveFile(exchange, "frontend/index.html", "text/html; charset=utf-8");
            return;
        }

        if (path.startsWith("/frontend/")) {
            String relative = path.substring(1);
            String contentType = contentType(relative);
            serveFile(exchange, relative, contentType);
            return;
        }

        if (path.startsWith("/api/")) {
            sendJson(exchange, 404, map("message", "Not found"));
            return;
        }

        String relative = "frontend" + path;
        serveFile(exchange, relative, contentType(relative));
    }

    private void serveFile(HttpExchange exchange, String relativePath, String contentType) throws IOException {
        File file = new File(relativePath);
        if (!file.exists() || file.isDirectory()) {
            sendText(exchange, 404, "Not found");
            return;
        }

        byte[] bytes;
        try (FileInputStream fis = new FileInputStream(file)) {
            bytes = fis.readAllBytes();
        }

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String contentType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (lower.endsWith(".json")) return "application/json; charset=utf-8";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        Map<String, Object> req = readJson(exchange);
        String username = asString(req.get("username"));
        String password = asString(req.get("password"));

        try {
            boolean ok = authService.authenticate(username, password);
            if (!ok) {
                sendJson(exchange, 401, map("message", "Invalid username or password"));
                return;
            }
            User u = authService.getCurrentUser();
            sendJson(exchange, 200, map(
                    "message", "Login successful",
                    "username", u.getUsername(),
                    "accountNumber", u.getAccountNumber(),
                    "token", "demo-token"
            ));
        } catch (Exception e) {
            sendJson(exchange, 500, map("message", e.getMessage()));
        }
    }

    private void handleLogout(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        authService.logout();
        sendJson(exchange, 200, map("message", "Logged out"));
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        Map<String, Object> req = readJson(exchange);

        String username = asString(req.get("username"));
        String password = asString(req.get("password"));
        String fullName = asString(req.get("fullName"));
        String email = asString(req.get("email"));
        String accountType = asString(req.get("accountType"));
        double initialDeposit = asDouble(req.get("initialDeposit"));

        String accountNumber = "ACC" + System.currentTimeMillis() + String.format("%04d", (int) (Math.random() * 10000));

        try {
            Account created = bankingService.createAccount(accountType, accountNumber, fullName, initialDeposit);
            boolean registered = authService.registerUser(username, password, fullName, email, accountNumber);
            if (!registered) {
                sendJson(exchange, 409, map("message", "Username already exists"));
                return;
            }
            sendJson(exchange, 200, map(
                    "message", "Registration successful",
                    "accountNumber", accountNumber,
                    "accountType", created.getAccountType(),
                    "initialDeposit", initialDeposit
            ));
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, map("message", e.getMessage()));
        }
    }

    private void handleBalance(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        String accountNumber = queryParam(exchange.getRequestURI(), "accountNumber");
        if (accountNumber == null || accountNumber.isBlank()) {
            sendJson(exchange, 400, map("message", "accountNumber is required"));
            return;
        }
        try {
            double balance = bankingService.checkBalance(accountNumber);
            Account a = bankingService.getAccount(accountNumber);
            sendJson(exchange, 200, map(
                    "accountNumber", accountNumber,
                    "balance", balance,
                    "accountType", a.getAccountType()
            ));
        } catch (AccountNotFoundException e) {
            sendJson(exchange, 404, map("message", e.getMessage()));
        }
    }

    private void handleDeposit(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        Map<String, Object> req = readJson(exchange);
        String accountNumber = asString(req.get("accountNumber"));
        double amount = asDouble(req.get("amount"));

        try {
            bankingService.deposit(accountNumber, amount);
            double newBalance = bankingService.checkBalance(accountNumber);
            sendJson(exchange, 200, map("newBalance", newBalance));
        } catch (AccountNotFoundException e) {
            sendJson(exchange, 404, map("message", e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 400, map("message", e.getMessage()));
        }
    }

    private void handleWithdraw(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        Map<String, Object> req = readJson(exchange);
        String accountNumber = asString(req.get("accountNumber"));
        double amount = asDouble(req.get("amount"));

        try {
            bankingService.withdraw(accountNumber, amount);
            double newBalance = bankingService.checkBalance(accountNumber);
            sendJson(exchange, 200, map("newBalance", newBalance));
        } catch (AccountNotFoundException e) {
            sendJson(exchange, 404, map("message", e.getMessage()));
        } catch (InsufficientFundsException e) {
            sendJson(exchange, 409, map("message", e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 400, map("message", e.getMessage()));
        }
    }

    private void handleTransfer(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        Map<String, Object> req = readJson(exchange);
        String fromAccountNumber = asString(req.get("fromAccountNumber"));
        String toAccountNumber = asString(req.get("toAccountNumber"));
        double amount = asDouble(req.get("amount"));

        try {
            bankingService.transfer(fromAccountNumber, toAccountNumber, amount);
            double newBalanceFrom = bankingService.checkBalance(fromAccountNumber);
            sendJson(exchange, 200, map("newBalanceFrom", newBalanceFrom));
        } catch (AccountNotFoundException e) {
            sendJson(exchange, 404, map("message", e.getMessage()));
        } catch (InsufficientFundsException e) {
            sendJson(exchange, 409, map("message", e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 400, map("message", e.getMessage()));
        }
    }

    private void handleTransactions(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, map("message", "Method not allowed"));
            return;
        }
        String accountNumber = queryParam(exchange.getRequestURI(), "accountNumber");
        if (accountNumber == null || accountNumber.isBlank()) {
            sendJson(exchange, 400, map("message", "accountNumber is required"));
            return;
        }

        try {
            List<Transaction> tx = bankingService.getTransactionHistory(accountNumber);
            List<Map<String, Object>> txOut = tx.stream().map(t -> {
                Map<String, Object> m = new HashMap<>();
                m.put("transactionId", t.getTransactionId());
                m.put("type", t.getType());
                m.put("amount", t.getAmount());
                m.put("timestamp", t.getTimestamp().toString());
                m.put("description", t.getDescription());
                return m;
            }).collect(java.util.stream.Collectors.toList());

            sendJson(exchange, 200, map("transactions", txOut));
        } catch (AccountNotFoundException e) {
            sendJson(exchange, 404, map("message", e.getMessage()));
        }
    }

    private static String queryParam(URI uri, String key) {
        String q = uri.getRawQuery();
        if (q == null) return null;
        for (String part : q.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) return kv[1];
        }
        return null;
    }

    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return m;
    }

    private Map<String, Object> readJson(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            // Minimal JSON parsing: expect flat JSON with primitive values.
            // This is not a full JSON parser but sufficient for the UI payload.
            return SimpleJson.parseObject(body);
        }
    }

    private static String asString(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static double asDouble(Object v) {
        if (v == null) return 0.0;
        if (v instanceof Number n) return n.doubleValue();
        return Double.parseDouble(String.valueOf(v));
    }

    private void sendJson(HttpExchange exchange, int status, Map<String, Object> payload) throws IOException {
        String json = SimpleJson.toJson(payload);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Extremely small JSON helper for flat objects of primitives/strings.
    static class SimpleJson {
        static Map<String, Object> parseObject(String s) {
            s = s == null ? "" : s.trim();
            Map<String, Object> out = new HashMap<>();
            if (s.isEmpty() || s.equals("{}")) return out;

            // remove { }
            if (s.startsWith("{")) s = s.substring(1);
            if (s.endsWith("}")) s = s.substring(0, s.length() - 1);

            // split by commas not inside quotes (naive but ok for simple payload)
            String[] parts = s.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            for (String part : parts) {
                String[] kv = part.split(":", 2);
                if (kv.length != 2) continue;
                String key = unquote(kv[0].trim());
                String rawVal = kv[1].trim();

                if (rawVal.equals("null")) {
                    out.put(key, null);
                } else if (rawVal.startsWith("\"") && rawVal.endsWith("\"")) {
                    out.put(key, unquote(rawVal));
                } else if (rawVal.equals("true") || rawVal.equals("false")) {
                    out.put(key, Boolean.parseBoolean(rawVal));
                } else {
                    try {
                        if (rawVal.contains(".")) out.put(key, Double.parseDouble(rawVal));
                        else out.put(key, Integer.parseInt(rawVal));
                    } catch (NumberFormatException e) {
                        out.put(key, unquote(rawVal));
                    }
                }
            }
            return out;
        }

        static String toJson(Map<String, Object> map) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            boolean first = true;
            for (var e : map.entrySet()) {
                if (!first) sb.append(",");
                first = false;
                sb.append('"').append(escape(e.getKey())).append('"').append(":");
                sb.append(toJsonValue(e.getValue()));
            }
            sb.append("}");
            return sb.toString();
        }

        static String toJsonValue(Object v) {
            if (v == null) return "null";
            if (v instanceof Number || v instanceof Boolean) return String.valueOf(v);
            if (v instanceof String s) return '"' + escape(s) + '"';
            if (v instanceof List<?> list) {
                StringBuilder sb = new StringBuilder();
                sb.append("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(toJsonValue(list.get(i)));
                }
                sb.append("]");
                return sb.toString();
            }
            if (v instanceof Map<?, ?> m) {
                StringBuilder sb = new StringBuilder();
                sb.append("{");
                boolean first = true;
                for (var en : m.entrySet()) {
                    if (!first) sb.append(",");
                    first = false;
                    sb.append('"').append(escape(String.valueOf(en.getKey()))).append('"').append(":");
                    sb.append(toJsonValue(en.getValue()));
                }
                sb.append("}");
                return sb.toString();
            }
            return '"' + escape(String.valueOf(v)) + '"';
        }

        static String escape(String s) {
            return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        }

        static String unquote(String s) {
            s = s.trim();
            if (s.startsWith("\"") && s.endsWith("\"")) return s.substring(1, s.length() - 1);
            return s;
        }
    }
}

