package com.gdb.repository;

import com.gdb.domain.*;
import com.gdb.exceptions.DataAccessException;
import com.gdb.file.*;
import com.gdb.domain.Account;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * File-backed implementation of AccountRepository.
 * Stores account records in a CSV/text file with atomic writes.
 */
public class FileAccountRepository implements AccountRepository {

    private final String filePath;
    private final boolean autosave;
    private int nextAccountNumber;
    private final Map<Integer, IAccount> cache = new HashMap<>();

    public FileAccountRepository(String filePath, boolean autosave, int startAccountNumber) {
        this.filePath = filePath;
        this.autosave = autosave;
        this.nextAccountNumber = startAccountNumber;
        load();
    }

    public FileAccountRepository(String filePath, int startAccountNumber) {
        this(filePath, true, startAccountNumber);
    }

    public FileAccountRepository(String filePath) {
        this(filePath, true, 1001);
    }

    // ============================================================
    // 📝 STEP 1: Implement load()
    //
    // INSTRUCTIONS:
    //   Read accounts from filePath and populate the memory cache.
    // ============================================================
    public synchronized void load() {
        // TODO: Step 1 - Load accounts from file into cache
        Path path=Paths.get(filePath);
        if(!Files.exists(path)){
            return;
        }
        try{
            cache.clear();
            for(String line:Files.readAllLines(path)){
                IAccount item=CsvMapper.fromCsv(line);
                if(item!=null){
                    cache.put(item.getAccountNumber(),item);
                    nextAccountNumber=Math.max(nextAccountNumber,item.getAccountNumber()+1);
                }
            }
        }catch(IOException e){
            throw new DataAccessException("Cannot load "+filePath,e);
        }
    }

    // ============================================================
    // 📝 STEP 2: Implement flush()
    //
    // INSTRUCTIONS:
    //   Serialize cache to CSV lines and write using AtomicFileWriter.
    // ============================================================
    public synchronized void flush() {
        // TODO: Step 2 - Flush cache to file atomically
        List<String> lines=new ArrayList<>();
        lines.add(CsvMapper.ACCOUNT_HEADER);
        for(IAccount item:cache.values()){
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
    // 📝 STEP 3: Implement save(IAccount account)
    // ============================================================
    @Override
    public synchronized void save(IAccount account) {
        // TODO: Step 3 - Save account to cache (and flush if autosave)
        cache.put(account.getAccountNumber(),account);
        nextAccountNumber=Math.max(nextAccountNumber,account.getAccountNumber()+1);
        if(autosave){
            flush();
        }
    }

    // ============================================================
    // 📝 STEP 4: Implement findById(int accountNumber)
    // ============================================================
    @Override
    public synchronized IAccount findById(int accountNumber) {
        // TODO: Step 4 - Find account by ID from cache
        return cache.get(accountNumber);
    }

    // ============================================================
    // 📝 STEP 5: Implement findAll()
    // ============================================================
    @Override
    public synchronized List<IAccount> findAll() {
        // TODO: Step 5 - Return all accounts from cache
        return new ArrayList<>(cache.values());
    }

    // ============================================================
    // 📝 STEP 6: Implement update(IAccount account)
    // ============================================================
    @Override
    public synchronized void update(IAccount account) {
        // TODO: Step 6 - Update account in cache
        save(account);
    }

    // ============================================================
    // 📝 STEP 7: Implement delete(int accountNumber)
    // ============================================================
    @Override
    public synchronized void delete(int accountNumber) {
        // TODO: Step 7 - Delete account from cache
        cache.remove(accountNumber);
        if(autosave){
            flush();
        }
    }

    // ============================================================
    // 📝 STEP 8: Implement exists(int accountNumber)
    // ============================================================
    @Override
    public synchronized boolean exists(int accountNumber) {
        // TODO: Step 8 - Check if account exists in cache
        return cache.containsKey(accountNumber);
    }

    // ============================================================
    // 📝 STEP 9: Implement nextAccountNumber()
    // ============================================================
    @Override
    public synchronized int nextAccountNumber() {
        // TODO: Step 9 - Return current nextAccountNumber and post-increment
        return nextAccountNumber++;
    }
}
