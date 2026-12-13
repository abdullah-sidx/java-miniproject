package com.bank.atm.model;

import com.bank.atm.exception.AccountLockedException;
import com.bank.atm.exception.DailyLimitExceededException;
import com.bank.atm.exception.InsufficientBalanceException;
import com.bank.atm.exception.InvalidPinException;

import java.time.LocalDate;

public abstract class Account {

    public static final double DAILY_WITHDRAWAL_LIMIT = 25000.0;
    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final int PIN_LENGTH = 4;
    public static final String ACCOUNT_TYPE_SAVINGS = "SAVINGS";
    public static final String ACCOUNT_TYPE_CURRENT = "CURRENT";

    public enum Status {
        ACTIVE,
        BLOCKED
    }

    private String accountNumber;
    private String holderName;
    private String pin;
    private double balance;
    private Status status;
    private int failedAttempts;
    private double dailyWithdrawn;
    private LocalDate lastWithdrawalDate;

    protected Account(String accountNumber, String holderName, String pin, double openingBalance) {
        if (!isValidPin(pin)) {
            throw new IllegalArgumentException("PIN must be exactly " + PIN_LENGTH + " digits.");
        }
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = openingBalance;
        this.status = Status.ACTIVE;
        this.failedAttempts = 0;
        this.dailyWithdrawn = 0.0;
        this.lastWithdrawalDate = null;
    }

    public void deposit(double amount) {
        requirePositiveAmount(amount);
        balance += amount;
    }

    // Polymorphic method: implemented differently in SavingsAccount and CurrentAccount
    public abstract void withdraw(double amount)
            throws InsufficientBalanceException, DailyLimitExceededException, AccountLockedException;

    public abstract String getAccountType();

    public void changePin(String oldPin, String newPin) throws InvalidPinException {
        if (!verifyPin(oldPin)) {
            throw new InvalidPinException("Current PIN is incorrect.");
        }
        if (!isValidPin(newPin)) {
            throw new InvalidPinException("New PIN must be exactly " + PIN_LENGTH + " digits.");
        }
        if (verifyPin(newPin)) {
            throw new InvalidPinException("New PIN must be different from the current PIN.");
        }
        this.pin = newPin;
    }

    public boolean verifyPin(String inputPin) {
        return inputPin != null && this.pin.equals(inputPin.trim());
    }

    public boolean registerFailedAttempt() {
        failedAttempts++;
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            status = Status.BLOCKED;
            return true;
        }
        return false;
    }

    public void resetFailedAttempts() {
        failedAttempts = 0;
    }

    public double getDailyRemaining() {
        double usedToday = LocalDate.now().equals(lastWithdrawalDate) ? dailyWithdrawn : 0.0;
        return Math.max(0.0, DAILY_WITHDRAWAL_LIMIT - usedToday);
    }

    protected void prepareWithdrawal(double amount)
            throws AccountLockedException, DailyLimitExceededException {
        requirePositiveAmount(amount);
        if (status == Status.BLOCKED) {
            throw new AccountLockedException("Account " + accountNumber
                    + " is BLOCKED. Please contact the bank administrator.");
        }
        LocalDate today = LocalDate.now();
        if (!today.equals(lastWithdrawalDate)) {
            dailyWithdrawn = 0.0;
            lastWithdrawalDate = today;
        }
        if (dailyWithdrawn + amount > DAILY_WITHDRAWAL_LIMIT) {
            throw new DailyLimitExceededException("Daily withdrawal limit of "
                    + formatMoney(DAILY_WITHDRAWAL_LIMIT) + " exceeded. Remaining today: "
                    + formatMoney(getDailyRemaining()));
        }
    }

    protected void commitWithdrawal(double amount) {
        balance -= amount;
        dailyWithdrawn += amount;
        lastWithdrawalDate = LocalDate.now();
    }

    protected static void requirePositiveAmount(double amount) {
        if (amount <= 0.0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Amount must be a positive number.");
        }
    }

    private static boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{" + PIN_LENGTH + "}");
    }

    public static String formatMoney(double amount) {
        return String.format("Rs. %.2f", amount);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    public Status getStatus() {
        return status;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public double getDailyWithdrawn() {
        return dailyWithdrawn;
    }

    public LocalDate getLastWithdrawalDate() {
        return lastWithdrawalDate;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setDailyWithdrawn(double dailyWithdrawn) {
        this.dailyWithdrawn = dailyWithdrawn;
    }

    public void setLastWithdrawalDate(LocalDate lastWithdrawalDate) {
        this.lastWithdrawalDate = lastWithdrawalDate;
    }
}
