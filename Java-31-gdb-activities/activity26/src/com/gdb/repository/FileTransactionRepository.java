package com.gdb.repository;

import com.gdb.domain.Transaction;
import com.gdb.domain.TransactionType;
import com.gdb.exceptions.DataAccessException;
import com.gdb.file.*;
import com.gdb.domain.Account;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * File-backed implementation of TransactionRepository.
 * Stores transaction records in a text file and supports atomic balance transfers.
 */
public class FileTransactionRepository implements TransactionRepository {

    private final String filePath;
    private final boolean autosave;
    private final List<Transaction> cache = new ArrayList<>();

    public FileTransactionRepository(String filePath, boolean autosave, int startId) {
        this.filePath = filePath;
        this.autosave = autosave;
        load();
    }

    public FileTransactionRepository(String filePath, int startId) {
        this(filePath, true, startId);
    }

    public FileTransactionRepository(String filePath) {
        this(filePath, true, 1);
    }

    // ============================================================
    // 📝 STEP 1: Implement load() and flush()
    // ============================================================
    public synchronized void load() {
        // TODO: Step 1 - Load transactions from file into cache
        Path path=Paths.get(filePath);
        if(!Files.exists(path)){
            return;
        }
        try{
            cache.clear();
            for(String line:Files.readAllLines(path)){
                Transaction item=CsvMapper.fromCsvTransaction(line);
                if(item!=null){
                    cache.add(item);
                }
            }
        }catch(IOException e){
            throw new DataAccessException("Cannot load "+filePath,e);
        }
    }

    public synchronized void flush() {
        // TODO: Step 1 - Flush cache to file atomically
        List<String> lines=new ArrayList<>();
        lines.add(CsvMapper.TRANSACTION_HEADER);
        for(Transaction item:cache){
            lines.add(CsvMapper.toCsv(item));
        }
        try{
            Properties props=RepositoryFactory.loadPersistenceProperties();
            if(Boolean.parseBoolean(props.getProperty("persistence.file.backup.enabled","true"))){
                BackupManager.backup(filePath,Integer.parseInt(props.getProperty("persistence.file.backup.max","5")));
            }
            AtomicFileWriter.write(filePath,lines);
        }catch(IOException e){
            throw new DataAccessException("Cannot save "+filePath,e);
        }
    }

    // ============================================================
    // 📝 STEP 2: Implement save(Transaction transaction)
    // ============================================================
    @Override
    public synchronized void save(Transaction transaction) {
        // TODO: Step 2 - Save transaction
        cache.add(transaction);
        if(autosave){
            flush();
        }
    }

    // ============================================================
    // 📝 STEP 3: Implement findByAccount(int accountNumber)
    // ============================================================
    @Override
    public synchronized List<Transaction> findByAccount(int accountNumber) {
        // TODO: Step 3 - Find transactions by account number
        List<Transaction> result=new ArrayList<>();
        for(Transaction t:cache){
            if(t.getAccountNumber()==accountNumber||t.getFromAccount()==accountNumber||t.getToAccount()==accountNumber){
                result.add(t);
            }
        }
        return result;
    }

    // ============================================================
    // 📝 STEP 4: Implement findAll()
    // ============================================================
    @Override
    public synchronized List<Transaction> findAll() {
        // TODO: Step 4 - Return all transactions
        return new ArrayList<>(cache);
    }

    // ============================================================
    // 📝 STEP 5: Implement clear()
    // ============================================================
    @Override
    public synchronized void clear() {
        // TODO: Step 5 - Clear transactions
        cache.clear();
        if(autosave){
            flush();
        }
    }

    // ============================================================
    // 📝 STEP 6: Implement transfer(int fromAccountNumber, int toAccountNumber, double amount)
    // ============================================================
    @Override
    public synchronized void transfer(int fromAccountNumber, int toAccountNumber, double amount) {
        // TODO: Step 6 - Atomic transfer across accounts in file repository
        File file=new File(new File(filePath).getParentFile(),"accounts.csv");
        FileAccountRepository accounts=new FileAccountRepository(file.getPath(),false,1001);
        Account from=(Account)accounts.findById(fromAccountNumber);
        Account to=(Account)accounts.findById(toAccountNumber);
        if(from==null||to==null||from==to||!from.hasPin()||!Double.isFinite(amount)){
            throw new DataAccessException("Invalid transfer");
        }
        try{
            List<String> original=Files.readAllLines(file.toPath());
            Transaction result=new com.gdb.service.TransferService().transferWithTransaction(from,to,amount,from.getStoredPin());
            accounts.flush();
            cache.add(result);
            try{
                flush();
            }catch(RuntimeException e){
                cache.remove(result);
                AtomicFileWriter.write(file.getPath(),original);
                throw e;
            }
        }catch(Exception e){
            throw new DataAccessException("File transfer failed",e);
        }
    }
}
