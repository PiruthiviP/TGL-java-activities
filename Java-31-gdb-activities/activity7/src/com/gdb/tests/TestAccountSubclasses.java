package com.gdb.tests;

import com.gdb.domain.*;

public class TestAccountSubclasses {
    public static void main(String[] args) {
        System.out.println("=== Activity 7: Account Subclasses Test ===");
        SavingsAccount savings = new SavingsAccount("A1", "Rajesh", 28, 10000.0, "ACTIVE", "1234");
        CurrentAccount current = new CurrentAccount("A2", "Rajesh", 28, 10000.0, "ACTIVE", "1234");
        FixedDepositAccount fd = new FixedDepositAccount("A3", "Rajesh", 28, 10000.0, "ACTIVE", "1234");
        SalaryAccount salary = new SalaryAccount("A4", "Rajesh", 28, 10000.0, "ACTIVE", "1234", "Infosys");

        System.out.println("Savings Account Created: Balance Rs " + savings.getBalance() + " | Min Balance: Rs " + savings.getMinBalance());
        System.out.println("Current Account Created: Overdraft Limit Rs " + current.getOverdraftLimit());
        System.out.println("Fixed Deposit Created: Tenure " + fd.getTenureMonths() + " months | Interest: " + fd.getInterestRate() + "%");
        System.out.println("Salary Account Created: Employer " + salary.getEmployerName());

        savings.applyInterest();
        if (savings.getBalance() != 10400.0) throw new AssertionError("Savings interest");
        if (Math.abs(fd.calculateMaturityAmount() - 10669.72) > 0.01) throw new AssertionError("FD maturity");
        current.setOverdraftLimit(30000.0);
        if (current.getOverdraftLimit() != 30000.0) throw new AssertionError("Overdraft limit");
        salary.incrementInactiveMonths();
        if (salary.getInactiveMonths() != 1) throw new AssertionError("Inactive months");
        System.out.println("All subclasses instantiated successfully!");
    }
}
