package com.bank.atm.model;

import com.bank.atm.exception.AccountLockedException;
import com.bank.atm.exception.DailyLimitExceededException;
import com.bank.atm.exception.InsufficientBalanceException;

public class SavingsAccount extends Account {

    public static final double MINIMUM_BALANCE = 1000.0;

    public SavingsAccount(String accountNumber, String holderName, String pin, double openingBalance) {
        super(accountNumber, holderName, pin, openingBalance);
    }

    @Override
    public void withdraw(double amount)
            throws InsufficientBalanceException, DailyLimitExceededException, AccountLockedException {
        prepareWithdrawal(amount);
        if (getBalance() - amount < MINIMUM_BALANCE) {
            double available = Math.max(0.0, getBalance() - MINIMUM_BALANCE);
            throw new InsufficientBalanceException("Savings account must keep a minimum balance of "
                    + formatMoney(MINIMUM_BALANCE) + ". Available: " + formatMoney(available));
        }
        commitWithdrawal(amount);
    }

    @Override
    public String getAccountType() {
        return ACCOUNT_TYPE_SAVINGS;
    }
}
