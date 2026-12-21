package com.gdb.service;

import com.gdb.concurrency.AccountLockRegistry;
import com.gdb.concurrency.ThreadPoolFactory;
import com.gdb.domain.IAccount;
import com.gdb.domain.Transaction;
import com.gdb.domain.TransactionType;
import com.gdb.repository.AccountRepository;
import com.gdb.repository.TransactionRepository;

import java.time.LocalDateTime;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Production-grade banking service combining fine-grained per-account locks,
 * lock-free atomic counters, non-blocking CompletableFuture API, and bounded execution timeouts.
 */
public class AsyncThreadSafeAccountService {

    private final AccountRepository accountRepo;
    private final TransactionRepository transactionRepo;
    private final AccountLockRegistry lockRegistry;
    private final ExecutorService executor;
    private final long timeoutMs;
    private final AtomicLong totalOperations;

    public AsyncThreadSafeAccountService(AccountRepository accountRepo, TransactionRepository transactionRepo, Properties config) {
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
        this.lockRegistry = new AccountLockRegistry();
        int poolSize = config != null ? Integer.parseInt(config.getProperty("service.thread.pool.size", "10")) : 10;
        this.timeoutMs = config != null ? Long.parseLong(config.getProperty("service.timeout.ms", "5000")) : 5000;
        this.executor = ThreadPoolFactory.newFixedPool(poolSize);
        this.totalOperations = new AtomicLong(0);
    }

    // ============================================================
    // 📝 STEP 1: Implement depositAsync(...) with timeout guard
    //
    // INSTRUCTIONS:
    //   1. Execute deposit under per-account lock using CompletableFuture.supplyAsync(..., executor).
    //   2. Apply .completeOnTimeout(...) using timeoutMs.
    //   3. Increment totalOperations counter atomically.
    // ============================================================
    public CompletableFuture<Transaction> depositAsync(int accountNumber, double amount) {
        // TODO: Step 1 - Asynchronous thread-safe deposit with timeout
        return CompletableFuture.supplyAsync(()->{
            ReentrantLock lock0=lockRegistry.lockFor(accountNumber);
            lock0.lock();
            lockRegistry.rwLockFor(accountNumber).writeLock().lock();
            try{
                com.gdb.domain.Account account=requireAccount(accountNumber);
                if(!Double.isFinite(amount)){
                    throw new IllegalArgumentException("Invalid amount");
                }
                Transaction result=account.depositWithTransaction(amount);
                accountRepo.update(account);
                transactionRepo.save(result);
                totalOperations.incrementAndGet();
                return result;
            }catch(Exception e){
                throw new CompletionException(e);
            }finally{
                lockRegistry.rwLockFor(accountNumber).writeLock().unlock();
                lock0.unlock();
            }
        },executor).completeOnTimeout(null,timeoutMs,TimeUnit.MILLISECONDS);
    }

    // ============================================================
    // 📝 STEP 2: Implement withdrawAsync(...) with timeout guard
    //
    // INSTRUCTIONS:
    //   1. Execute withdrawal under per-account lock using CompletableFuture.supplyAsync(..., executor).
    //   2. Apply .completeOnTimeout(...) using timeoutMs.
    //   3. Increment totalOperations counter atomically.
    // ============================================================
    public CompletableFuture<Transaction> withdrawAsync(int accountNumber, double amount, int pin) {
        // TODO: Step 2 - Asynchronous thread-safe withdrawal with timeout
        return CompletableFuture.supplyAsync(()->{
            ReentrantLock lock0=lockRegistry.lockFor(accountNumber);
            lock0.lock();
            lockRegistry.rwLockFor(accountNumber).writeLock().lock();
            try{
                com.gdb.domain.Account account=requireAccount(accountNumber);
                if(!Double.isFinite(amount)){
                    throw new IllegalArgumentException("Invalid amount");
                }
                Transaction result=account.withdrawWithTransaction(amount,pin);
                accountRepo.update(account);
                transactionRepo.save(result);
                totalOperations.incrementAndGet();
                return result;
            }catch(Exception e){
                throw new CompletionException(e);
            }finally{
                lockRegistry.rwLockFor(accountNumber).writeLock().unlock();
                lock0.unlock();
            }
        },executor).completeOnTimeout(null,timeoutMs,TimeUnit.MILLISECONDS);
    }

