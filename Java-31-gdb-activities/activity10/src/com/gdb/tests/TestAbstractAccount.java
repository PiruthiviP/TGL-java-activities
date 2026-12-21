package com.gdb.tests;

import com.gdb.domain.*;
import com.gdb.exceptions.*;

public class TestAbstractAccount {

    public static void transfer(AbstractAccount source,AbstractAccount destination,double amount,String pin) throws AccountException{
        source.withdraw(amount,pin);
        destination.deposit(amount);
    }

    public static void main(String[] args) {
        System.out.println("=== Activity 10: Banking Operations Suite ===");

        // NOTE: If you completed Activity 9 successfully, paste your working domain classes into src/com/gdb/domain (replacing the provided versions).

        // TODO: Step 1 - Create an array/portfolio of AbstractAccount objects (SavingsAccount, CurrentAccount, SalaryAccount)
        AbstractAccount[] accounts=new AbstractAccount[3];

        accounts[0]=new SavingsAccount("ACC1001","Rajesh",28,10000.0,"ACTIVE","1234");
        accounts[1]=new CurrentAccount("ACC1002","Arun",30,5000.0,"ACTIVE","5678",25000.0);
        accounts[2]=new SalaryAccount("ACC1003","Kumar",25,15000.0,"ACTIVE","9876","Infosys");

        // TODO: Step 2 - Implement and test secure fund transfer from Savings to Current account with PIN authentication
        try{
            transfer(accounts[0],accounts[1],3000.0,"1234");

            if(accounts[0].getBalance()==7000.0 && accounts[1].getBalance()==8000.0){
                System.out.println("Transfer Rs 3000 from Savings to Current: SUCCESS");
                System.out.println("Savings Balance: Rs "+accounts[0].getBalance()+" | Current Balance: Rs "+accounts[1].getBalance());
            }else{
                System.out.println("Transfer [FAIL]");
            }
        }catch(AccountException e){
            System.out.println("Transfer Failed: "+e.getMessage());
        }

        // TODO: Step 3 - Test failed transfer with wrong PIN and verify no balance was credited/debited
        double savingsBalance=accounts[0].getBalance();
        double currentBalance=accounts[1].getBalance();

        try{
            transfer(accounts[0],accounts[1],1000.0,"9999");
            System.out.println("Failed Transfer (Wrong PIN): [FAIL]");
        }catch(InvalidPinException e){
            if(accounts[0].getBalance()==savingsBalance && accounts[1].getBalance()==currentBalance){
                System.out.println("Failed Transfer (Wrong PIN): Exception caught, no balance changed [PASS]");
            }else{
                System.out.println("Failed Transfer (Wrong PIN): [FAIL]");
            }
        }catch(AccountException e){
            System.out.println("Unexpected Exception: "+e.getMessage()+" [FAIL]");
        }

        // TODO: Step 4 - Process monthly cycle applying interest to every SavingsAccount and checking each SalaryAccount's inactive months
        for(AbstractAccount acc:accounts){
            if(acc instanceof SavingsAccount){
                SavingsAccount savings=(SavingsAccount)acc;
                savings.applyInterest();
            }else if(acc instanceof SalaryAccount){
                SalaryAccount salary=(SalaryAccount)acc;
                int inactiveMonths=salary.getInactiveMonths();

                if(inactiveMonths>0){
                    System.out.println("Salary Account inactive for "+inactiveMonths+" months");
                }
            }
        }

        System.out.println("Monthly Interest Cycle processed for all qualifying accounts.");

        System.out.println("=== Complete the test suite and verify all banking operations ===");
    }
}