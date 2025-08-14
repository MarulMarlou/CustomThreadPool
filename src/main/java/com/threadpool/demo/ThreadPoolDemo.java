package com.threadpool.demo;

import com.threadpool.core.*;
import com.threadpool.factory.CustomThreadFactory;
import com.threadpool.rejection.CustomRejectionHandler;

import java.util.concurrent.TimeUnit;

public class ThreadPoolDemo {
    public static void main(String[] args) throws InterruptedException {
        ThreadPoolConfig config = new ThreadPoolConfig(
                2,  // corePoolSize
                4,  // maxPoolSize
                5,  // keepAliveTime
                TimeUnit.SECONDS,
                3,  // queueSize
                1   // minSpareThreads
        );

        CustomThreadPool pool = new CustomThreadPool(
                config,
                new CustomThreadFactory("MyPool", false),
                new CustomRejectionHandler()
        );

        // Отправляем несколько задач
        for (int i = 1; i <= 10; i++) {
            int taskId = i;
            pool.execute(() -> {
                System.out.printf("[Task-%d] Started in %s%n",
                        taskId, Thread.currentThread().getName());
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.printf("[Task-%d] Finished%n", taskId);
            });
        }

        Thread.sleep(10000);
        pool.shutdown();
    }
}
