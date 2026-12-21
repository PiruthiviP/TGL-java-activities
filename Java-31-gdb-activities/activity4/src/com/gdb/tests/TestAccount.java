package com.gdb.tests;

import com.gdb.domain.Account;

public class TestAccount {
    public static void main(String[] args) {
        System.out.println("=== Activity 4: Enhanced Account Test Suite ===");

        // NOTE: If you completed Activity 3 successfully, paste your working Account.java code into com.gdb.domain.

        // TODO: Step 1 - Test Underage Customer Rejection (age < 18 throws IllegalArgumentException)
        try {
            Account underageAccount = new Account("ACC1001", "John Doe", 16, 5000.0, "SAVINGS", "ACTIVE", "1234");
            System.out.println("Test 1 (Underage Customer Rejection): [FAIL]");
        } catch (IllegalArgumentException e) {
            System.out.println("Test 1 (Underage Customer Rejection): [PASS]");
        }

        // TODO: Step 2 - Test Wrong PIN Rejection on Withdrawal (Verify returns false and balance unchanged)
        Account acc = new Account("ACC1002", "Jane Doe", 25, 5000.0, "SAVINGS", "ACTIVE", "1234");

        if (!acc.withdraw(1000.0, "9999") && acc.getBalance() == 5000.0) {
            System.out.println("Test 2 (Wrong PIN Rejection): [PASS]");
        } else {
            System.out.println("Test 2 (Wrong PIN Rejection): [FAIL]");
        }

        // TODO: Step 3 - Test Correct PIN Withdrawal (Verify returns true and balance decreases)
        if (acc.withdraw(1000.0, "1234") && acc.getBalance() == 4000.0) {
            System.out.println("Test 3 (Correct PIN Withdrawal): [PASS]");
        } else {
            System.out.println("Test 3 (Correct PIN Withdrawal): [FAIL]");
        }

        // TODO: Step 4 - Test PIN Change Functionality (Change PIN, verify old PIN fails, new PIN succeeds)
        boolean changed = acc.changePin("1234", "5678");
        boolean oldPin = acc.withdraw(1000.0, "1234");
        boolean newPin = acc.withdraw(1000.0, "5678");

        if (changed && !oldPin && newPin && acc.getBalance() == 3000.0) {
            System.out.println("Test 4 (PIN Change & Old PIN Invalidation): [PASS]");
        } else {
            System.out.println("Test 4 (PIN Change & Old PIN Invalidation): [FAIL]");
        }

        // TODO: Step 5 - Test Suspended Account Block (Suspend account, verify withdrawal blocked)
        acc.suspend();

        if (!acc.withdraw(1000.0, "5678") && acc.getBalance() == 3000.0) {
            System.out.println("Test 5 (Suspended Account Block): [PASS]");
        } else {
            System.out.println("Test 5 (Suspended Account Block): [FAIL]");
        }

        // TODO: Step 6 - Test Reactivation & Success (Activate account, verify withdrawal succeeds)
        acc.activate();

        if (acc.withdraw(1000.0, "5678") && acc.getBalance() == 2000.0) {
            System.out.println("Test 6 (Reactivation & Success): [PASS]");
        } else {
            System.out.println("Test 6 (Reactivation & Success): [FAIL]");
        }

        System.out.println("=== Complete Activity 4 test suite and verify output ===");
    }
}