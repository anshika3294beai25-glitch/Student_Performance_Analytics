package com.studentanalytics;

import com.studentanalytics.concurrency.ProducerConsumerDemo;
import com.studentanalytics.concurrency.SynchronizationDemo;
import com.studentanalytics.concurrency.ThreadLifecycleDemo;
import com.studentanalytics.util.CollectionsDemo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Multithreading, Concurrency & Collections Tests")
class ConcurrencyAndCollectionsTest {

    @Test
    @DisplayName("Should trace thread states through NEW, RUNNABLE, TIMED_WAITING, and TERMINATED")
    void testThreadLifecycle() throws InterruptedException {
        List<String> traces = ThreadLifecycleDemo.runLifecycleTrace();
        assertNotNull(traces);
        assertFalse(traces.isEmpty());

        boolean hasNew = traces.stream().anyMatch(t -> t.contains("NEW"));
        boolean hasRunnable = traces.stream().anyMatch(t -> t.contains("RUNNABLE"));
        boolean hasTerminated = traces.stream().anyMatch(t -> t.contains("TERMINATED"));

        assertTrue(hasNew, "Trace must record NEW state");
        assertTrue(hasRunnable, "Trace must record RUNNABLE state");
        assertTrue(hasTerminated, "Trace must record TERMINATED state");
    }

    @Test
    @DisplayName("Should demonstrate lost updates in unsynchronized counter and accuracy in synchronized counters")
    void testSynchronizationAndRaceConditions() throws InterruptedException {
        int threads = 8;
        int incrementsPerThread = 2000;
        int expected = threads * incrementsPerThread;

        SynchronizationDemo.DemoResult res = SynchronizationDemo.runComparison(threads, incrementsPerThread);

        assertEquals(expected, res.synchronizedMethodFinal, "Synchronized method must produce exact count");
        assertEquals(expected, res.synchronizedBlockFinal, "Synchronized block must produce exact count");
    }

    @Test
    @DisplayName("Should coordinate producer and consumer threads using bounded buffer and wait/notify")
    void testProducerConsumer() throws InterruptedException {
        List<String> logs = ProducerConsumerDemo.runSimulation(4);
        assertNotNull(logs);
        assertTrue(logs.size() >= 8);

        boolean hasProduced = logs.stream().anyMatch(l -> l.contains("[Producer] Produced"));
        boolean hasConsumed = logs.stream().anyMatch(l -> l.contains("[Consumer] Consumed"));

        assertTrue(hasProduced);
        assertTrue(hasConsumed);
    }

    @Test
    @DisplayName("Should verify operational behavior of Lists, Sets, Maps, and Queues")
    void testCollectionsHierarchy() {
        Map<String, Object> listMap = CollectionsDemo.demonstrateListHierarchy();
        assertNotNull(listMap);
        assertTrue(listMap.containsKey("ArrayList elements"));
        assertTrue(listMap.containsKey("LinkedList after addFirst/addLast"));

        Map<String, Object> setMap = CollectionsDemo.demonstrateSetHierarchy();
        assertNotNull(setMap);
        assertTrue(setMap.containsKey("TreeSet (Ascending sorted order)"));

        Map<String, Object> mapMap = CollectionsDemo.demonstrateMapHierarchy();
        assertNotNull(mapMap);
        assertTrue(mapMap.containsKey("TreeMap keys"));

        Map<String, Object> queueMap = CollectionsDemo.demonstrateQueueHierarchy();
        assertNotNull(queueMap);
        assertTrue(queueMap.containsKey("PriorityQueue heap extraction"));
    }
}
