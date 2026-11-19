package com.studentanalytics.concurrency;

import java.util.concurrent.*;

/**
 * Thread pool management for asynchronous background report generation and data processing.
 * Demonstrates:
 * - Multithreading & Concurrency: ExecutorService, Callable, Future, ScheduledExecutorService.
 * - Graceful shutdown and worker lifecycle management.
 */
public class ReportWorkerThreadPool {

    private static volatile ReportWorkerThreadPool instance;

    private final ExecutorService executorService;
    private final ScheduledExecutorService scheduledExecutorService;

    private ReportWorkerThreadPool() {
        // Fixed thread pool for CPU and I/O tasks
        this.executorService = Executors.newFixedThreadPool(4, new ThreadFactory() {
            private int counter = 1;
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "ReportWorker-" + counter++);
                t.setDaemon(true); // Daemon thread so JVM can exit cleanly
                return t;
            }
        });

        // Scheduled executor for periodic auto-refreshes or delayed tasks
        this.scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ScheduledWorker");
            t.setDaemon(true);
            return t;
        });
    }

    public static ReportWorkerThreadPool getInstance() {
        if (instance == null) {
            synchronized (ReportWorkerThreadPool.class) {
                if (instance == null) {
                    instance = new ReportWorkerThreadPool();
                }
            }
        }
        return instance;
    }

    /**
     * Submits a Runnable task to the background executor.
     */
    public Future<?> submit(Runnable task) {
        return executorService.submit(task);
    }

    /**
     * Submits a Callable task to the background executor and returns a Future.
     */
    public <T> Future<T> submit(Callable<T> task) {
        return executorService.submit(task);
    }

    /**
     * Schedules a task to run after a specified delay.
     */
    public ScheduledFuture<?> schedule(Runnable task, long delay, TimeUnit unit) {
        return scheduledExecutorService.schedule(task, delay, unit);
    }

    /**
     * Shuts down thread pools gracefully.
     */
    public void shutdown() {
        executorService.shutdown();
        scheduledExecutorService.shutdown();
        try {
            if (!executorService.awaitTermination(2, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
            if (!scheduledExecutorService.awaitTermination(2, TimeUnit.SECONDS)) {
                scheduledExecutorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            scheduledExecutorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
