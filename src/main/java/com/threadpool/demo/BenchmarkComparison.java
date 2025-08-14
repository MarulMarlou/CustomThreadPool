package com.threadpool.demo;

import com.threadpool.core.*;
import com.threadpool.factory.CustomThreadFactory;
import com.threadpool.rejection.CustomRejectionHandler;

import java.util.concurrent.*;

public class BenchmarkComparison {
    public static void main(String[] args) throws InterruptedException {
        int tasks = 50000;

        // Benchmark CustomThreadPool
        ThreadPoolConfig config = new ThreadPoolConfig(4, 8, 5, TimeUnit.SECONDS, 100, 2);
        CustomThreadPool customPool = new CustomThreadPool(
                config,
                new CustomThreadFactory("BenchPool", false),
                new CustomRejectionHandler()
        );

        long startCustom = System.currentTimeMillis();
        for (int i = 0; i < tasks; i++) {
            customPool.execute(() -> {});
        }
        customPool.shutdown();
        customPool.awaitTermination(60, TimeUnit.SECONDS);
        long customTime = System.currentTimeMillis() - startCustom;

        // Benchmark ThreadPoolExecutor
        ExecutorService standardPool = new ThreadPoolExecutor(
                4, 8, 5, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(100),
                Executors.defaultThreadFactory(),
                new ThreadPoolExecutor.AbortPolicy()
        );

        long startStd = System.currentTimeMillis();
        for (int i = 0; i < tasks; i++) {
            standardPool.execute(() -> {});
        }
        standardPool.shutdown();
        standardPool.awaitTermination(60, TimeUnit.SECONDS);
        long stdTime = System.currentTimeMillis() - startStd;

        System.out.printf("CustomThreadPool: %d ms%n", customTime);
        System.out.printf("ThreadPoolExecutor: %d ms%n", stdTime);
    }
}
