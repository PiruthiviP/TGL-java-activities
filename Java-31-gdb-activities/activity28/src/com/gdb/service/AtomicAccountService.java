package com.gdb.service;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Service demonstrating Lock-Free and Atomic primitives
 * including AtomicLong counters and CAS (Compare-And-Swap) patterns.
 */
public class AtomicAccountService {

    // ============================================================
    // 📝 STEP 9: Declare Atomic Variables
    //
    // INSTRUCTIONS:
    //   1. Declare private final AtomicLong globalTxnCounter.
    //   2. Declare private final AtomicLong totalDepositVolumeCents.
    //   3. Declare private final AtomicReference<String> systemStatus.
    // ============================================================
    // TODO: Step 9 - Atomic field declarations
    private final AtomicLong globalTxnCounter;
    private final AtomicLong totalDepositVolumeCents;
    private final AtomicReference<String> systemStatus;

    public AtomicAccountService() {
        // TODO: Step 9 - Initialize atomic fields
        this.globalTxnCounter=new AtomicLong(0);
        this.totalDepositVolumeCents=new AtomicLong(0);
        this.systemStatus=new AtomicReference<>("ONLINE");
    }

    // ============================================================
    // 📝 STEP 10: Implement nextTransactionId() & recordDepositVolume(...)
    //
    // INSTRUCTIONS:
    //   1. nextTransactionId(): return "ATOMIC-TXN-" + globalTxnCounter.incrementAndGet().
    //   2. recordDepositVolume(double amount): convert amount to cents (long) and call addAndGet().
    // ============================================================
    public String nextTransactionId() {
        // TODO: Step 10 - Increment and get atomic counter
        return "ATOMIC-TXN-"+globalTxnCounter.incrementAndGet();
    }

    public long recordDepositVolume(double amount) {
        // TODO: Step 10 - Atomic accumulation
        long cents=Math.round(amount*100);
        return totalDepositVolumeCents.addAndGet(cents);
    }

    public long getGlobalTransactionCount() {
        return globalTxnCounter.get();
    }

    public double getTotalDepositVolume() {
        return totalDepositVolumeCents.get()/100.0;
    }

    // ============================================================
    // 📝 STEP 11: Implement compareAndSetStatus(...)
    //
    // INSTRUCTIONS:
    //   Use CAS (systemStatus.compareAndSet(expected, updated)) to atomically transition status.
    // ============================================================
    public boolean updateSystemStatus(String expected, String updated) {
        // TODO: Step 11 - Compare and set status
        return systemStatus.compareAndSet(expected,updated);
    }

    public String getSystemStatus() {
        return systemStatus.get();
    }
}
