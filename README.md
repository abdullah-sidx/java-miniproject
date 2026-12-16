# ATM Banking Simulator

A simple ATM Banking Simulator with a **Core Java** backend and an **HTML/CSS** frontend for a college mini project.

## Features

- **Customer Login**: Account number + 4-digit PIN (locks after 3 wrong attempts)
- **Deposit & Withdraw**:
  - `SavingsAccount`: minimum balance of Rs. 1,000.00
  - `CurrentAccount`: overdraft limit up to Rs. 10,000.00
  - Daily withdrawal limit of Rs. 25,000.00
- **Transfer**: Transfers money between two accounts with rollback on failure
- **Change PIN** & **Mini-Statement** (last 5 transactions)
- **Admin Menu**: Create account, block/unblock account, view all accounts and transactions
- **Modern Dashboard UI**: Responsive customer and administrator dashboards with dark mode
- **Quick Banking Actions**: Quick amount presets, daily-withdrawal progress, and recent activity
- **Admin Insights**: Live account totals, active/blocked counts, and bank-wide balances
- **Table Search**: Filter admin accounts and transactions instantly
- **Statement Filters**: View deposits, withdrawals or transfers separately
- **CSV Statement Export**: Download a complete account statement
- **Savings Interest**: Admins can apply 4% annual interest monthly

## OOP Concepts Used

- **Abstraction**: `Account` is an abstract class with `abstract void withdraw(double amount)`.
- **Inheritance**: `SavingsAccount` and `CurrentAccount` extend `Account`.
- **Polymorphism**: `Bank.withdraw()` and `Bank.transfer()` call `account.withdraw(amount)`.
- **Encapsulation**: Private fields with getters and setters.
- **Exception Handling**: 4 custom checked exceptions (`InvalidPinException`, `AccountLockedException`, `InsufficientBalanceException`, `DailyLimitExceededException`).

## Project Structure

```
src/com/bank/atm/
├── Main.java
├── exception/
│   ├── AccountLockedException.java
│   ├── DailyLimitExceededException.java
│   ├── InsufficientBalanceException.java
│   └── InvalidPinException.java
├── model/
│   ├── Account.java
│   ├── CurrentAccount.java
│   ├── SavingsAccount.java
│   └── Transaction.java
├── service/
│   └── Bank.java
└── web/
    └── WebServer.java
```

Frontend (`web/`):
```
web/
├── index.html
└── style.css
```

## How to Run

On Windows:
```bat
run.cmd
```
Then open `http://localhost:8080` in your browser.

Or manually:
```bat
javac -d out -sourcepath src src\com\bank\atm\Main.java
java -cp out com.bank.atm.Main
```

## Demo Credentials

- **Customer 1 (Savings)**: Account `1001`, PIN `1234`
- **Customer 2 (Current)**: Account `1002`, PIN `5678`
- **Admin**: Username `admin`, PIN `admin123`
