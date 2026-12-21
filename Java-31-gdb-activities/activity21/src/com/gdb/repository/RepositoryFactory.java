package com.gdb.repository;

import java.io.*;
import java.util.Properties;

/**
 * Factory creating and supplying repository instances based on persistence.properties configuration.
 */
public class RepositoryFactory {

    private static AccountRepository accountRepositoryInstance;
    private static TransactionRepository transactionRepositoryInstance;

    // ============================================================
    // 📝 STEP 14: Read persistence.mode from Configuration
    //
    // INSTRUCTIONS:
    //   1. Load properties from "config/persistence.properties" or classpath resource.
    //   2. Return property value for "persistence.mode" (default to "memory" if missing).
    // ============================================================
    public static String getPersistenceMode() {
        // TODO: Step 14 - read persistence.mode from properties
        Properties props=new Properties();
        try(InputStream input=RepositoryFactory.class.getClassLoader().getResourceAsStream("config/persistence.properties")){
            if(input!=null){
                props.load(input);
            }
        }catch(IOException e){
            throw new IllegalStateException(e);
        }
        return props.getProperty("persistence.mode","memory").trim();
    }

    // ============================================================
    // 📝 STEP 15: Implement getAccountRepository()
    //
    // INSTRUCTIONS:
    //   1. Check persistence mode:
    //      - "memory" -> return singleton InMemoryAccountRepository
    //      - "jdbc"   -> throw UnsupportedOperationException("JDBC repository not implemented yet - coming in Activity 22")
    //      - "file"   -> throw UnsupportedOperationException("File repository not implemented yet")
    //      - default  -> return InMemoryAccountRepository
    // ============================================================
    public static synchronized AccountRepository getAccountRepository() {
        // TODO: Step 15 - return appropriate AccountRepository
        String mode=getPersistenceMode();
        if("jdbc".equalsIgnoreCase(mode)){
            throw new UnsupportedOperationException("JDBC repository not implemented yet - coming in Activity 22");
        }
        if("file".equalsIgnoreCase(mode)){
            throw new UnsupportedOperationException("File repository not implemented yet");
        }
        if(accountRepositoryInstance==null){
            accountRepositoryInstance=new InMemoryAccountRepository();
        }
        return accountRepositoryInstance;
    }

    // ============================================================
    // 📝 STEP 16: Implement getTransactionRepository()
    //
    // INSTRUCTIONS:
    //   1. Check persistence mode:
    //      - "memory" -> return singleton InMemoryTransactionRepository
    //      - "jdbc"   -> throw UnsupportedOperationException("JDBC repository not implemented yet - coming in Activity 22")
    //      - "file"   -> throw UnsupportedOperationException("File repository not implemented yet")
    //      - default  -> return InMemoryTransactionRepository
    // ============================================================
    public static synchronized TransactionRepository getTransactionRepository() {
        // TODO: Step 16 - return appropriate TransactionRepository
        String mode=getPersistenceMode();
        if("jdbc".equalsIgnoreCase(mode)){
            throw new UnsupportedOperationException("JDBC repository not implemented yet - coming in Activity 22");
        }
        if("file".equalsIgnoreCase(mode)){
            throw new UnsupportedOperationException("File repository not implemented yet");
        }
        if(transactionRepositoryInstance==null){
            transactionRepositoryInstance=new InMemoryTransactionRepository();
        }
        return transactionRepositoryInstance;
    }
}
