package com.gdb.tests;

import com.gdb.domain.*;
import com.gdb.exceptions.*;

public class TestAccountSubclasses {
    public static void main(String[] args) {
        System.out.println("=== Activity 8: Polymorphism Test ===");

        // NOTE: The domain classes in src/com/gdb/domain are provided complete (the Activity 7 subclasses plus
        // their overridden withdraw() methods). Declare each account with the parent type Account so that the
        // overridden withdraw() is chosen at runtime (dynamic method dispatch).

        // TODO: Step 1 - Test SavingsAccount minimum balance breach
        //   Create a SavingsAccount (balance 10000.0, minBalance 1000.0), withdraw 9500.0 with the correct PIN,
        //   catch MinimumBalanceViolationException and print [PASS]; print [FAIL] for any other outcome.
        Account savings=new SavingsAccount("ACC1001","Rajesh",28,10000.0,"ACTIVE","1234");

        try{
            savings.withdraw(9500.0,"1234");
            System.out.println("[Savings] [FAIL]");
        }catch(MinimumBalanceViolationException e){
            System.out.println("[Savings] Withdraw 9500 (breaches min balance 1000): Caught MinimumBalanceViolationException [PASS]");
        }catch(AccountException e){
            System.out.println("[Savings] [FAIL]");
        }

        // TODO: Step 2 - Test CurrentAccount valid withdrawal utilizing overdraft facility
        //   Create a CurrentAccount (balance 5000.0, overdraftLimit 25000.0), withdraw 10000.0 with the correct PIN,
        //   verify it succeeds (balance goes to -5000.0) and print [PASS].
        Account current=new CurrentAccount("ACC1002","Rajesh",28,5000.0,"ACTIVE","1234",25000.0);

        try{
            current.withdraw(10000.0,"1234");

            if(current.getBalance()==-5000.0){
                System.out.println("[Current] Withdraw with Overdraft (Balance goes to -5000): SUCCESS [PASS]");
            }else{
                System.out.println("[Current] [FAIL]");
            }
        }catch(AccountException e){
            System.out.println("[Current] [FAIL]");
        }

        // TODO: Step 3 - Test CurrentAccount exceeding overdraft limit
        //   On the same account, withdraw 30000.0, catch InsufficientBalanceException and print [PASS].
        try{
            current.withdraw(30000.0,"1234");
            System.out.println("[Current] [FAIL]");
        }catch(InsufficientBalanceException e){
            System.out.println("[Current] Withdraw exceeding Overdraft (exceeds -25000): Caught InsufficientBalanceException [PASS]");
        }catch(AccountException e){
            System.out.println("[Current] [FAIL]");
        }

        // TODO: Step 4 - Test FixedDepositAccount premature withdrawal block
        //   Create a FixedDepositAccount, attempt any withdrawal, catch AccountException and print [PASS].
        Account fixed=new FixedDepositAccount("ACC1003","Rajesh",28,10000.0,"ACTIVE","1234",12,6.5);

        try{
            fixed.withdraw(1000.0,"1234");
            System.out.println("[FixedDeposit] [FAIL]");
        }catch(AccountException e){
            System.out.println("[FixedDeposit] Withdraw attempt: Caught AccountException [PASS]");
        }

        System.out.println("=== Complete Activity 8 polymorphism tests and verify output ===");
    }
}