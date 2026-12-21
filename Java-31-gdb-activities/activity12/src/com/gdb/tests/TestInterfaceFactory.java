package com.gdb.tests;

import com.gdb.domain.*;
import com.gdb.exceptions.*;

public class TestInterfaceFactory {
    public static void main(String[] args) {
        System.out.println("=== Activity 12: Factory-Driven System Suite ===");

        // NOTE: If you completed Activity 11 successfully, paste your working IAccount.java and AccountFactory.java into src/com/gdb/domain (replacing the provided versions).

        // TODO: Step 1 - Instantiate Savings, Current, and FixedDeposit accounts exclusively through AccountFactory.createAccount()
        IAccount savingsAccount=AccountFactory.createAccount("SAVINGS","ACC1001","Rajesh",28,10000.0,"ACTIVE","1234");
        IAccount currentAccount=AccountFactory.createAccount("CURRENT","ACC1002","Arun",30,5000.0,"ACTIVE","1234");
        IAccount fixedDepositAccount=AccountFactory.createAccount("FD","ACC1003","Kumar",25,20000.0,"ACTIVE","1234");
        // TODO: Step 2 - Perform deposits and withdrawals through the IAccount interface references
        double initialBalance=savingsAccount.getBalance();
        boolean transactionSuccess=false;

        try{
            savingsAccount.deposit(2000.0);
            savingsAccount.withdraw(1000.0,"1234");

            if(savingsAccount.getBalance()==initialBalance+1000.0){
                transactionSuccess=true;
            }
        }catch(AccountException e){
            System.out.println("Error occurred: "+e.getMessage());
        }

        // TODO: Step 3 - Verify Savings minimum balance rule enforcement through the interface
        try{
            savingsAccount.withdraw(savingsAccount.getBalance(),"1234");
            System.out.println("[Test 1] Savings Account Creation & Deposit: [FAIL]");
        }catch(MinimumBalanceViolationException e){
            if(transactionSuccess && savingsAccount.getBalance()==initialBalance+1000.0){
                System.out.println("[Test 1] Savings Account Creation & Deposit: [PASS]");
            }else{
                System.out.println("[Test 1] Savings Account Creation & Deposit: [FAIL]");
            }
        }catch(AccountException e){
            System.out.println("[Test 1] Savings Account Creation & Deposit: [FAIL]");
        }

        // TODO: Step 4 - Verify Current overdraft limit enforcement through the interface
        boolean overdraftSuccess=false;

        try{
            currentAccount.withdraw(currentAccount.getBalance()+25000.0,"1234");

            if(currentAccount.getBalance()==-25000.0){
                overdraftSuccess=true;
            }

            currentAccount.withdraw(1000.0,"1234");
            System.out.println("[Test 2] Current Account Overdraft Withdrawal: [FAIL]");
        }catch(InsufficientBalanceException e){
            if(overdraftSuccess && currentAccount.getBalance()==-25000.0){
                System.out.println("[Test 2] Current Account Overdraft Withdrawal: [PASS]");
            }else{
                System.out.println("[Test 2] Current Account Overdraft Withdrawal: [FAIL]");
            }
        }catch(AccountException e){
            System.out.println("[Test 2] Current Account Overdraft Withdrawal: [FAIL]");
        }

        // TODO: Step 5 - Verify FixedDeposit premature withdrawal rejection through the interface
        double fixedBalance=fixedDepositAccount.getBalance();

        try{
            fixedDepositAccount.withdraw(1000.0,"1234");
            System.out.println("[Test 3] Fixed Deposit Premature Withdrawal Block: [FAIL]");
        }catch(AccountException e){
            if(e.getClass()==AccountException.class && fixedDepositAccount.getBalance()==fixedBalance){
                System.out.println("[Test 3] Fixed Deposit Premature Withdrawal Block: [PASS]");
            }else{
                System.out.println("[Test 3] Fixed Deposit Premature Withdrawal Block: [FAIL]");
            }
        }

                // TODO: Step 6 - Verify requesting an invalid account type from AccountFactory throws IllegalArgumentException
        try{
            IAccount invalidAccount=AccountFactory.createAccount("INVALID","ACC1004","John",25,5000.0,"ACTIVE","1234");
            System.out.println("[Test 4] Invalid Type Rejection: [FAIL]");
        }catch(IllegalArgumentException e){
            System.out.println("[Test 4] Invalid Type Rejection: [PASS]");
        }

        System.out.println("=== Complete Activity 12 test suite and run ===");
    }
}
