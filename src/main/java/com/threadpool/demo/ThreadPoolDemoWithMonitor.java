package com.threadpool.demo;

import com.threadpool.core.*;
import com.threadpool.factory.CustomThreadFactory;
import com.threadpool.monitoring.ThreadPoolMonitor;
import com.threadpool.rejection.CustomRejectionHandler;

import java.util.concurrent.TimeUnit;

public class ThreadPoolDemoWithMonitor {
    public static void main(String[] args) throws InterruptedException {
        ThreadPoolConfig config = new ThreadPoolConfig(2, 4, 5, TimeUnit.SECONDS, 3, 1);
        CustomThreadPool pool = new CustomThreadPool(
                config,
                new CustomThreadFactory("MyPool", false),
                new CustomRejectionHandler()
        );

        ThreadPoolMonitor monitor = new ThreadPoolMonitor(pool);

        for (int i = 1; i <= 8; i++) {
            int taskId = i;
            pool.execute(() -> {
                String name = Thread.currentThread().getName();
                System.out.printf("[Task-%d] Started in %s%n", taskId, name);
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {}
                System.out.printf("[Task-%d] Finished%n", taskId);
            });
        }

        for (int t = 0; t < 5; t++) {
            monitor.printStatus();
            Thread.sleep(1000);
        }

        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
        monitor.printStatus();
    }
}
