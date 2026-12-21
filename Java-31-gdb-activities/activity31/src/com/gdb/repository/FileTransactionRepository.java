package com.gdb.repository;

import com.gdb.domain.Account;
import com.gdb.domain.IAccount;
import com.gdb.domain.Transaction;
import com.gdb.domain.TransactionType;
import com.gdb.exceptions.DataAccessException;
import com.gdb.file.AtomicFileWriter;
import com.gdb.file.BackupManager;
import com.gdb.file.CsvMapper;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class FileTransactionRepository implements TransactionRepository {

    private final String filePath;
    private final boolean backupEnabled;
    private final int maxBackups;

    public FileTransactionRepository(String filePath, boolean backupEnabled, int maxBackups) {
        this.filePath = filePath;
        this.backupEnabled = backupEnabled;
        this.maxBackups = maxBackups;
        initFile();
    }

    public FileTransactionRepository(String filePath, int maxBackups) {
        this(filePath, true, maxBackups);
    }

    private void initFile() {
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                Files.write(path, Collections.singletonList(CsvMapper.TRANSACTION_HEADER));
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to initialize transaction file storage: " + e.getMessage(), e);
        }
    }

    @Override
    public synchronized void save(Transaction transaction) {
        if (transaction == null) return;
        List<Transaction> list = findAll();
        list.add(transaction);
        writeAll(list);
    }

    @Override
    public synchronized List<Transaction> findByAccount(int accountNumber) {
        return findAll().stream()
                .filter(t -> t.getAccountNumber() == accountNumber || 
                             t.getFromAccount() == accountNumber || 
                             t.getToAccount() == accountNumber)
                .collect(Collectors.toList());
    }

    @Override
    public synchronized List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) return list;
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                Transaction txn = CsvMapper.fromCsvTransaction(line);
                if (txn != null) {
                    list.add(txn);
                }
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to read transactions from file: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public synchronized void clear() {
        try {
            Path path = Paths.get(filePath);
            Files.write(path, Collections.singletonList(CsvMapper.TRANSACTION_HEADER));
        } catch (IOException e) {
            throw new DataAccessException("Failed to clear transactions file: " + e.getMessage(), e);
        }
    }

    @Override
    public synchronized void transfer(int fromAccountNumber, int toAccountNumber, double amount) {
        File file=new File(new File(filePath).getParentFile(),"accounts.csv");
        if(!file.exists()||fromAccountNumber==toAccountNumber||!Double.isFinite(amount)){
            throw new DataAccessException("Invalid transfer");
        }
        try{
            List<String> original=Files.readAllLines(file.toPath());
            List<String> updated=new ArrayList<>(original);
            Account from=null;
            IAccount to=null;
            int sender=-1;
            int receiver=-1;
            for(int i=0;i<original.size();i++){
                IAccount account=CsvMapper.fromCsv(original.get(i));
                if(account==null){
                    continue;
                }
                if(account.getAccountNumber()==fromAccountNumber){
                    from=(Account)account;
                    sender=i;
                }else if(account.getAccountNumber()==toAccountNumber){
                    to=account;
                    receiver=i;
                }
            }
            if(from==null||to==null||!from.hasPin()){
                throw new DataAccessException("Missing transfer account or PIN");
            }
            Transaction result=new com.gdb.service.TransferService().transferWithTransaction(from,to,amount,from.getStoredPin());
            updated.set(sender,CsvMapper.toCsv(from));
            updated.set(receiver,CsvMapper.toCsv(to));
            if(backupEnabled){
                BackupManager.backup(file.getPath(),maxBackups);
            }
            AtomicFileWriter.write(file.getPath(),updated);
            try{
                save(result);
            }catch(RuntimeException e){
                AtomicFileWriter.write(file.getPath(),original);
                throw e;
            }
        }catch(Exception e){
            throw new DataAccessException("File transfer failed",e);
        }
    }

    private void writeAll(List<Transaction> transactions) {
        try {
            if (backupEnabled) {
                BackupManager.backup(filePath, maxBackups);
            }
            List<String> lines = new ArrayList<>();
            lines.add(CsvMapper.TRANSACTION_HEADER);
            for (Transaction txn : transactions) {
                lines.add(CsvMapper.toCsv(txn));
            }
            AtomicFileWriter.write(filePath, lines);
        } catch (IOException e) {
            throw new DataAccessException("Failed to write transactions to file: " + e.getMessage(), e);
        }
    }
}
