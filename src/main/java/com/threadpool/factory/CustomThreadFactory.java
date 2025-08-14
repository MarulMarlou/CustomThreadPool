package com.threadpool.factory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomThreadFactory implements ThreadFactory {
    private static final Logger logger = LoggerFactory.getLogger(CustomThreadFactory.class);

    private final String poolName;
    private final AtomicInteger threadCount = new AtomicInteger(1);
    private final boolean daemon;

    public CustomThreadFactory(String poolName, boolean daemon) {
        this.poolName = poolName;
        this.daemon = daemon;
    }

    @Override
    public Thread newThread(Runnable r) {
        String threadName = poolName + "-worker-" + threadCount.getAndIncrement();
        logger.info("[ThreadFactory] Creating new thread: {}", threadName);

        Thread t = new Thread(r, threadName);
        t.setDaemon(daemon);
        t.setPriority(Thread.NORM_PRIORITY);

        t.setUncaughtExceptionHandler((thread, e) ->
                logger.error("[ThreadFactory] Uncaught exception in {}: {}", thread.getName(), e.getMessage(), e)
        );
        return t;
    }
}
