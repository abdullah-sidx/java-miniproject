package com.bank.atm;

import com.bank.atm.service.Bank;
import com.bank.atm.web.WebServer;

public class Main {
    public static void main(String[] args) throws Exception {
        Bank bank = new Bank();
        new WebServer(bank).start(8080);
    }
}
