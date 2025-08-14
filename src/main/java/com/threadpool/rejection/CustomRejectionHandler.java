package com.threadpool.rejection;

import com.threadpool.core.CustomExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.RejectedExecutionException;

public class CustomRejectionHandler {
    private static final Logger logger = LoggerFactory.getLogger(CustomRejectionHandler.class);

    public void rejectedExecution(Object task, CustomExecutor executor) {
        logger.warn("[Rejected] Task {} was rejected due to overload!", task);
        throw new RejectedExecutionException("Task " + task + " was rejected");
    }
}
