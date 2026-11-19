package com.studentanalytics.util;

import com.studentanalytics.model.Student;

import java.util.*;

/**
 * Educational showcase class demonstrating the complete Java Collections Framework.
 * Maps directly to Course Plan Syllabus Unit II & Lab 1.
 *
 * Demonstrates:
 * - List implementations: ArrayList (fast random access), LinkedList (fast insertion/deletion, Deque).
 * - Set implementations: HashSet (O(1) lookup), LinkedHashSet (predictable insertion order), TreeSet (natural/Comparator sorted order).
 * - Map implementations: HashMap (hash table), LinkedHashMap (insertion order), TreeMap (Red-Black tree sorted order).
 * - Queue / Deque implementations: Queue (FIFO), Deque (double-ended queue), PriorityQueue (heap-based priority ordering).
 * - Traversal: Iterator, ListIterator (bidirectional traversal and in-place modification), for-each loop.
 * - Utilities: Collections.sort(), Collections.binarySearch(), Collections.reverse(), Collections.unmodifiableMap().
 */
public class CollectionsDemo {

    /**
     * Demonstrates ArrayList vs LinkedList performance and operational characteristics.
     */
    public static Map<String, Object> demonstrateListHierarchy() {
        Map<String, Object> results = new LinkedHashMap<>();

        // ArrayList: backed by dynamically resizing array
        List<String> arrayList = new ArrayList<>();
        arrayList.add("Data Structures");
        arrayList.add("Java Programming");
        arrayList.add("Computer Networks");
        results.put("ArrayList elements", new ArrayList<>(arrayList));

        // LinkedList: doubly-linked node list, implements List and Deque
        LinkedList<String> linkedList = new LinkedList<>(arrayList);
        linkedList.addFirst("AI Foundations");
        linkedList.addLast("Discrete Mathematics");
        results.put("LinkedList after addFirst/addLast", new ArrayList<>(linkedList));

        // Traversal using ListIterator (Bidirectional)
        List<String> traversedForward = new ArrayList<>();
        List<String> traversedBackward = new ArrayList<>();
        ListIterator<String> listIterator = linkedList.listIterator();
        while (listIterator.hasNext()) {
            traversedForward.add(listIterator.next());
        }
        while (listIterator.hasPrevious()) {
            traversedBackward.add(listIterator.previous());
        }
        results.put("ListIterator Forward", traversedForward);
        results.put("ListIterator Backward", traversedBackward);

        return results;
    }

    /**
     * Demonstrates Set implementations: HashSet, LinkedHashSet, and TreeSet.
     */
    public static Map<String, Object> demonstrateSetHierarchy() {
        Map<String, Object> results = new LinkedHashMap<>();

        String[] rawCodes = {"CS302", "CS301", "CS305", "CS301", "CS304", "CS302"};

        // HashSet: O(1) time complexity, unordered
        Set<String> hashSet = new HashSet<>(Arrays.asList(rawCodes));
        results.put("HashSet (No duplicates, unordered)", new ArrayList<>(hashSet));

        // LinkedHashSet: maintains insertion order via doubly-linked bucket entries
        Set<String> linkedHashSet = new LinkedHashSet<>(Arrays.asList(rawCodes));
        results.put("LinkedHashSet (Preserves insertion order)", new ArrayList<>(linkedHashSet));

        // TreeSet: NavigableSet backed by TreeMap (Red-Black Tree), strictly sorted
        Set<String> treeSet = new TreeSet<>(Arrays.asList(rawCodes));
        results.put("TreeSet (Ascending sorted order)", new ArrayList<>(treeSet));

        return results;
    }

    /**
     * Demonstrates Map implementations: HashMap, LinkedHashMap, and TreeMap.
     */
    public static Map<String, Object> demonstrateMapHierarchy() {
        Map<String, Object> results = new LinkedHashMap<>();

        // HashMap: hash table, fastest key lookup
        Map<Integer, String> hashMap = new HashMap<>();
        hashMap.put(103, "Section C");
        hashMap.put(101, "Section A");
        hashMap.put(102, "Section B");
        results.put("HashMap keys", new ArrayList<>(hashMap.keySet()));

        // LinkedHashMap: maintains insertion order
        Map<Integer, String> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put(103, "Section C");
        linkedHashMap.put(101, "Section A");
        linkedHashMap.put(102, "Section B");
        results.put("LinkedHashMap keys", new ArrayList<>(linkedHashMap.keySet()));

        // TreeMap: sorted by natural key order
        Map<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(103, "Section C");
        treeMap.put(101, "Section A");
        treeMap.put(102, "Section B");
        results.put("TreeMap keys", new ArrayList<>(treeMap.keySet()));

        return results;
    }

    /**
     * Demonstrates Queue, Deque, and PriorityQueue.
     */
    public static Map<String, Object> demonstrateQueueHierarchy() {
        Map<String, Object> results = new LinkedHashMap<>();

        // Queue (FIFO)
        Queue<String> fifoQueue = new LinkedList<>();
        fifoQueue.offer("Job-1");
        fifoQueue.offer("Job-2");
        fifoQueue.offer("Job-3");
        String firstPolled = fifoQueue.poll();
        results.put("FIFO Queue first polled", firstPolled);

        // Deque (Double-ended queue / Stack emulation)
        Deque<String> deque = new ArrayDeque<>();
        deque.push("Bottom");
        deque.push("Middle");
        deque.push("Top");
        results.put("Deque pop()", deque.pop()); // returns Top

        // PriorityQueue: Min-Heap or Max-Heap based on natural order or Comparator
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        minHeap.addAll(Arrays.asList(85, 42, 99, 12, 73));
        List<Integer> extractedOrder = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            extractedOrder.add(minHeap.poll()); // extracts in ascending order: 12, 42, 73, 85, 99
        }
        results.put("PriorityQueue heap extraction", extractedOrder);

        return results;
    }

    /**
     * Demonstrates Collections utility methods.
     */
    public static Map<String, Object> demonstrateCollectionsUtilities() {
        Map<String, Object> results = new LinkedHashMap<>();

        List<Integer> scores = new ArrayList<>(Arrays.asList(78, 92, 65, 88, 95, 71, 88));

        results.put("Original list", new ArrayList<>(scores));

        // Collections.sort()
        Collections.sort(scores);
        results.put("Collections.sort()", new ArrayList<>(scores));

        // Collections.binarySearch() (Requires sorted list)
        int index = Collections.binarySearch(scores, 88);
        results.put("Collections.binarySearch(88) index", index);

        // Collections.reverse()
        Collections.reverse(scores);
        results.put("Collections.reverse()", new ArrayList<>(scores));

        // Collections.frequency()
        int freq = Collections.frequency(scores, 88);
        results.put("Collections.frequency(88)", freq);

        // Collections.max() and min()
        results.put("Collections.max()", Collections.max(scores));
        results.put("Collections.min()", Collections.min(scores));

        return results;
    }
}
