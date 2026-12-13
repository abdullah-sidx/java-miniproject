package com.bank.atm.ui;

import com.bank.atm.exception.AccountLockedException;
import com.bank.atm.exception.DailyLimitExceededException;
import com.bank.atm.exception.InsufficientBalanceException;
import com.bank.atm.exception.InvalidPinException;
import com.bank.atm.model.Account;
import com.bank.atm.model.Transaction;
import com.bank.atm.service.Bank;

import java.util.List;
import java.util.Scanner;

public class ATM {

    private final Bank bank;
    private final Scanner scanner;

    public ATM(Bank bank) {
        this.bank = bank;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("=== ATM BANKING SIMULATOR ===");
        System.out.println("Demo Accounts: 1001 (PIN: 1234, Savings) | 1002 (PIN: 5678, Current)");
        System.out.println("Demo Admin:    admin / admin123");

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Customer Login");
            System.out.println("2. Admin Login");
            System.out.println("3. Exit");

            int choice = readChoice("Enter choice: ");
            switch (choice) {
                case 1 -> customerLogin();
                case 2 -> adminLogin();
                case 3 -> {
                    System.out.println("Thank you for using ATM Banking Simulator. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
    }

    private void customerLogin() {
        String accountNumber = readLine("Account number: ");
        String pin = readLine("PIN: ");
        try {
            Account account = bank.authenticate(accountNumber, pin);
            System.out.println("Welcome, " + account.getHolderName() + "!");
            customerMenu(account);
        } catch (InvalidPinException | AccountLockedException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private void customerMenu(Account account) {
        while (true) {
            System.out.println("\n--- CUSTOMER MENU (" + account.getAccountNumber() + " - " + account.getAccountType() + ") ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Balance Enquiry");
            System.out.println("5. Change PIN");
            System.out.println("6. Mini-Statement");
            System.out.println("7. Logout");

            int choice = readChoice("Enter choice: ");
            switch (choice) {
                case 1 -> deposit(account);
                case 2 -> withdraw(account);
                case 3 -> transfer(account);
                case 4 -> showBalance(account);
                case 5 -> changePin(account);
                case 6 -> showMiniStatement(account);
                case 7 -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please enter 1 to 7.");
            }
        }
    }

    private void deposit(Account account) {
        try {
            double amount = readAmount("Amount to deposit: ");
            bank.deposit(account.getAccountNumber(), amount);
            System.out.println("Deposited " + Account.formatMoney(amount)
                    + ". New balance: " + Account.formatMoney(account.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("Deposit failed: " + e.getMessage());
        }
    }

    private void withdraw(Account account) {
        try {
            double amount = readAmount("Amount to withdraw: ");
            bank.withdraw(account.getAccountNumber(), amount);
            System.out.println("Withdrawn " + Account.formatMoney(amount)
                    + ". New balance: " + Account.formatMoney(account.getBalance()));
        } catch (InsufficientBalanceException | DailyLimitExceededException
                 | AccountLockedException | IllegalArgumentException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    private void transfer(Account account) {
        try {
            String target = readLine("Destination account number: ");
            double amount = readAmount("Amount to transfer: ");
            bank.transfer(account.getAccountNumber(), target, amount);
            System.out.println("Transferred " + Account.formatMoney(amount) + " to " + target
                    + ". New balance: " + Account.formatMoney(account.getBalance()));
        } catch (InsufficientBalanceException | DailyLimitExceededException
                 | AccountLockedException | IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    private void showBalance(Account account) {
        System.out.println("\n--- BALANCE ENQUIRY ---");
        System.out.println("Account No   : " + account.getAccountNumber());
        System.out.println("Holder Name  : " + account.getHolderName());
        System.out.println("Account Type : " + account.getAccountType());
        System.out.println("Status       : " + account.getStatus());
        System.out.println("Balance      : " + Account.formatMoney(account.getBalance()));
        System.out.println("Daily Left   : " + Account.formatMoney(account.getDailyRemaining()));
    }

    private void changePin(Account account) {
        try {
            String oldPin = readLine("Current PIN: ");
            String newPin = readLine("New 4-digit PIN: ");
            String confirmPin = readLine("Confirm new PIN: ");
            if (!newPin.equals(confirmPin)) {
                System.out.println("PINs do not match.");
                return;
            }
            bank.changePin(account.getAccountNumber(), oldPin, newPin);
            System.out.println("PIN changed successfully.");
        } catch (InvalidPinException e) {
            System.out.println("PIN change failed: " + e.getMessage());
        }
    }

    private void showMiniStatement(Account account) {
        System.out.println("\n--- MINI-STATEMENT (Last 5) ---");
        List<Transaction> list = bank.getMiniStatement(account.getAccountNumber(), 5);
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : list) {
            System.out.println(t);
        }
    }

    private void adminLogin() {
        String username = readLine("Admin username: ");
        String pin = readLine("Admin PIN: ");
        try {
            bank.authenticateAdmin(username, pin);
            System.out.println("Admin login successful.");
            adminMenu();
        } catch (InvalidPinException e) {
            System.out.println("Admin login failed: " + e.getMessage());
        }
    }

    private void adminMenu() {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Create Account");
            System.out.println("2. Block Account");
            System.out.println("3. Unblock Account");
            System.out.println("4. View All Accounts");
            System.out.println("5. View All Transactions");
            System.out.println("6. Back");

            int choice = readChoice("Enter choice: ");
            switch (choice) {
                case 1 -> createAccount();
                case 2 -> blockAccount();
                case 3 -> unblockAccount();
                case 4 -> viewAllAccounts();
                case 5 -> viewAllTransactions();
                case 6 -> {
                    return;
                }
                default -> System.out.println("Invalid choice. Please enter 1 to 6.");
            }
        }
    }

    private void createAccount() {
        try {
            System.out.println("1. Savings (Min balance Rs. 1000)");
            System.out.println("2. Current (Overdraft Rs. 10000)");
            int typeChoice = readChoice("Select account type: ");
            String type;
            if (typeChoice == 1) {
                type = Account.ACCOUNT_TYPE_SAVINGS;
            } else if (typeChoice == 2) {
                type = Account.ACCOUNT_TYPE_CURRENT;
            } else {
                System.out.println("Invalid account type.");
                return;
            }
            String name = readLine("Holder name: ");
            String pin = readLine("4-digit PIN: ");
            double balance = readAmount("Opening balance: ");

            Account created = bank.createAccount(type, name, pin, balance);
            System.out.println("Account created! Account Number: " + created.getAccountNumber());
        } catch (IllegalArgumentException e) {
            System.out.println("Failed to create account: " + e.getMessage());
        }
    }

    private void blockAccount() {
        try {
            String accNo = readLine("Account number to block: ");
            bank.blockAccount(accNo);
            System.out.println("Account " + accNo + " is now BLOCKED.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void unblockAccount() {
        try {
            String accNo = readLine("Account number to unblock: ");
            bank.unblockAccount(accNo);
            System.out.println("Account " + accNo + " is now ACTIVE.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllAccounts() {
        System.out.println("\n--- ALL ACCOUNTS ---");
        for (Account a : bank.getAllAccounts()) {
            System.out.println(a.getAccountNumber() + " | " + a.getHolderName()
                    + " | " + a.getAccountType()
                    + " | " + Account.formatMoney(a.getBalance())
                    + " | " + a.getStatus());
        }
    }

    private void viewAllTransactions() {
        System.out.println("\n--- ALL TRANSACTIONS ---");
        List<Transaction> list = bank.getAllTransactions();
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : list) {
            System.out.println(t);
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private int readChoice(String prompt) {
        String input = readLine(prompt);
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double readAmount(String prompt) {
        String input = readLine(prompt);
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }
}
