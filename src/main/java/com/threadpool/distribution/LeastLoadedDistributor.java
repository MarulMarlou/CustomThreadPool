package com.threadpool.distribution;

import java.util.List;
import java.util.concurrent.BlockingQueue;

public class LeastLoadedDistributor {
    private final List<BlockingQueue<Runnable>> queues;

    public LeastLoadedDistributor(List<BlockingQueue<Runnable>> queues) {
        this.queues = queues;
    }

    public boolean submit(Runnable task) {
        BlockingQueue<Runnable> leastLoaded = queues.get(0);
        for (BlockingQueue<Runnable> q : queues) {
            if (q.size() < leastLoaded.size()) {
                leastLoaded = q;
            }
        }
        return leastLoaded.offer(task);
    }
}
