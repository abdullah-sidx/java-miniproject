package com.bank.atm;

import com.bank.atm.service.Bank;
import com.bank.atm.ui.ATM;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        ATM atm = new ATM(bank);
        atm.run();
    }
}
