package com.bank.atm.ui;

import com.bank.atm.model.Account;
import com.bank.atm.model.Transaction;
import com.bank.atm.service.Bank;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class ATMGui extends JFrame {

    private final Bank bank;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private JTextField userField;
    private JPasswordField pinField;
    private JLabel customerInfoLabel;
    private Account currentAccount;

    public ATMGui(Bank bank) {
        this.bank = bank;

        setTitle("ATM Banking Simulator");
        setSize(480, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createCustomerPanel(), "CUSTOMER");
        mainPanel.add(createAdminPanel(), "ADMIN");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("ATM Banking Simulator", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        userField = new JTextField();
        pinField = new JPasswordField();

        form.add(new JLabel("Account No / Admin User:"));
        form.add(userField);
        form.add(new JLabel("PIN:"));
        form.add(pinField);

        JButton customerBtn = new JButton("Customer Login");
        JButton adminBtn = new JButton("Admin Login");
        form.add(customerBtn);
        form.add(adminBtn);
        panel.add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel(
                "Demo: 1001/1234 (Savings) | 1002/5678 (Current) | admin/admin123",
                SwingConstants.CENTER);
        panel.add(hint, BorderLayout.SOUTH);

        customerBtn.addActionListener(e -> handleCustomerLogin());
        adminBtn.addActionListener(e -> handleAdminLogin());
        return panel;
    }

    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        customerInfoLabel = new JLabel("", SwingConstants.CENTER);
        customerInfoLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(customerInfoLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(4, 2, 10, 10));
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton transferBtn = new JButton("Transfer");
        JButton balanceBtn = new JButton("Balance Enquiry");
        JButton changePinBtn = new JButton("Change PIN");
        JButton statementBtn = new JButton("Mini-Statement");
        JButton logoutBtn = new JButton("Logout");

        buttons.add(depositBtn);
        buttons.add(withdrawBtn);
        buttons.add(transferBtn);
        buttons.add(balanceBtn);
        buttons.add(changePinBtn);
        buttons.add(statementBtn);
        buttons.add(logoutBtn);
        panel.add(buttons, BorderLayout.CENTER);

        depositBtn.addActionListener(e -> handleDeposit());
        withdrawBtn.addActionListener(e -> handleWithdraw());
        transferBtn.addActionListener(e -> handleTransfer());
        balanceBtn.addActionListener(e -> handleBalanceEnquiry());
        changePinBtn.addActionListener(e -> handleChangePin());
        statementBtn.addActionListener(e -> handleMiniStatement());
        logoutBtn.addActionListener(e -> logout());

        return panel;
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        panel.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 10, 10));
        JButton createBtn = new JButton("Create Account");
        JButton blockBtn = new JButton("Block Account");
        JButton unblockBtn = new JButton("Unblock Account");
        JButton accountsBtn = new JButton("View All Accounts");
        JButton txnsBtn = new JButton("View All Transactions");
        JButton logoutBtn = new JButton("Logout");

        buttons.add(createBtn);
        buttons.add(blockBtn);
        buttons.add(unblockBtn);
        buttons.add(accountsBtn);
        buttons.add(txnsBtn);
        buttons.add(logoutBtn);
        panel.add(buttons, BorderLayout.CENTER);

        createBtn.addActionListener(e -> handleCreateAccount());
        blockBtn.addActionListener(e -> handleBlockAccount(true));
        unblockBtn.addActionListener(e -> handleBlockAccount(false));
        accountsBtn.addActionListener(e -> handleViewAllAccounts());
        txnsBtn.addActionListener(e -> handleViewAllTransactions());
        logoutBtn.addActionListener(e -> logout());

        return panel;
    }

    private void handleCustomerLogin() {
        String accNo = userField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        try {
            currentAccount = bank.authenticate(accNo, pin);
            updateCustomerLabel();
            clearLoginFields();
            cardLayout.show(mainPanel, "CUSTOMER");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAdminLogin() {
        String user = userField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        try {
            bank.authenticateAdmin(user, pin);
            clearLoginFields();
            cardLayout.show(mainPanel, "ADMIN");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDeposit() {
        try {
            Double amount = askAmount("Enter amount to deposit:");
            if (amount == null) return;
            bank.deposit(currentAccount.getAccountNumber(), amount);
            updateCustomerLabel();
            showInfo("Deposit", "Deposited " + Account.formatMoney(amount));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleWithdraw() {
        try {
            Double amount = askAmount("Enter amount to withdraw:");
            if (amount == null) return;
            bank.withdraw(currentAccount.getAccountNumber(), amount);
            updateCustomerLabel();
            showInfo("Withdraw", "Withdrawn " + Account.formatMoney(amount));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleTransfer() {
        try {
            String target = JOptionPane.showInputDialog(this, "Destination account number:");
            if (target == null) return;
            Double amount = askAmount("Amount to transfer:");
            if (amount == null) return;
            bank.transfer(currentAccount.getAccountNumber(), target.trim(), amount);
            updateCustomerLabel();
            showInfo("Transfer", "Transferred " + Account.formatMoney(amount) + " to " + target.trim());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleBalanceEnquiry() {
        String details = "Account No: " + currentAccount.getAccountNumber()
                + "\nHolder: " + currentAccount.getHolderName()
                + "\nType: " + currentAccount.getAccountType()
                + "\nStatus: " + currentAccount.getStatus()
                + "\nBalance: " + Account.formatMoney(currentAccount.getBalance())
                + "\nDaily Left: " + Account.formatMoney(currentAccount.getDailyRemaining());
        showInfo("Balance Enquiry", details);
    }

    private void handleChangePin() {
        try {
            String oldPin = JOptionPane.showInputDialog(this, "Current PIN:");
            if (oldPin == null) return;
            String newPin = JOptionPane.showInputDialog(this, "New 4-digit PIN:");
            if (newPin == null) return;
            String confirmPin = JOptionPane.showInputDialog(this, "Confirm new PIN:");
            if (confirmPin == null) return;
            if (!newPin.equals(confirmPin)) {
                showError("New PINs do not match.");
                return;
            }
            bank.changePin(currentAccount.getAccountNumber(), oldPin.trim(), newPin.trim());
            showInfo("Change PIN", "PIN changed successfully.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleMiniStatement() {
        List<Transaction> list = bank.getMiniStatement(currentAccount.getAccountNumber(), 5);
        if (list.isEmpty()) {
            showInfo("Mini-Statement", "No transactions yet.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Transaction t : list) {
            sb.append(t).append("\n");
        }
        showTextDialog("Mini-Statement (Last 5)", sb.toString());
    }

    private void handleCreateAccount() {
        try {
            String[] types = { Account.ACCOUNT_TYPE_SAVINGS, Account.ACCOUNT_TYPE_CURRENT };
            String type = (String) JOptionPane.showInputDialog(
                    this, "Select account type:", "Create Account",
                    JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
            if (type == null) return;

            String name = JOptionPane.showInputDialog(this, "Holder name:");
            if (name == null) return;
            String pin = JOptionPane.showInputDialog(this, "4-digit PIN:");
            if (pin == null) return;
            Double balance = askAmount("Opening balance:");
            if (balance == null) return;

            Account created = bank.createAccount(type, name, pin.trim(), balance);
            showInfo("Account Created", "Account Number: " + created.getAccountNumber());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleBlockAccount(boolean block) {
        try {
            String action = block ? "block" : "unblock";
            String accNo = JOptionPane.showInputDialog(this, "Account number to " + action + ":");
            if (accNo == null) return;
            if (block) {
                bank.blockAccount(accNo.trim());
                showInfo("Block Account", "Account " + accNo.trim() + " is now BLOCKED.");
            } else {
                bank.unblockAccount(accNo.trim());
                showInfo("Unblock Account", "Account " + accNo.trim() + " is now ACTIVE.");
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleViewAllAccounts() {
        StringBuilder sb = new StringBuilder();
        for (Account a : bank.getAllAccounts()) {
            sb.append(a.getAccountNumber()).append(" | ")
              .append(a.getHolderName()).append(" | ")
              .append(a.getAccountType()).append(" | ")
              .append(Account.formatMoney(a.getBalance())).append(" | ")
              .append(a.getStatus()).append("\n");
        }
        showTextDialog("All Accounts", sb.toString());
    }

    private void handleViewAllTransactions() {
        List<Transaction> list = bank.getAllTransactions();
        if (list.isEmpty()) {
            showInfo("All Transactions", "No transactions yet.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Transaction t : list) {
            sb.append(t).append("\n");
        }
        showTextDialog("All Transactions", sb.toString());
    }

    private void logout() {
        currentAccount = null;
        clearLoginFields();
        cardLayout.show(mainPanel, "LOGIN");
    }

    private void updateCustomerLabel() {
        customerInfoLabel.setText(currentAccount.getHolderName()
                + " (" + currentAccount.getAccountNumber() + " - " + currentAccount.getAccountType()
                + ") | Balance: " + Account.formatMoney(currentAccount.getBalance()));
    }

    private void clearLoginFields() {
        userField.setText("");
        pinField.setText("");
    }

    private Double askAmount(String prompt) {
        String input = JOptionPane.showInputDialog(this, prompt);
        if (input == null) return null;
        try {
            return Double.parseDouble(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private void showTextDialog(String title, String text) {
        JTextArea area = new JTextArea(text, 10, 45);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.PLAIN_MESSAGE);
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
