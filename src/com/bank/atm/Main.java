package com.bank.atm;

import com.bank.atm.service.Bank;
import com.bank.atm.ui.ATMGui;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        SwingUtilities.invokeLater(() -> new ATMGui(bank).setVisible(true));
    }
}
