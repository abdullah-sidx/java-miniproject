package com.bank.atm.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    public enum Type {
        DEPOSIT,
        WITHDRAW,
        TRANSFER_IN,
        TRANSFER_OUT,
        INTEREST,
        PIN_CHANGE
    }

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String accountNumber;
    private final Type type;
    private final double amount;
    private final LocalDateTime dateTime;
    private final double balanceAfter;

    public Transaction(String accountNumber, Type type, double amount, double balanceAfter) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
        this.balanceAfter = balanceAfter;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Type getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getFormattedDateTime() {
        return dateTime.format(FORMATTER);
    }

    @Override
    public String toString() {
        return getFormattedDateTime() + " | " + accountNumber + " | " + type
                + " | " + Account.formatMoney(amount)
                + " | Balance: " + Account.formatMoney(balanceAfter);
    }
}
