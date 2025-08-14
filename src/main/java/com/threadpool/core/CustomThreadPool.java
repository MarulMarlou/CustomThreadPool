package com.threadpool.core;

import com.threadpool.distribution.TaskDistributor;
import com.threadpool.factory.CustomThreadFactory;
import com.threadpool.rejection.CustomRejectionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class CustomThreadPool implements CustomExecutor {
    private static final Logger logger = LoggerFactory.getLogger(CustomThreadPool.class);

    private final ThreadPoolConfig config;
    private final CustomThreadFactory threadFactory;
    private final CustomRejectionHandler rejectionHandler;

    private final List<BlockingQueue<Runnable>> queues;
    private final TaskDistributor distributor;
    private final List<Thread> workers = Collections.synchronizedList(new ArrayList<>());

    private final AtomicBoolean isShutdown = new AtomicBoolean(false);

    public CustomThreadPool(ThreadPoolConfig config,
                            CustomThreadFactory threadFactory,
                            CustomRejectionHandler rejectionHandler) {
        this.config = config;
        this.threadFactory = threadFactory;
        this.rejectionHandler = rejectionHandler;

        this.queues = new ArrayList<>();
        for (int i = 0; i < config.getMaxPoolSize(); i++) {
            queues.add(new LinkedBlockingQueue<>(config.getQueueSize()));
        }
        this.distributor = new TaskDistributor(queues);

        // Запускаем corePoolSize потоков
        for (int i = 0; i < config.getCorePoolSize(); i++) {
            addWorker(i);
        }
    }

    private void addWorker(int index) {
        BlockingQueue<Runnable> queue = queues.get(index);
        CustomWorkerThread workerRunnable = new CustomWorkerThread(queue, config, this);
        Thread worker = threadFactory.newThread(workerRunnable);
        workers.add(worker);
        worker.start();
    }

    public int getWorkerCount() {
        return workers.size();
    }

    public int getActiveCount() {
        int active = 0;
        for (BlockingQueue<Runnable> queue : queues) {
            if (!queue.isEmpty()) active++;
        }
        return active;
    }

    public int getTotalQueuedTasks() {
        return queues.stream().mapToInt(BlockingQueue::size).sum();
    }

    @Override
    public void execute(Runnable command) {
        if (isShutdown.get()) {
            rejectionHandler.rejectedExecution(command, this);
            return;
        }

        boolean offered = distributor.submit(command);
        if (!offered) {
            // Если задача не влезла в очередь — добавим поток, если возможно
            if (workers.size() < config.getMaxPoolSize()) {
                int index = workers.size();
                addWorker(index);
                if (!distributor.submit(command)) {
                    rejectionHandler.rejectedExecution(command, this);
                }
            } else {
                rejectionHandler.rejectedExecution(command, this);
            }
        } else {
            logger.info("[Pool] Task accepted into queue: {}", command);
        }
    }

    @Override
    public <T> Future<T> submit(Callable<T> callable) {
        if (isShutdown.get()) {
            rejectionHandler.rejectedExecution(callable, this);
            return CompletableFuture.failedFuture(
                    new RejectedExecutionException("Pool is shut down")
            );
        }
        FutureTask<T> future = new FutureTask<>(callable);
        execute(future);
        return future;
    }

    @Override
    public void shutdown() {
        logger.info("[Pool] Shutdown initiated...");
        isShutdown.set(true);
    }

    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        long deadline = System.nanoTime() + unit.toNanos(timeout);

        for (Thread worker : workers) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) return false;
            worker.join(TimeUnit.NANOSECONDS.toMillis(remaining));
        }
        logger.info("[Pool] All workers terminated.");
        return true;
    }

    @Override
    public void shutdownNow() {
        logger.info("[Pool] Force shutdown initiated...");
        isShutdown.set(true);
        for (Thread worker : workers) {
            worker.interrupt();
        }
    }

    public boolean canTerminateWorker() {
        return workers.size() > config.getCorePoolSize();
    }
}
