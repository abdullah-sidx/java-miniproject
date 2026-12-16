package com.bank.atm.web;

import com.bank.atm.model.Account;
import com.bank.atm.model.Transaction;
import com.bank.atm.service.Bank;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebServer {

    private final Bank bank;

    public WebServer(Bank bank) {
        this.bank = bank;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", ex -> serveFile(ex, "web/index.html", "text/html"));
        server.createContext("/style.css", ex -> serveFile(ex, "web/style.css", "text/css"));

        server.createContext("/api/login", ex -> handle(ex, p -> {
            Account acc = bank.authenticate(p.get("acc"), p.get("pin"));
            return formatAccount(acc);
        }));

        server.createContext("/api/admin-login", ex -> handle(ex, p -> {
            bank.authenticateAdmin(p.get("user"), p.get("pin"));
            return "OK";
        }));

        server.createContext("/api/balance", ex -> handle(ex, p -> {
            Account acc = bank.findAccount(p.get("acc"));
            if (acc == null) throw new IllegalArgumentException("Account not found.");
            return formatAccount(acc);
        }));

        server.createContext("/api/deposit", ex -> handle(ex, p -> {
            double amount = parseAmount(p.get("amount"));
            bank.deposit(p.get("acc"), amount);
            return "Deposited " + Account.formatMoney(amount) + ".";
        }));

        server.createContext("/api/withdraw", ex -> handle(ex, p -> {
            double amount = parseAmount(p.get("amount"));
            bank.withdraw(p.get("acc"), amount);
            return "Withdrawn " + Account.formatMoney(amount) + ".";
        }));

        server.createContext("/api/transfer", ex -> handle(ex, p -> {
            double amount = parseAmount(p.get("amount"));
            bank.transfer(p.get("from"), p.get("to"), amount);
            return "Transferred " + Account.formatMoney(amount) + " to " + p.get("to") + ".";
        }));

        server.createContext("/api/change-pin", ex -> handle(ex, p -> {
            bank.changePin(p.get("acc"), p.get("oldPin"), p.get("newPin"));
            return "PIN changed successfully.";
        }));

        server.createContext("/api/mini-statement", ex -> handle(ex, p -> {
            int count = 50;
            try {
                count = Integer.parseInt(p.getOrDefault("count", "50"));
            } catch (Exception ignored) {
                count = 50;
            }
            List<Transaction> list = bank.getStatement(p.get("acc"), p.get("type"), count);
            if (list.isEmpty()) return "No transactions yet.";
            StringBuilder sb = new StringBuilder();
            for (Transaction t : list) sb.append(t).append("\n");
            return sb.toString();
        }));

        server.createContext("/api/export-statement", ex -> handle(ex, p -> {
            List<Transaction> list = bank.getStatement(p.get("acc"), p.get("type"), 1000);
            StringBuilder sb = new StringBuilder("Date,Account,Type,Amount,Balance After\n");
            for (Transaction t : list) {
                sb.append(t.getFormattedDateTime()).append(",")
                  .append(t.getAccountNumber()).append(",")
                  .append(t.getType()).append(",")
                  .append(String.format("%.2f", t.getAmount())).append(",")
                  .append(String.format("%.2f", t.getBalanceAfter())).append("\n");
            }
            return sb.toString();
        }));

        server.createContext("/api/admin/create", ex -> handle(ex, p -> {
            double balance = parseAmount(p.get("balance"));
            Account created = bank.createAccount(p.get("type"), p.get("name"), p.get("pin"), balance);
            return "Account created! Account Number: " + created.getAccountNumber();
        }));

        server.createContext("/api/admin/block", ex -> handle(ex, p -> {
            bank.blockAccount(p.get("acc"));
            return "Account " + p.get("acc") + " is now BLOCKED.";
        }));

        server.createContext("/api/admin/unblock", ex -> handle(ex, p -> {
            bank.unblockAccount(p.get("acc"));
            return "Account " + p.get("acc") + " is now ACTIVE.";
        }));

        server.createContext("/api/admin/apply-interest", ex -> handle(ex, p -> {
            double total = bank.applyMonthlySavingsInterest();
            return "Monthly savings interest applied. Total credited: " + Account.formatMoney(total) + ".";
        }));

        server.createContext("/api/admin/accounts", ex -> handle(ex, p -> {
            StringBuilder sb = new StringBuilder();
            for (Account a : bank.getAllAccounts()) {
                sb.append(a.getAccountNumber()).append(" | ")
                  .append(a.getHolderName()).append(" | ")
                  .append(a.getAccountType()).append(" | ")
                  .append(Account.formatMoney(a.getBalance())).append(" | ")
                  .append(a.getStatus()).append("\n");
            }
            return sb.toString();
        }));

        server.createContext("/api/admin/transactions", ex -> handle(ex, p -> {
            List<Transaction> list = bank.getAllTransactions();
            if (list.isEmpty()) return "No transactions yet.";
            StringBuilder sb = new StringBuilder();
            for (Transaction t : list) sb.append(t).append("\n");
            return sb.toString();
        }));

        server.createContext("/api/admin/stats", ex -> handle(ex, p -> {
            List<Account> accounts = bank.getAllAccounts();
            List<Transaction> transactions = bank.getAllTransactions();
            long active = accounts.stream().filter(a -> a.getStatus() == Account.Status.ACTIVE).count();
            long blocked = accounts.size() - active;
            double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
            double deposits = transactions.stream()
                    .filter(t -> t.getType() == Transaction.Type.DEPOSIT)
                    .mapToDouble(Transaction::getAmount).sum();
            double withdrawals = transactions.stream()
                    .filter(t -> t.getType() == Transaction.Type.WITHDRAW
                            || t.getType() == Transaction.Type.TRANSFER_OUT)
                    .mapToDouble(Transaction::getAmount).sum();
            return active + "|" + blocked + "|" + accounts.size() + "|" + Account.formatMoney(totalBalance)
                    + "|" + Account.formatMoney(deposits) + "|" + Account.formatMoney(withdrawals)
                    + "|" + transactions.size();
        }));

        server.start();
        System.out.println("ATM Web Server running at http://localhost:" + port);
    }

    @FunctionalInterface
    private interface ApiAction {
        String run(Map<String, String> params) throws Exception;
    }

    private void handle(HttpExchange ex, ApiAction action) throws IOException {
        try {
            String result = action.run(parseQuery(ex));
            send(ex, 200, "text/plain; charset=UTF-8", result.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Error";
            send(ex, 400, "text/plain; charset=UTF-8", msg.getBytes(StandardCharsets.UTF_8));
        }
    }

    private void serveFile(HttpExchange ex, String filePath, String contentType) throws IOException {
        byte[] bytes = Files.readAllBytes(Path.of(filePath));
        send(ex, 200, contentType + "; charset=UTF-8", bytes);
    }

    private void send(HttpExchange ex, int status, String contentType, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }

    private Map<String, String> parseQuery(HttpExchange ex) {
        Map<String, String> map = new HashMap<>();
        String query = ex.getRequestURI().getRawQuery();
        if (query == null || query.isEmpty()) return map;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, val);
        }
        return map;
    }

    private String formatAccount(Account acc) {
        return acc.getAccountNumber() + "|" + acc.getHolderName() + "|"
                + acc.getAccountType() + "|" + Account.formatMoney(acc.getBalance()) + "|"
                + acc.getStatus() + "|" + Account.formatMoney(acc.getDailyRemaining());
    }

    private double parseAmount(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }
}
