package com.bank.atm.service;

import com.bank.atm.exception.AccountLockedException;
import com.bank.atm.exception.DailyLimitExceededException;
import com.bank.atm.exception.InsufficientBalanceException;
import com.bank.atm.exception.InvalidPinException;
import com.bank.atm.model.Account;
import com.bank.atm.model.CurrentAccount;
import com.bank.atm.model.SavingsAccount;
import com.bank.atm.model.Transaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Bank {

    public static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PIN = "admin123";
    private static final int STARTING_ACCOUNT_NUMBER = 1001;

    private final HashMap<String, Account> accounts = new HashMap<>();
    private final ArrayList<Transaction> transactions = new ArrayList<>();
    private int nextAccountNumber = STARTING_ACCOUNT_NUMBER;

    public Bank() {
        seedDemoAccounts();
    }

    private void seedDemoAccounts() {
        createAccount(Account.ACCOUNT_TYPE_SAVINGS, "Aarav Sharma", "1234", 5000.0);
        createAccount(Account.ACCOUNT_TYPE_CURRENT, "Diya Verma", "5678", 2000.0);
    }

    public Account createAccount(String accountType, String holderName, String pin, double openingBalance) {
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Account holder name is required.");
        }
        if (openingBalance < 0.0 || Double.isNaN(openingBalance) || Double.isInfinite(openingBalance)) {
            throw new IllegalArgumentException("Opening deposit cannot be negative.");
        }

        String accountNumber = String.valueOf(nextAccountNumber++);
        Account account;
        if (Account.ACCOUNT_TYPE_SAVINGS.equalsIgnoreCase(accountType)) {
            account = new SavingsAccount(accountNumber, holderName.trim(), pin, openingBalance);
        } else if (Account.ACCOUNT_TYPE_CURRENT.equalsIgnoreCase(accountType)) {
            account = new CurrentAccount(accountNumber, holderName.trim(), pin, openingBalance);
        } else {
            throw new IllegalArgumentException("Unknown account type: " + accountType);
        }

        accounts.put(accountNumber, account);
        return account;
    }

    public Account findAccount(String accountNumber) {
        if (accountNumber == null) {
            return null;
        }
        return accounts.get(accountNumber.trim());
    }

    public Account authenticate(String accountNumber, String pin)
            throws InvalidPinException, AccountLockedException {
        Account account = findAccount(accountNumber);
        if (account == null) {
            throw new InvalidPinException("Account not found: " + accountNumber);
        }
        if (account.getStatus() == Account.Status.BLOCKED) {
            throw new AccountLockedException("Account " + account.getAccountNumber()
                    + " is BLOCKED. Contact admin.");
        }
        if (!account.verifyPin(pin)) {
            boolean blockedNow = account.registerFailedAttempt();
            if (blockedNow) {
                throw new AccountLockedException("3 wrong PINs entered. Account "
                        + account.getAccountNumber() + " is now BLOCKED.");
            }
            int left = Account.MAX_FAILED_ATTEMPTS - account.getFailedAttempts();
            throw new InvalidPinException("Incorrect PIN. " + left + " attempt(s) left.");
        }
        account.resetFailedAttempts();
        return account;
    }

    public void authenticateAdmin(String username, String pin) throws InvalidPinException {
        if (!ADMIN_USERNAME.equals(username) || !ADMIN_PIN.equals(pin)) {
            throw new InvalidPinException("Invalid admin username or PIN.");
        }
    }

    public void deposit(String accountNumber, double amount) {
        Account account = requireAccount(accountNumber);
        account.deposit(amount);
        recordTransaction(account, Transaction.Type.DEPOSIT, amount);
    }

    public void withdraw(String accountNumber, double amount)
            throws InsufficientBalanceException, DailyLimitExceededException, AccountLockedException {
        Account account = requireAccount(accountNumber);
        account.withdraw(amount);
        recordTransaction(account, Transaction.Type.WITHDRAW, amount);
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, double amount)
            throws InsufficientBalanceException, DailyLimitExceededException, AccountLockedException {
        Account from = requireAccount(fromAccountNumber);
        Account to = requireAccount(toAccountNumber);

        if (from.getAccountNumber().equals(to.getAccountNumber())) {
            throw new IllegalArgumentException("Source and destination accounts must be different.");
        }
        if (to.getStatus() == Account.Status.BLOCKED) {
            throw new AccountLockedException("Destination account " + to.getAccountNumber() + " is BLOCKED.");
        }

        // Save state so we can roll back if anything fails
        double fromBalanceBefore = from.getBalance();
        double toBalanceBefore = to.getBalance();
        double fromDailyBefore = from.getDailyWithdrawn();
        LocalDate fromDateBefore = from.getLastWithdrawalDate();

        try {
            from.withdraw(amount);
            to.deposit(amount);
            recordTransaction(from, Transaction.Type.TRANSFER_OUT, amount);
            recordTransaction(to, Transaction.Type.TRANSFER_IN, amount);
        } catch (InsufficientBalanceException | DailyLimitExceededException
                 | AccountLockedException | RuntimeException e) {
            from.setBalance(fromBalanceBefore);
            to.setBalance(toBalanceBefore);
            from.setDailyWithdrawn(fromDailyBefore);
            from.setLastWithdrawalDate(fromDateBefore);
            throw e;
        }
    }

    public void changePin(String accountNumber, String oldPin, String newPin) throws InvalidPinException {
        Account account = requireAccount(accountNumber);
        account.changePin(oldPin, newPin);
        recordTransaction(account, Transaction.Type.PIN_CHANGE, 0.0);
    }

    public double applyMonthlySavingsInterest() {
        final double ANNUAL_INTEREST_RATE = 0.04;
        double totalInterest = 0.0;
        for (Account account : accounts.values()) {
            if (account instanceof SavingsAccount && account.getStatus() == Account.Status.ACTIVE
                    && account.getBalance() > 0.0) {
                double interest = Math.round(account.getBalance() * ANNUAL_INTEREST_RATE / 12.0 * 100.0) / 100.0;
                if (interest > 0.0) {
                    account.deposit(interest);
                    recordTransaction(account, Transaction.Type.INTEREST, interest);
                    totalInterest += interest;
                }
            }
        }
        return totalInterest;
    }

    public void blockAccount(String accountNumber) {
        Account account = requireAccount(accountNumber);
        account.setStatus(Account.Status.BLOCKED);
    }

    public void unblockAccount(String accountNumber) {
        Account account = requireAccount(accountNumber);
        account.setStatus(Account.Status.ACTIVE);
        account.resetFailedAttempts();
    }

    public List<Transaction> getMiniStatement(String accountNumber, int count) {
        List<Transaction> result = new ArrayList<>();
        for (int i = transactions.size() - 1; i >= 0 && result.size() < count; i--) {
            Transaction t = transactions.get(i);
            if (t.getAccountNumber().equals(accountNumber)) {
                result.add(t);
            }
        }
        return result;
    }

    public List<Transaction> getStatement(String accountNumber, String type, int count) {
        List<Transaction> result = new ArrayList<>();
        for (int i = transactions.size() - 1; i >= 0 && result.size() < count; i--) {
            Transaction transaction = transactions.get(i);
            if (!transaction.getAccountNumber().equals(accountNumber)) continue;
            if (type == null || type.isBlank() || type.equalsIgnoreCase("ALL")
                    || transaction.getType().name().equalsIgnoreCase(type)
                    || (type.equalsIgnoreCase("TRANSFER")
                        && (transaction.getType() == Transaction.Type.TRANSFER_IN
                            || transaction.getType() == Transaction.Type.TRANSFER_OUT))) {
                result.add(transaction);
            }
        }
        return result;
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    private Account requireAccount(String accountNumber) {
        Account account = findAccount(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }
        return account;
    }

    private void recordTransaction(Account account, Transaction.Type type, double amount) {
        transactions.add(new Transaction(account.getAccountNumber(), type, amount, account.getBalance()));
    }
}
