import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class BankingServer {
    public static void main(String[] args) throws Exception {
        BankDatabase.loadAccounts();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve static HTML files
        server.createContext("/", exchange -> {
            String path = "web" + exchange.getRequestURI().getPath();
            if (path.equals("web/")) path = "web/index.html";

            File file = new File(path);
            if (file.exists()) {
                byte[] bytes = new FileInputStream(file).readAllBytes();
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            } else {
                byte[] notFound = "404 Not Found".getBytes();
                exchange.sendResponseHeaders(404, notFound.length);
                exchange.getResponseBody().write(notFound);
            }
            exchange.close();
        });

        // Create account
        server.createContext("/create", exchange -> {
            handleRequest(exchange, params -> {
                BankDatabase.createAccount(params[0], params[1], params[2], Double.parseDouble(params[3]));
                return "✅ Account created for " + params[1];
            });
        });

        // Deposit
        server.createContext("/deposit", exchange -> {
            handleRequest(exchange, params -> {
                BankAccount acc = BankDatabase.getAccount(params[0]);
                if (acc != null && acc.checkPin(params[1])) {
                    acc.deposit(Double.parseDouble(params[2]));
                    BankDatabase.saveAccounts();
                    return "✅ Deposit successful! Balance: " + acc.getBalance();
                }
                return "❌ Invalid account or PIN!";
            });
        });

        // Withdraw
        server.createContext("/withdraw", exchange -> {
            handleRequest(exchange, params -> {
                BankAccount acc = BankDatabase.getAccount(params[0]);
                if (acc != null && acc.checkPin(params[1]) && acc.withdraw(Double.parseDouble(params[2]))) {
                    BankDatabase.saveAccounts();
                    return "✅ Withdrawal successful! Balance: " + acc.getBalance();
                }
                return "❌ Failed! Check account/PIN/balance.";
            });
        });

        // Balance
        server.createContext("/balance", exchange -> {
            handleRequest(exchange, params -> {
                BankAccount acc = BankDatabase.getAccount(params[0]);
                if (acc != null && acc.checkPin(params[1])) {
                    return "👤 Account Holder: " + acc.getHolderName() + " | 💰 Balance: " + acc.getBalance();
                }
                return "❌ Invalid account or PIN!";
            });
        });

        // Transfer
        server.createContext("/transfer", exchange -> {
            handleRequest(exchange, params -> {
                BankAccount sender = BankDatabase.getAccount(params[0]);
                BankAccount receiver = BankDatabase.getAccount(params[2]);
                if (sender != null && receiver != null && sender.checkPin(params[1])) {
                    double amt = Double.parseDouble(params[3]);
                    if (sender.transfer(receiver, amt)) {
                        BankDatabase.saveAccounts();
                        return "✅ Transfer Successful! Sender Balance: " + sender.getBalance();
                    }
                    return "❌ Transfer Failed (Insufficient Balance)";
                }
                return "❌ Invalid details!";
            });
        });

        System.out.println("🚀 Server running on http://localhost:8080/");
        server.start();
    }

    private static void handleRequest(HttpExchange exchange, RequestHandler handler) throws IOException {
    if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        // Parse safely
        String[] pairs = body.split("&");
        String[] params = new String[pairs.length];
        for (int i = 0; i < pairs.length; i++) {
            String[] keyVal = pairs[i].split("=", 2);
            params[i] = keyVal.length > 1 ? URLDecoder.decode(keyVal[1], "UTF-8") : "";
        }

        String resp = handler.handle(params);

        byte[] responseBytes = resp.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.getResponseBody().close();
    } else {
        String msg = "405 Method Not Allowed";
        exchange.sendResponseHeaders(405, msg.length());
        exchange.getResponseBody().write(msg.getBytes());
        exchange.getResponseBody().close();
    }
}


    @FunctionalInterface
    interface RequestHandler { String handle(String[] params); }
}
