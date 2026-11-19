package com.studentanalytics.concurrency;

import java.util.ArrayList;
import java.util.List;

/**
 * Educational Demonstration for Thread Lifecycle and State Transitions.
 * Maps directly to Course Plan Syllabus Unit III & Lab 2, 3, 4.
 *
 * Demonstrates:
 * - Extending Thread vs implementing Runnable.
 * - Observing Thread.State (NEW, RUNNABLE, TIMED_WAITING, WAITING, TERMINATED).
 * - sleep(), join(), interrupt() operations.
 * - Daemon thread configuration and thread priorities.
 */
public class ThreadLifecycleDemo {

    public static class WorkerThread extends Thread {
        private final List<String> logs;

        public WorkerThread(String name, List<String> logs) {
            super(name);
            this.logs = logs;
        }

        @Override
        public void run() {
            logs.add(getName() + " entered RUNNING state. Priority: " + getPriority());
            try {
                logs.add(getName() + " sleeping for 200ms (entering TIMED_WAITING)...");
                Thread.sleep(200);
                logs.add(getName() + " woke up and completed task.");
            } catch (InterruptedException e) {
                logs.add(getName() + " was INTERRUPTED while sleeping!");
            }
        }
    }

    public static class TaskRunnable implements Runnable {
        private final List<String> logs;

        public TaskRunnable(List<String> logs) {
            this.logs = logs;
        }

        @Override
        public void run() {
            logs.add("TaskRunnable running on thread: " + Thread.currentThread().getName());
        }
    }

    /**
     * Executes a complete lifecycle trace and returns the recorded states.
     */
    public static List<String> runLifecycleTrace() throws InterruptedException {
        List<String> log = new ArrayList<>();

        WorkerThread worker = new WorkerThread("DemoWorker-1", log);
        log.add("State after instantiation: " + worker.getState()); // NEW

        worker.setPriority(Thread.NORM_PRIORITY + 2);
        worker.start();
        log.add("State immediately after start(): " + worker.getState()); // RUNNABLE

        // Brief sleep on caller thread so worker enters TIMED_WAITING
        Thread.sleep(50);
        log.add("Observed state during sleep(): " + worker.getState()); // TIMED_WAITING

        worker.join(); // wait for worker to terminate
        log.add("State after join(): " + worker.getState()); // TERMINATED

        // Demonstrate Runnable
        Thread runnableThread = new Thread(new TaskRunnable(log), "RunnableWorker");
        runnableThread.start();
        runnableThread.join();

        // Demonstrate Interrupt
        WorkerThread interruptedWorker = new WorkerThread("InterruptedWorker", log);
        interruptedWorker.start();
        Thread.sleep(30);
        interruptedWorker.interrupt();
        interruptedWorker.join();

        // Demonstrate Daemon thread
        Thread daemonThread = new Thread(() -> {
            log.add("Daemon thread running (isDaemon=" + Thread.currentThread().isDaemon() + ")");
        }, "DaemonWorker");
        daemonThread.setDaemon(true);
        daemonThread.start();
        daemonThread.join();

        return log;
    }
}
