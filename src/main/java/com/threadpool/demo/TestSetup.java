package com.threadpool.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestSetup {
    private static final Logger logger = LoggerFactory.getLogger(TestSetup.class);

    public static void main(String[] args) {
        logger.info("Custom Thread Pool project setup completed successfully!");
        logger.debug("Debug logging is working");
        System.out.println("Project structure created successfully!");
    }
}