    // ============================================================
    // 📝 STEP 3: Implement transferAsync(...) with Deadlock-Free Lock Ordering
    //
    // INSTRUCTIONS:
    //   1. Order account locks by Math.min/Math.max.
    //   2. Execute transfer under both locks asynchronously.
    //   3. Apply .completeOnTimeout(...) using timeoutMs.
    // ============================================================
    public CompletableFuture<Transaction> transferAsync(int fromAcc, int toAcc, double amount, int pin) {
        // TODO: Step 3 - Asynchronous deadlock-free transfer
        int first=Math.min(fromAcc,toAcc);
        int second=Math.max(fromAcc,toAcc);
        return CompletableFuture.supplyAsync(()->{
            ReentrantLock lock0=lockRegistry.lockFor(first);
            lock0.lock();
            lockRegistry.rwLockFor(first).writeLock().lock();
            ReentrantLock lock1=lockRegistry.lockFor(second);
            lock1.lock();
            lockRegistry.rwLockFor(second).writeLock().lock();
            try{
                if(first==second||!Double.isFinite(amount)){
                    throw new IllegalArgumentException("Invalid transfer");
                }
                IAccount sender=requireAccount(fromAcc);
                IAccount receiver=requireAccount(toAcc);
                Transaction result=new TransferService().transferWithTransaction(sender,receiver,amount,pin);
                accountRepo.update(sender);
                accountRepo.update(receiver);
                transactionRepo.save(result);
                totalOperations.incrementAndGet();
                return result;
            }catch(Exception e){
                throw new CompletionException(e);
            }finally{
                lockRegistry.rwLockFor(second).writeLock().unlock();
                lock1.unlock();
                lockRegistry.rwLockFor(first).writeLock().unlock();
                lock0.unlock();
            }
        },executor).completeOnTimeout(null,timeoutMs,TimeUnit.MILLISECONDS);
    }

    // ============================================================
    // 📝 STEP 4: Implement getBalanceAsync(...) with ReadLock
    // ============================================================
    public CompletableFuture<Double> getBalanceAsync(int accountNumber, int pin) {
        // TODO: Step 4 - Asynchronous ReadLock balance query
        return CompletableFuture.supplyAsync(()->{
            var lock=lockRegistry.rwLockFor(accountNumber).readLock();
            lock.lock();
            try{
                IAccount account=requireAccount(accountNumber);
                if(!account.verifyPin(pin)){
                    throw new IllegalArgumentException("Invalid PIN");
                }
                totalOperations.incrementAndGet();
                return account.getBalance();
            }finally{
                lock.unlock();
            }
        },executor).completeOnTimeout(null,timeoutMs,TimeUnit.MILLISECONDS);
    }

    public long getTotalOperations() {
        return totalOperations.get();
    }

    public void shutdown() {
        ThreadPoolFactory.shutdownGracefully(executor, 3000);
    }

    public void saveAccount(IAccount account) {
        accountRepo.save(account);
    }

    public IAccount getAccount(int accountNumber) {
        return accountRepo.findById(accountNumber);
    }

    private com.gdb.domain.Account requireAccount(int number){
        IAccount account=accountRepo.findById(number);
        if(account==null){
            throw new IllegalArgumentException("Account not found");
        }
        return (com.gdb.domain.Account)account;
    }

    public CompletableFuture<IAccount> openAccountAsync(String type,int accountNumber,String name,int age,double initialBalance){
        return CompletableFuture.supplyAsync(()->{
            ReentrantLock lock0=lockRegistry.lockFor(accountNumber);
            lock0.lock();
            lockRegistry.rwLockFor(accountNumber).writeLock().lock();
            try{
                if(accountRepo.exists(accountNumber)){
                    throw new IllegalArgumentException("Account already exists");
                }
                IAccount result=com.gdb.domain.AccountFactory.createAccount(type,accountNumber,name,age,initialBalance);
                accountRepo.save(result);
                totalOperations.incrementAndGet();
                return result;
            }catch(Exception e){
                throw new CompletionException(e);
            }finally{
                lockRegistry.rwLockFor(accountNumber).writeLock().unlock();
                lock0.unlock();
            }
        },executor).completeOnTimeout(null,timeoutMs,TimeUnit.MILLISECONDS);
    }

    public CompletableFuture<IAccount> getAccountAsync(int accountNumber){
        return CompletableFuture.supplyAsync(()->{
            var lock=lockRegistry.rwLockFor(accountNumber).readLock();
            lock.lock();
            try{
                return (IAccount)requireAccount(accountNumber);
            }finally{
                lock.unlock();
            }
        },executor).completeOnTimeout(null,timeoutMs,TimeUnit.MILLISECONDS);
    }
}
