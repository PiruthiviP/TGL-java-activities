package com.gdb.repository;

import com.gdb.domain.Transaction;
import java.util.*;

/**
 * In-memory implementation of TransactionRepository backed by a List.
 */
public class InMemoryTransactionRepository implements TransactionRepository {

    // ============================================================
    // 📝 STEP 9: Declare Fields
    //
    // INSTRUCTIONS:
    //   Declare a private final List<Transaction> transactions = new ArrayList<>()
    // ============================================================
    // TODO: Step 9 - declare transactions list
    private final List<Transaction> transactions = new ArrayList<>();

    // ============================================================
    // 📝 STEP 10: Implement save(Transaction transaction)
    //
    // INSTRUCTIONS:
    //   Append the transaction to the list if not null.
    // ============================================================
    @Override
    public synchronized void save(Transaction transaction) {
        // TODO: Step 10 - append transaction
        if(transaction!=null){
            transactions.add(transaction);
        }
    }

    // ============================================================
    // 📝 STEP 11: Implement findByAccount(int accountNumber)
    //
    // INSTRUCTIONS:
    //   Filter and return transactions matching accountNumber (or from/to account).
    // ============================================================
    @Override
    public synchronized List<Transaction> findByAccount(int accountNumber) {
        // TODO: Step 11 - filter transactions by account number
        List<Transaction> result=new ArrayList<>();
        for(Transaction t:transactions){
            if(t.getAccountNumber()==accountNumber||t.getFromAccount()==accountNumber||t.getToAccount()==accountNumber){
                result.add(t);
            }
        }
        return result;
    }

    // ============================================================
    // 📝 STEP 12: Implement findAll()
    //
    // INSTRUCTIONS:
    //   Return a copy of all stored transactions.
    // ============================================================
    @Override
    public synchronized List<Transaction> findAll() {
        // TODO: Step 12 - return all transactions
        return new ArrayList<>(transactions);
    }

    // ============================================================
    // 📝 STEP 13: Implement clear()
    //
    // INSTRUCTIONS:
    //   Clear all transactions from the list.
    // ============================================================
    @Override
    public synchronized void clear() {
        // TODO: Step 13 - clear list
        transactions.clear();
    }
}
