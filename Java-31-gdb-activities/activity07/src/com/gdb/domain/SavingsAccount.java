package com.gdb.domain;

import com.gdb.exceptions.*;

// TODO: Step 1.1 - Make SavingsAccount extend Account.
public class SavingsAccount extends Account {
    // TODO: Step 1.2 - Declare private double fields minBalance (default 1000.0) and interestRate (default 4.0).
    private double minBalance = 1000.0;
    private double interestRate = 4.0;

    public SavingsAccount(String accountNumber, String name, int age, double balance, String status, String pin) {
        // TODO: Step 1.3 - Call super(...) as the FIRST statement, passing "SAVINGS" as the account type
        //   (check Account's constructor for the parameter order).
        super(accountNumber, name, age, balance, "SAVINGS", status, pin);
    }

    public SavingsAccount(String accountNumber, String name, int age, double balance, String status, String pin, double minBalance, double interestRate) {
        // TODO: Step 1.3 - Call super(...) with "SAVINGS", then store minBalance and interestRate in the fields.
        super(accountNumber, name, age, balance, "SAVINGS", status, pin);
        this.minBalance = minBalance;
        this.interestRate = interestRate;
    }

    public void applyInterest() {
        // TODO: Step 1.4 - Calculate interest = balance * (interestRate / 100.0) and add it to the balance.
        //   Tip: Account's fields are protected, so subclasses can use this.balance directly.
        double interest = this.balance * (interestRate / 100.0);
        this.balance += interest;
    }

    // TODO: Return the fields (the test program prints them).
    public double getMinBalance() {
        return minBalance;
    }

    public double getInterestRate() {
        return interestRate;
    }
}
