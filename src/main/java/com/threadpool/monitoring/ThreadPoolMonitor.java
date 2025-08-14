package com.threadpool.monitoring;

import com.threadpool.core.CustomThreadPool;

public class ThreadPoolMonitor {
    private final CustomThreadPool pool;

    public ThreadPoolMonitor(CustomThreadPool pool) {
        this.pool = pool;
    }

    public void printStatus() {
        System.out.println("=== Thread Pool Status ===");
        System.out.println("Active Threads: " + pool.getActiveCount());
        System.out.println("Total Workers: " + pool.getWorkerCount());
        System.out.println("Queued tasks total: " + pool.getTotalQueuedTasks());
        System.out.println("==========================");
    }
}
