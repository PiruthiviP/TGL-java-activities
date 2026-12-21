package com.gdb.concurrency;

import java.util.*;

/**
 * NFR performance benchmark measuring throughput (ops/sec),
 * average latency, and percentile latencies (P95, P99).
 */
public class ThroughputBenchmark {

    public static class BenchmarkResult {
        public final String name;
        public final int totalOperations;
        public final long durationMs;
        public final double opsPerSecond;
        public final double avgLatencyMs;
        public final double p95LatencyMs;
        public final double p99LatencyMs;
        public final double errorRatePercent;

        public BenchmarkResult(String name, int totalOperations, long durationMs,
                               double avgLatencyMs, double p95LatencyMs, double p99LatencyMs, double errorRatePercent) {
            this.name = name;
            this.totalOperations = totalOperations;
            this.durationMs = durationMs;
            this.opsPerSecond = durationMs > 0 ? (totalOperations * 1000.0) / durationMs : 0.0;
            this.avgLatencyMs = avgLatencyMs;
            this.p95LatencyMs = p95LatencyMs;
            this.p99LatencyMs = p99LatencyMs;
            this.errorRatePercent = errorRatePercent;
        }
    }

    // ============================================================
    // 📝 STEP 5: Implement calculatePercentile(...)
    //
    // INSTRUCTIONS:
    //   Sort latencies and compute the value at percentile (0.0 to 100.0).
    // ============================================================
    public static double calculatePercentile(List<Long> latencies, double percentile) {
        // TODO: Step 5 - Calculate latency percentile
        if(latencies.isEmpty()){
            return 0;
        }
        if(percentile<0||percentile>100){
            throw new IllegalArgumentException("Percentile out of range");
        }
        List<Long> sorted=new ArrayList<>(latencies);
        Collections.sort(sorted);
        int index=(int)Math.ceil(sorted.size()*percentile/100.0)-1;
        return sorted.get(Math.max(0,index));
    }

    // ============================================================
    // 📝 STEP 6: Implement printComparisonTable(...)
    //
    // INSTRUCTIONS:
    //   Print structured comparison table displaying metrics for both results.
    // ============================================================
    public static void printComparisonTable(BenchmarkResult syncRes, BenchmarkResult asyncRes) {
        // TODO: Step 6 - Format and print comparison table
        System.out.printf("%-22s %16s %16s%n","Metric",syncRes.name,asyncRes.name);
        System.out.printf("%-22s %16d %16d%n","Operations",syncRes.totalOperations,asyncRes.totalOperations);
        System.out.printf("%-22s %16d %16d%n","Elapsed ms",syncRes.durationMs,asyncRes.durationMs);
        System.out.printf("%-22s %16.3f %16.3f%n","Operations/sec",syncRes.opsPerSecond,asyncRes.opsPerSecond);
        System.out.printf("%-22s %16.3f %16.3f%n","Average ms",syncRes.avgLatencyMs,asyncRes.avgLatencyMs);
        System.out.printf("%-22s %16.3f %16.3f%n","P95 ms",syncRes.p95LatencyMs,asyncRes.p95LatencyMs);
        System.out.printf("%-22s %16.3f %16.3f%n","P99 ms",syncRes.p99LatencyMs,asyncRes.p99LatencyMs);
        System.out.printf("%-22s %16.3f %16.3f%n","Error rate (%)",syncRes.errorRatePercent,asyncRes.errorRatePercent);
    }

    public static BenchmarkResult runBenchmark(String serviceName,Runnable task,int totalOps,int concurrency) throws InterruptedException{
        if(totalOps<=0||concurrency<=0){
            throw new IllegalArgumentException("Positive workload required");
        }
        List<Long> times=Collections.synchronizedList(new ArrayList<>());
        java.util.concurrent.atomic.AtomicInteger errors=new java.util.concurrent.atomic.AtomicInteger();
        Thread[] workers=new Thread[concurrency];
        long start=System.nanoTime();
        for(int i=0;i<concurrency;i++){
            int first=i;
            workers[i]=new Thread(()->{
                for(int j=first;j<totalOps;j+=concurrency){
                    long before=System.nanoTime();
                    try{
                        task.run();
                    }catch(RuntimeException e){
                        errors.incrementAndGet();
                    }finally{
                        times.add(System.nanoTime()-before);
                    }
                }
            });
            workers[i].start();
        }
        for(Thread worker:workers){
            worker.join();
        }
        long duration=(long)Math.ceil((System.nanoTime()-start)/1000000.0);
        if(times.size()!=totalOps){
            throw new IllegalStateException("Incomplete benchmark");
        }
        double sum=0;
        for(long nanos:times){
            sum+=nanos;
        }
        return new BenchmarkResult(serviceName,totalOps,duration,sum/totalOps/1000000.0,
            calculatePercentile(times,95)/1000000.0,calculatePercentile(times,99)/1000000.0,
            errors.get()*100.0/totalOps);
    }
}
