# ATM Banking Simulator

A simple menu-driven ATM Banking Simulator in **Core Java** for a college mini project.

## Features

- **Customer Login**: Account number + 4-digit PIN (locks after 3 wrong attempts)
- **Deposit & Withdraw**:
  - `SavingsAccount`: minimum balance of Rs. 1,000.00
  - `CurrentAccount`: overdraft limit up to Rs. 10,000.00
  - Daily withdrawal limit of Rs. 25,000.00
- **Transfer**: Transfers money between two accounts with rollback on failure
- **Change PIN** & **Mini-Statement** (last 5 transactions)
- **Admin Menu**: Create account, block/unblock account, view all accounts and transactions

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
└── ui/
    ├── ATM.java
    └── ATMGui.java
```

## How to Run

On Windows:
```bat
run.cmd
```

Or manually:
```bat
javac -d out -sourcepath src src\com\bank\atm\Main.java
java -cp out com.bank.atm.Main
```

## Demo Credentials

- **Customer 1 (Savings)**: Account `1001`, PIN `1234`
- **Customer 2 (Current)**: Account `1002`, PIN `5678`
- **Admin**: Username `admin`, PIN `admin123`
