package com.gdb.tests;

import com.gdb.concurrency.ThroughputBenchmark;
import com.gdb.domain.AccountFactory;
import com.gdb.domain.IAccount;
import com.gdb.domain.Transaction;
import com.gdb.repository.AccountRepository;
import com.gdb.repository.InMemoryAccountRepository;
import com.gdb.repository.InMemoryTransactionRepository;
import com.gdb.repository.TransactionRepository;
import com.gdb.service.AsyncThreadSafeAccountService;
import com.gdb.service.LockedAccountService;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.*;

public class TestNfrThroughput {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("  ACTIVITY 31 — THREAD-SAFE + ASYNC + NFR MEASUREMENT       ");
        System.out.println("============================================================");

        try {
            testAsyncThreadSafeServiceCorrectness();
            testThroughputBenchmarkComparison();
            testNfrSlaRequirements();

            System.out.println("\n============================================================");
            System.out.println("  ALL ACTIVITY 31 NFR BENCHMARK TESTS PASSED!");
            System.out.println("============================================================");
        } catch (Throwable t) {
            System.err.println("\n❌ TEST SUITE FAILED: " + t.getMessage());
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void testAsyncThreadSafeServiceCorrectness() throws Exception {
        System.out.println("\n[TEST 1] AsyncThreadSafeAccountService Correctness Verification:");
        // TODO: Test asynchronous operations and balance correctness
        TransactionRepository history=new InMemoryTransactionRepository();
        AsyncThreadSafeAccountService service=new AsyncThreadSafeAccountService(new InMemoryAccountRepository(),history,config());
        try{
            IAccount a=service.openAccountAsync("Savings",1001,"Alice",28,20000).get();
            IAccount b=service.openAccountAsync("Savings",1002,"Bob",32,20000).get();
            int pin=java.util.concurrent.ThreadLocalRandom.current().nextInt(1000,10000);
            a.setPin(pin);
            b.setPin(pin);
            long start=System.nanoTime();
            Transaction deposit=service.depositAsync(1001,5000).get();
            double latency=(System.nanoTime()-start)/1000000.0;
            System.out.println("Single Op Latency (ms): "+latency);
            assert latency<100;
            Transaction withdrawal=service.withdrawAsync(1001,2500,pin).get();
            System.out.println("Deposit balance: "+deposit.getBalanceAfter());
            System.out.println("Withdrawal balance: "+withdrawal.getBalanceAfter());
            assert deposit.getBalanceAfter()==25000;
            assert withdrawal.getBalanceAfter()==22500;
            CompletableFuture<Transaction> forward=service.transferAsync(1001,1002,500,pin);
            CompletableFuture<Transaction> reverse=service.transferAsync(1002,1001,200,pin);
            assert forward.get()!=null&&reverse.get()!=null;
            double first=service.getBalanceAsync(1001,pin).get();
            double second=service.getBalanceAsync(1002,pin).get();
            assert first==22200&&second==20300;
            try{
                service.withdrawAsync(1001,100,pin-1).get();
                throw new AssertionError("Wrong PIN accepted");
            }catch(ExecutionException expected){
                assert expected.getCause() instanceof com.gdb.exceptions.InvalidPinException;
            }
            assert service.getAccountAsync(1001).get().getBalance()==first;
            assert history.findAll().size()==4;
        }finally{
            service.shutdown();
        }
    }

    private static void testThroughputBenchmarkComparison() throws Exception {
        System.out.println("\n[TEST 2] Synchronous vs Asynchronous Throughput Benchmark:");
        // TODO: Benchmark sync vs async services
        int count=1000;
        int concurrency=10;
        LockedAccountService sync=new LockedAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());
        TransactionRepository history=new InMemoryTransactionRepository();
        AsyncThreadSafeAccountService async=new AsyncThreadSafeAccountService(new InMemoryAccountRepository(),history,config());
        try{
            sync.saveAccount(AccountFactory.createAccount("Savings",1001,"Alice",28,20000));
            async.saveAccount(AccountFactory.createAccount("Savings",1001,"Alice",28,20000));
            syncResult=ThroughputBenchmark.runBenchmark("Synchronous",()->{
                try{
                    sync.deposit(1001,1);
                }catch(Exception e){
                    throw new CompletionException(e);
                }
            },count,concurrency);
            asyncResult=ThroughputBenchmark.runBenchmark("Asynchronous",()->{
                if(async.depositAsync(1001,1).join()==null){
                    throw new IllegalStateException("Deposit timeout");
                }
            },count,concurrency);
            ThroughputBenchmark.printComparisonTable(syncResult,asyncResult);
            assert sync.getAccount(1001).getBalance()==20000+count;
            assert async.getAccount(1001).getBalance()==20000+count;
            assert history.findAll().size()==count;
            assert async.getTotalOperations()==count;
        }finally{
            async.shutdown();
        }
    }

    private static void testNfrSlaRequirements() throws Exception {
        System.out.println("\n[TEST 3] NFR SLA Threshold Assertions:");
        // TODO: Assert latency and throughput criteria
        for(ThroughputBenchmark.BenchmarkResult result:List.of(syncResult,asyncResult)){
            assert result.errorRatePercent==0;
            assert result.opsPerSecond>0;
            assert result.p95LatencyMs<100;
            assert result.p99LatencyMs>=result.p95LatencyMs;
            System.out.println(result.name+" P95 (ms): "+result.p95LatencyMs);
        }
    }

    private static ThroughputBenchmark.BenchmarkResult syncResult;
    private static ThroughputBenchmark.BenchmarkResult asyncResult;

    private static Properties config() throws Exception{
        Properties config=new Properties();
        try(InputStream in=TestNfrThroughput.class.getResourceAsStream("/config/persistence.properties")){
            config.load(in);
        }
        return config;
    }
}
