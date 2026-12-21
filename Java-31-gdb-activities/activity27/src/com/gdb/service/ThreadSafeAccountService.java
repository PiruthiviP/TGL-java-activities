package com.gdb.service;

import com.gdb.domain.Account;
import com.gdb.domain.IAccount;
import com.gdb.domain.Transaction;
import com.gdb.domain.TransactionType;
import com.gdb.exceptions.AccountException;
import com.gdb.exceptions.InvalidAmountException;
import com.gdb.exceptions.InvalidPinException;
import com.gdb.repository.AccountRepository;
import com.gdb.repository.TransactionRepository;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Thread-safe banking service using intrinsic synchronization to guarantee mutual exclusion
 * and prevent race conditions / lost updates across concurrent threads.
 */
public class ThreadSafeAccountService {

    private final AccountRepository accountRepo;
    private final TransactionRepository transactionRepo;

    public ThreadSafeAccountService(AccountRepository accountRepo, TransactionRepository transactionRepo) {
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
    }

    // ============================================================
    // 📝 STEP 3: Implement synchronized deposit(...)
    //
    // INSTRUCTIONS:
    //   1. Mark method with 'synchronized' keyword.
    //   2. Validate amount > 0 (throw InvalidAmountException if <= 0).
    //   3. Retrieve account by accountNumber from accountRepo.
    //   4. Execute account.deposit(amount) and update account in repository.
    //   5. Save transaction record to transactionRepo.
    // ============================================================
    public synchronized void deposit(int accountNumber, double amount) throws Exception {
        // TODO: Step 3 - Thread-safe deposit implementation
        if(amount<=0){
            throw new InvalidAmountException("Deposit amount must be greater than zero");
        }
        IAccount acc=accountRepo.findById(accountNumber);
        if(acc==null){
            throw new AccountException("Account not found: "+accountNumber);
        }
        acc.deposit(amount);
        accountRepo.update(acc);
        if(transactionRepo!=null){
            Transaction txn=new Transaction(
                    "TXN-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(),
                    LocalDateTime.now(),
                    accountNumber,
                    TransactionType.DEPOSIT,
                    amount,
                    acc.getBalance(),
                    "SUCCESS",
                    "ThreadSafe Deposit",
                    0,
                    0
            );
            transactionRepo.save(txn);
        }
    }

    // ============================================================
    // 📝 STEP 4: Implement synchronized withdraw(...)
    //
    // INSTRUCTIONS:
    //   1. Mark method with 'synchronized' keyword.
    //   2. Validate amount > 0.
    //   3. Retrieve account and execute account.withdraw(amount, pin).
    //   4. Update account in repository and save transaction record.
    // ============================================================
    public synchronized void withdraw(int accountNumber, double amount, int pin) throws Exception {
        // TODO: Step 4 - Thread-safe withdraw implementation
        if(amount<=0){
            throw new InvalidAmountException("Withdrawal amount must be greater than zero");
        }
        IAccount acc=accountRepo.findById(accountNumber);
        if(acc==null){
            throw new AccountException("Account not found: "+accountNumber);
        }
        acc.withdraw(amount,pin);
        accountRepo.update(acc);
        if(transactionRepo!=null){
            Transaction txn=new Transaction(
                    "TXN-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(),
                    LocalDateTime.now(),
                    accountNumber,
                    TransactionType.WITHDRAW,
                    amount,
                    acc.getBalance(),
                    "SUCCESS",
                    "ThreadSafe Withdrawal",
                    0,
                    0
            );
            transactionRepo.save(txn);
        }
    }

    // ============================================================
    // 📝 STEP 5: Implement synchronized transfer(...)
    //
    // INSTRUCTIONS:
    //   1. Mark method with 'synchronized' keyword.
    //   2. Perform atomic transfer between fromAcc and toAcc.
    //   3. Record transfer audit transactions.
    // ============================================================
    public synchronized void transfer(int fromAcc, int toAcc, double amount, int pin) throws Exception {
        // TODO: Step 5 - Thread-safe transfer implementation
        if(amount<=0){
            throw new InvalidAmountException("Transfer amount must be greater than zero");
        }
        if(fromAcc==toAcc){
            throw new AccountException("Cannot transfer to the same account");
        }
        IAccount senderAcc=accountRepo.findById(fromAcc);
        IAccount receiverAcc=accountRepo.findById(toAcc);
        if(senderAcc==null||receiverAcc==null){
            throw new AccountException("One or both accounts do not exist");
        }
        senderAcc.withdraw(amount,pin);
        receiverAcc.deposit(amount);
        accountRepo.update(senderAcc);
        accountRepo.update(receiverAcc);
        if(transactionRepo!=null){
            Transaction txn=new Transaction(
                    "TXN-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(),
                    LocalDateTime.now(),
                    fromAcc,
                    TransactionType.TRANSFER,
                    amount,
                    senderAcc.getBalance(),
                    "SUCCESS",
                    "Transfer to "+toAcc,
                    fromAcc,
                    toAcc
            );
            transactionRepo.save(txn);
        }
    }

    // ============================================================
    // 📝 STEP 6: Implement synchronized getBalance(...) and getAccount(...)
    // ============================================================
    public synchronized double getBalance(int accountNumber, int pin) throws Exception {
        // TODO: Step 6 - Thread-safe balance query
        IAccount acc=accountRepo.findById(accountNumber);
        if(acc==null){
            throw new AccountException("Account not found: "+accountNumber);
        }
        if(acc.hasPin()&&!acc.verifyPin(pin)){
            throw new InvalidPinException("Invalid PIN for account "+accountNumber);
        }
        return acc.getBalance();
    }

    public synchronized IAccount getAccount(int accountNumber) {
        // TODO: Step 6 - Thread-safe account query
        return accountRepo.findById(accountNumber);
    }

    public synchronized void saveAccount(IAccount account) {
        accountRepo.save(account);
    }
}
