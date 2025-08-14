package com.threadpool.distribution;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskDistributor {
    private final List<BlockingQueue<Runnable>> queues;
    private final AtomicInteger index = new AtomicInteger(0);

    public TaskDistributor(List<BlockingQueue<Runnable>> queues) {
        this.queues = queues;
    }

    public boolean submit(Runnable task) {
        int pos = index.getAndIncrement() % queues.size();
        return queues.get(pos).offer(task);
    }
}
