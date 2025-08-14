package com.threadpool.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.threadpool.core.ThreadPoolConfig;
import com.threadpool.core.CustomThreadPool;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class CustomWorkerThread implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(CustomWorkerThread.class);

    private final BlockingQueue<Runnable> taskQueue;
    private final ThreadPoolConfig config;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final CustomThreadPool parentPool;

    public CustomWorkerThread(BlockingQueue<Runnable> taskQueue, ThreadPoolConfig config, CustomThreadPool parentPool) {
        this.taskQueue = taskQueue;
        this.config = config;
        this.parentPool = parentPool;
    }

    @Override
    public void run() {
        try {
            while (running.get() && !Thread.currentThread().isInterrupted()) {
                Runnable task = taskQueue.poll(config.getKeepAliveTime(), config.getTimeUnit());
                if (task != null) {
                    logger.info("[Worker] {} executes {}",
                            Thread.currentThread().getName(), task.getClass().getSimpleName());
                    try {
                        task.run();
                    } catch (Throwable t) {
                        logger.error("[Worker] Task threw exception: {}", t.getMessage(), t);
                    }
                } else {
                    // Простой дольше, чем keepAliveTime
                    if (parentPool.canTerminateWorker()) {
                        logger.info("[Worker] {} idle timeout, stopping.", Thread.currentThread().getName());
                        break;
                    }
                }
            }
        } catch (InterruptedException e) {
            logger.info("[Worker] {} interrupted, shutting down.", Thread.currentThread().getName());
            Thread.currentThread().interrupt();
        }
        logger.info("[Worker] {} terminated.", Thread.currentThread().getName());
    }

    public void stopWorker() {
        running.set(false);
    }
}
