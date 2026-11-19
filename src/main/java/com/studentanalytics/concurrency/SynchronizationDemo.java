package com.studentanalytics.concurrency;

/**
 * Educational Demonstration for Race Conditions and Thread Synchronization.
 * Maps directly to Course Plan Syllabus Unit III & Lab 5, 6.
 *
 * Demonstrates:
 * - Unsynchronized shared counter leading to lost updates / race conditions.
 * - Synchronized method providing mutual exclusion and memory visibility.
 * - Synchronized block protecting only the critical section.
 */
public class SynchronizationDemo {

    public static class UnsynchronizedCounter {
        private int count = 0;

        public void increment() {
            // Non-atomic read-modify-write operation
            count++;
        }

        public int getCount() {
            return count;
        }
    }

    public static class SynchronizedMethodCounter {
        private int count = 0;

        public synchronized void increment() {
            count++;
        }

        public synchronized int getCount() {
            return count;
        }
    }

    public static class SynchronizedBlockCounter {
        private int count = 0;
        private final Object lock = new Object();

        public void increment() {
            // Non-critical operations can execute concurrently here
            synchronized (lock) {
                // Critical section protected by explicit lock object
                count++;
            }
        }

        public int getCount() {
            synchronized (lock) {
                return count;
            }
        }
    }

    public static class DemoResult {
        public final int expected;
        public final int unsynchronizedFinal;
        public final int synchronizedMethodFinal;
        public final int synchronizedBlockFinal;

        public DemoResult(int expected, int unsync, int syncMethod, int syncBlock) {
            this.expected = expected;
            this.unsynchronizedFinal = unsync;
            this.synchronizedMethodFinal = syncMethod;
            this.synchronizedBlockFinal = syncBlock;
        }
    }

    public static DemoResult runComparison(int threads, int incrementsPerThread) throws InterruptedException {
        int expected = threads * incrementsPerThread;

        UnsynchronizedCounter unsync = new UnsynchronizedCounter();
        SynchronizedMethodCounter syncMethod = new SynchronizedMethodCounter();
        SynchronizedBlockCounter syncBlock = new SynchronizedBlockCounter();

        // 1. Run unsynchronized
        Thread[] t1 = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            t1[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    unsync.increment();
                }
            });
            t1[i].start();
        }
        for (Thread t : t1) t.join();

        // 2. Run synchronized method
        Thread[] t2 = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            t2[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    syncMethod.increment();
                }
            });
            t2[i].start();
        }
        for (Thread t : t2) t.join();

        // 3. Run synchronized block
        Thread[] t3 = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            t3[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    syncBlock.increment();
                }
            });
            t3[i].start();
        }
        for (Thread t : t3) t.join();

        return new DemoResult(expected, unsync.getCount(), syncMethod.getCount(), syncBlock.getCount());
    }
}
