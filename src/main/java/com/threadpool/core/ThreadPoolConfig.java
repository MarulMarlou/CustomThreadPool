package com.threadpool.core;

import java.util.concurrent.TimeUnit;

public class ThreadPoolConfig {
    private final int corePoolSize;
    private final int maxPoolSize;
    private final long keepAliveTime;
    private final TimeUnit timeUnit;
    private final int queueSize;
    private final int minSpareThreads;

    public ThreadPoolConfig(int corePoolSize, int maxPoolSize, long keepAliveTime,
                            TimeUnit timeUnit, int queueSize, int minSpareThreads) {
        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.keepAliveTime = keepAliveTime;
        this.timeUnit = timeUnit;
        this.queueSize = queueSize;
        this.minSpareThreads = minSpareThreads;
    }

    public int getCorePoolSize() {
        return corePoolSize;
    }
    public int getMaxPoolSize() {
        return maxPoolSize;
    }
    public long getKeepAliveTime() {
        return keepAliveTime;
    }
    public TimeUnit getTimeUnit() {
        return timeUnit;
    }
    public int getQueueSize() {
        return queueSize;
    }
    public int getMinSpareThreads() {
        return minSpareThreads;
    }
}
