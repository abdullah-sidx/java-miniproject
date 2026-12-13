package com.bank.atm.model;

import com.bank.atm.exception.AccountLockedException;
import com.bank.atm.exception.DailyLimitExceededException;
import com.bank.atm.exception.InsufficientBalanceException;

public class CurrentAccount extends Account {

    public static final double OVERDRAFT_LIMIT = 10000.0;

    public CurrentAccount(String accountNumber, String holderName, String pin, double openingBalance) {
        super(accountNumber, holderName, pin, openingBalance);
    }

    @Override
    public void withdraw(double amount)
            throws InsufficientBalanceException, DailyLimitExceededException, AccountLockedException {
        prepareWithdrawal(amount);
        if (getBalance() - amount < -OVERDRAFT_LIMIT) {
            double available = Math.max(0.0, getBalance() + OVERDRAFT_LIMIT);
            throw new InsufficientBalanceException("Current account overdraft limit is "
                    + formatMoney(OVERDRAFT_LIMIT) + ". Available: " + formatMoney(available));
        }
        commitWithdrawal(amount);
    }

    @Override
    public String getAccountType() {
        return ACCOUNT_TYPE_CURRENT;
    }
}
