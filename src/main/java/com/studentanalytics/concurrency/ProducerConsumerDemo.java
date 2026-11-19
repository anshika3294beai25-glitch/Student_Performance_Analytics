package com.studentanalytics.concurrency;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Educational Demonstration for Inter-Thread Communication and Guarded Blocks.
 * Maps directly to Course Plan Syllabus Unit III & Lab 7.
 *
 * Demonstrates:
 * - Bounded buffer shared between Producer and Consumer.
 * - Proper intrinsic lock synchronization.
 * - Guarded wait() loops to avoid spurious wakeups.
 * - notifyAll() signaling when space or items become available.
 */
public class ProducerConsumerDemo {

    public static class BoundedBuffer<T> {
        private final Queue<T> queue = new LinkedList<>();
        private final int capacity;

        public BoundedBuffer(int capacity) {
            this.capacity = capacity;
        }

        public synchronized void produce(T item, List<String> logs) throws InterruptedException {
            while (queue.size() == capacity) {
                logs.add("[Producer] Buffer full (" + capacity + "). Waiting for consumer...");
                wait(); // release lock and wait
            }
            queue.add(item);
            logs.add("[Producer] Produced: " + item + " | Buffer size: " + queue.size());
            notifyAll(); // notify waiting consumers
        }

        public synchronized T consume(List<String> logs) throws InterruptedException {
            while (queue.isEmpty()) {
                logs.add("[Consumer] Buffer empty. Waiting for producer...");
                wait(); // release lock and wait
            }
            T item = queue.poll();
            logs.add("[Consumer] Consumed: " + item + " | Buffer size: " + queue.size());
            notifyAll(); // notify waiting producers
            return item;
        }

        public synchronized int size() {
            return queue.size();
        }
    }

    public static List<String> runSimulation(int itemCount) throws InterruptedException {
        List<String> logs = new ArrayList<>();
        BoundedBuffer<String> buffer = new BoundedBuffer<>(3);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= itemCount; i++) {
                    buffer.produce("StudentRecord-" + i, logs);
                    Thread.sleep(30);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "DemoProducer");

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= itemCount; i++) {
                    buffer.consume(logs);
                    Thread.sleep(60);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "DemoConsumer");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        return logs;
    }
}
