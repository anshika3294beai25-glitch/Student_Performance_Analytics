# Chitkara University - 25CSE0202: Programming in Java
## 35 Comprehensive Viva Examination Questions & Model Answers

**Subject:** Programming in Java (Course Code: 25CSE0202)  
**Programme:** B.E. Computer Science & Engineering (AI & ML), 3rd Semester  
**Evaluation Date:** 25 November 2026  
**Project:** Student Performance Analytics Tool

---

### Section 1: Object-Oriented Programming (OOP) & Core Foundations

#### Q1: How does your application implement encapsulation, and why is validation done inside setters?
**Answer:**  
In classes like `Student`, `Subject`, and `Mark`, all fields are declared `private`. Access is provided exclusively via getters and setters. For example, in `Subject.java`, `setMaxMarks(double maxMarks)` verifies that `maxMarks > 0`. If a user attempts to set zero or a negative maximum mark, it throws an `IllegalArgumentException`. Similarly, `setPassingMarks()` verifies that passing marks are non-negative and do not exceed `maxMarks`. This preserves class invariants and prevents corrupted data from entering the domain layer.

#### Q2: What is the purpose of constructor chaining using `this()`, and where did you use it?
**Answer:**  
Constructor chaining delegates object initialization from one overloaded constructor to another within the same class, avoiding duplicated initialization logic. In `Student.java`:
```java
public Student(String rollNumber, String name, String course, String section, String email) {
    this(0, rollNumber, name, course, section, email);
}
```
Here, the 5-parameter constructor delegates to the 6-parameter constructor by passing `0` as the initial `studentId` before it is assigned an auto-incremented primary key by the database.

#### Q3: Why did you override `equals()` and `hashCode()` in `Student.java`, and what contract must they satisfy?
**Answer:**  
By default, `Object.equals()` tests for reference identity (`==`). In `Student.java`, business equality is based on unique `rollNumber`. Overriding `equals()` ensures two distinct `Student` instances with the same roll number evaluate as equal. The contract requires that if `a.equals(b)` is `true`, then `a.hashCode()` must equal `b.hashCode()`. In `Student.java`, `hashCode()` computes `Objects.hash(rollNumber.toUpperCase())`. This is vital for `HashSet` and `HashMap` to prevent duplicate student keys.

#### Q4: Why are strings immutable in Java, and when should `StringBuilder` vs `StringBuffer` be preferred?
**Answer:**  
Strings are immutable for security, thread safety, caching in the String Constant Pool, and hash code caching. In our project:
- `StringBuilder` is used in `ReportGenerator.java` for high-performance single-threaded string concatenation when formatting transcripts and class tables.
- `StringBuffer` is demonstrated in `ValidationUtil.formatAuditLog()` where synchronized, thread-safe string mutation is required in concurrent logging environments.

#### Q5: Explain the difference between method overloading and method overriding in your project.
**Answer:**  
- **Overloading (Compile-time Polymorphism):** In `StudentService.java`, multiple `searchStudents()` methods provide flexible signatures (e.g. searching by keyword vs filtering by section), sharing the same name but differing in parameters.
- **Overriding (Runtime Polymorphism):** In `RankingComparator.java`, `compare(StudentPerformance, StudentPerformance)` overrides the method from the `java.util.Comparator` interface. Also, `Student.java` overrides `Comparable.compareTo()`, `Object.equals()`, and `Object.toString()`.

---

### Section 2: Exception Handling

#### Q6: What is the difference between checked and unchecked exceptions, and how are they used in your project?
**Answer:**  
- **Checked Exceptions (extend `Exception`):** Represent recoverable business errors that must be declared in the method signature (`throws`) or handled in a `try-catch` block. We created `StudentAnalyticsException`, `DuplicateRollNumberException`, and `InvalidMarksException`. For example, `StudentService.addStudent()` declares `throws DuplicateRollNumberException`, forcing caller UI code to show a meaningful warning dialog.
- **Unchecked Exceptions (extend `RuntimeException`):** Represent programmatic errors or unrecoverable conditions. We created `StudentNotFoundException`, `SubjectNotFoundException`, and `DatabaseOperationException`.

#### Q7: How does your application utilize `try-with-resources`?
**Answer:**  
In all JDBC DAO classes (such as `JdbcStudentDao.java`), `try-with-resources` is used with classes implementing `java.lang.AutoCloseable`:
```java
try (Connection conn = dbManager.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    ...
}
```
Regardless of whether queries succeed or throw an exception, Java automatically closes the `ResultSet`, `PreparedStatement`, and `Connection` in reverse order of declaration, completely preventing connection pool exhaustion and memory leaks.

#### Q8: What is exception translation or wrapping, and why did you wrap `SQLException` into `DatabaseOperationException`?
**Answer:**  
`SQLException` is a low-level, checked JDBC-specific exception. If DAOs expose `SQLException`, the service and GUI layers become coupled to JDBC technology. In our application, JDBC DAOs catch `SQLException` and throw our custom unchecked `DatabaseOperationException`, capturing the SQL error message, `SQLState`, and vendor error code while decoupling upper layers from persistence mechanics.

---

### Section 3: Java Collections Framework

#### Q9: Why did you use `ArrayList` in `JdbcStudentDao.findAll()` rather than `LinkedList`?
**Answer:**  
`ArrayList` is backed by a contiguous array in memory, providing $O(1)$ constant-time random access by index via `get(index)`, which is heavily utilized by Swing's `JTable` / `TableModel.getValueAt(row, col)`. `LinkedList` requires $O(n)$ traversal through node pointers to reach an index and incurs higher memory overhead due to bidirectional node references.

#### Q10: How does `LinkedHashMap` differ from `HashMap` and `TreeMap`, and where did you use each?
**Answer:**  
- `HashMap`: Uses a hash table with buckets. Fast $O(1)$ operations, but ordering of keys is not guaranteed. Used in `JdbcMarkDao.findAllMarksMatrix()` for fast student-subject score lookups.
- `LinkedHashMap`: Maintains a doubly-linked list through bucket entries to preserve insertion order. Used in `StudentPerformance.marksMap` so subjects appear in the exact order curriculum was configured.
- `TreeMap`: Backed by a Red-Black tree, sorting entries by natural key order or a custom Comparator in $O(\log n)$ time. Used in `ClassAnalyticsSummary.sectionAverages` to ensure sections appear sorted (AIML-A, AIML-B, AIML-C).

#### Q11: Explain your deterministic 3-tier tie-breaking policy in `RankingComparator`.
**Answer:**  
When ranking academic students, ties frequently occur. In `RankingComparator.java`:
1. **Primary Sort:** Percentage in descending order (`Double.compare(p2.getPercentage(), p1.getPercentage())`).
2. **Secondary Tie-Breaker:** If percentages are identical, total obtained marks are compared in descending order.
3. **Tertiary Tie-Breaker:** If total marks are also identical, the student's unique roll number is compared in natural ascending alphanumeric order (`roll1.compareToIgnoreCase(roll2)`).  
This guarantees a deterministic, repeatable leaderboard without random ordering.

#### Q12: What is the difference between `Comparable` and `Comparator`?
**Answer:**  
- `Comparable<T>`: Defines natural single-attribute ordering implemented inside the model class itself via `compareTo()`. In our project, `Student` implements `Comparable<Student>` to sort naturally by roll number.
- `Comparator<T>`: External class defining customized, multiple, or alternate sorting strategies via `compare(T o1, T o2)`. In our project, `RankingComparator` implements `Comparator<StudentPerformance>` for academic leaderboard rankings without altering the `Student` entity.

#### Q13: What is the purpose of `ListIterator` compared to a standard `Iterator`?
**Answer:**  
A standard `Iterator` allows only forward, single-direction traversal through collections. A `ListIterator` is specific to `List` implementations and provides bidirectional traversal (`hasNext()`, `hasPrevious()`, `next()`, `previous()`), index inspection (`nextIndex()`, `previousIndex()`), and in-place element modification (`set()`, `add()`). We demonstrated this in `CollectionsDemo.demonstrateListHierarchy()`.

---

### Section 4: Multithreading & Concurrency

#### Q14: How does your application prevent Swing UI freezing during long calculations and report generation?
**Answer:**  
Java Swing is single-threaded; all UI rendering and user interactions occur on the Event Dispatch Thread (EDT). If long computations (like generating a complete class report or writing CSV files) run on the EDT, the window stops responding. We created `ReportWorkerThreadPool.java` with an `ExecutorService`. In `ReportService.java`, report tasks are submitted to worker threads, and upon completion, `SwingUtilities.invokeLater()` delivers the generated report safely back onto the EDT.

#### Q15: Explain the Thread Lifecycle and the states observed in `ThreadLifecycleDemo`.
**Answer:**  
In Java, a thread can exist in one of six states (`Thread.State` enum):
1. `NEW`: Thread created (`new WorkerThread()`) but not yet started.
2. `RUNNABLE`: Executing in the JVM after `start()`.
3. `BLOCKED`: Waiting to acquire a monitor lock.
4. `TIMED_WAITING`: Sleeping or waiting with a timeout (`Thread.sleep(200)`).
5. `WAITING`: Waiting indefinitely for another thread to notify (`wait()`, `join()`).
6. `TERMINATED`: The `run()` method has completed or thrown an unhandled exception.

#### Q16: What is a Race Condition, and how did you demonstrate it in `SynchronizationDemo`?
**Answer:**  
A race condition occurs when multiple threads concurrently read, update, and write shared mutable state without proper mutual exclusion, causing lost updates. In `SynchronizationDemo.java`, 10 threads each increment a shared counter 5,000 times (expected: 50,000). In the unsynchronized version, `count++` (which is a 3-step bytecode operation: read, add, write) experiences interleaved thread execution, finishing with an inconsistent count (e.g., ~43,000). In the `synchronized` method and `synchronized` block versions, mutual exclusion guarantees the exact count of 50,000.

#### Q17: What is the difference between a `synchronized` method and a `synchronized` block?
**Answer:**  
A `synchronized` method locks the entire method on the `this` instance (or on the Class object if static). A `synchronized` block locks only the critical section of code using a specific monitor lock object (`synchronized (lock) { count++; }`), allowing non-critical preparation work outside the block to execute concurrently, improving throughput.

#### Q18: Explain the Producer-Consumer pattern and how `wait()` and `notifyAll()` were implemented.
**Answer:**  
In `ProducerConsumerDemo.java`, a bounded buffer (`BoundedBuffer<T>`) holds a fixed capacity of 3 items:
- The producer thread checks if the buffer is full in a `while (queue.size() == capacity)` loop. If full, it calls `wait()`, releasing the monitor lock and suspending until space becomes available.
- When an item is added, it calls `notifyAll()` to awaken waiting consumer threads.
- The consumer checks if the queue is empty in a `while (queue.isEmpty())` loop, calling `wait()` if empty, and `notifyAll()` after consuming an item.
- The `while` loop is mandatory instead of `if` to guard against spurious wakeups.

#### Q19: What is a Daemon Thread, and why are workers in `ReportWorkerThreadPool` marked as daemon?
**Answer:**  
The JVM keeps running as long as at least one user (non-daemon) thread is alive. A daemon thread is a background service thread that does not prevent JVM shutdown. In `ReportWorkerThreadPool.java`, we configure worker threads with `t.setDaemon(true)` so that when the teacher closes the Swing application window, the JVM exits cleanly without hanging on background pool threads.

---

### Section 5: JDBC & Database Architecture

#### Q20: Explain the JDBC architecture and the role of `DriverManager`, `Connection`, `Statement`, and `PreparedStatement`.
**Answer:**  
- `DriverManager`: Manages the list of database drivers and establishes connections based on a JDBC URL.
- `Connection`: Represents an active session with a specific database.
- `Statement`: Used for general SQL statements without parameters; vulnerable to SQL injection if concatenated.
- `PreparedStatement`: Pre-compiles SQL templates with `?` parameter placeholders. Values are bound using typed setters (`setInt`, `setString`, `setDouble`). It provides security against SQL injection, handles proper type conversion, and allows query execution plan caching.

#### Q21: How does your application support both Embedded H2 and MySQL with the same codebase?
**Answer:**  
Our architecture uses the DAO pattern. Both `JdbcStudentDao`, `JdbcSubjectDao`, and `JdbcMarkDao` interact only through ANSI-compliant SQL queries via `DatabaseManager`. In `DatabaseConfig.java`, toggling the mode simply switches the JDBC Driver and Connection URL (from `org.h2.Driver` with `jdbc:h2:./data/studentanalytics` to `com.mysql.cj.jdbc.Driver` with `jdbc:mysql://localhost:3306/...`). The DAOs, services, and UI remain 100% identical.

#### Q22: What are database transactions, and how did you implement atomic multi-step rollback?
**Answer:**  
A transaction groups multiple SQL operations into a single atomic unit satisfying ACID properties. In `DatabaseManager.executeInTransaction()`:
1. `conn.setAutoCommit(false)` disables automatic statement commits.
2. The transactional operations execute.
3. If all succeed, `conn.commit()` commits the changes permanently.
4. If any `SQLException` is thrown, `conn.rollback()` restores the database to its pre-transaction state, preventing partial data corruption.
5. In the `finally` block, `conn.setAutoCommit(true)` and `conn.close()` guarantee clean resource teardown.

#### Q23: What information is retrieved from `DatabaseMetaData` vs `ResultSetMetaData`?
**Answer:**  
- `DatabaseMetaData` (demonstrated in `DatabaseManager.getDatabaseMetaDataDetails()`): Provides metadata about the database server itself (product name, product version, driver name, driver version, supported SQL features, and catalog table list).
- `ResultSetMetaData` (demonstrated in `DatabaseManager.inspectQueryMetaData()`): Provides metadata about a specific query result set (column count, column names, column labels, data types, nullability, and display sizes).

---

### Section 6: Functional Programming & Stream API

#### Q24: What are Functional Interfaces and Lambda Expressions in Java?
**Answer:**  
A Functional Interface is an interface containing exactly one abstract method (annotated with `@FunctionalInterface`). A Lambda Expression provides a concise, anonymous implementation of that abstract method. Examples in our project:
- `Predicate<StudentPerformance>`: Tests a condition (`p -> p.isPassed()`).
- `Function<Student, String>`: Transforms data (`Student::getName`).
- `Consumer<String>`: Accepts data and performs an action (`reportText -> txtPreview.setText(reportText)`).
- `Supplier<String>`: Supplies a fallback default value without taking arguments.

#### Q25: How do intermediate operations differ from terminal operations in the Stream API?
**Answer:**  
- **Intermediate Operations:** Are lazy; they do not execute until a terminal operation is invoked. They return a new `Stream` allowing method chaining (`filter()`, `map()`, `sorted()`, `distinct()`, `limit()`, `skip()`).
- **Terminal Operations:** Trigger the pipeline execution and produce a final non-stream result or side-effect (`count()`, `collect()`, `reduce()`, `forEach()`, `findFirst()`, `anyMatch()`).

#### Q26: Explain how `Collectors.groupingBy()` and `Collectors.partitioningBy()` were used.
**Answer:**  
In `AnalyticsService` and `StreamAnalytics`:
- `Collectors.groupingBy(StudentPerformance::getGrade, Collectors.counting())`: Groups students by their calculated letter grade (A+, A, B, C, D, F) and counts how many students fall into each category for the Grade Distribution chart.
- `Collectors.partitioningBy(StudentPerformance::isPassed)`: Splits students into two partitions: a `Boolean` map where `true` maps to passed students and `false` maps to failed students for pass rate analysis.

#### Q27: How does `reduce()` work, and where did you use it?
**Answer:**  
`reduce()` combines stream elements into a single aggregate value using an initial identity and an associative accumulator function. In `StreamAnalytics.calculateTotalMarksUsingReduce()`:
```java
return list.stream()
    .map(StudentPerformance::getTotalObtainedMarks)
    .reduce(0.0, Double::sum);
```
Here, `0.0` is the identity, and `Double::sum` accumulates the sum of marks obtained across all students.

---

### Section 7: Generics & File Handling

#### Q28: How does your project demonstrate Generics and Bounded Types?
**Answer:**  
In `com.studentanalytics.dao.GenericDao<T, ID>`:
- The interface uses type parameters `T` (the entity type) and `ID` (the primary key type).
- A generic method demonstrates bounded types:
  ```java
  <S extends T> List<S> saveAll(Iterable<S> entities);
  ```
  This restricts the method to accept collections of `T` or any subclass `S` of `T`, ensuring compile-time type safety without unsafe type casting.

#### Q29: What is the difference between Byte Streams and Character Streams?
**Answer:**  
- **Byte Streams (`InputStream`, `OutputStream`):** Process raw 8-bit binary data (images, compiled classes, raw binary blobs).
- **Character Streams (`Reader`, `Writer`):** Process 16-bit Unicode text, handling character encodings automatically. In `CsvExporter` and `CsvImporter`, we used `BufferedReader`, `BufferedWriter`, `FileReader`, and `FileWriter` with `StandardCharsets.UTF_8` to ensure correct international text encoding across operating systems.

#### Q30: What is `StreamTokenizer`, and how does it parse input?
**Answer:**  
`StreamTokenizer` takes an input character stream and parses it into distinct tokens (words, numbers, quotes, and whitespace/EOLs). In `CsvImporter.tokenizeFile()`, it inspects `tokenizer.ttype` to identify `TT_WORD` (e.g. roll numbers or student names), `TT_NUMBER` (e.g. numeric marks), and `TT_EOL` (line endings), demonstrating tokenized stream parsing from Syllabus Unit V.

---

### Section 8: Software Architecture & Project Integration

#### Q31: How does your application adhere to the MVC (Model-View-Controller) pattern?
**Answer:**  
- **Model:** Classes in `com.studentanalytics.model` (`Student`, `Subject`, `Mark`, `StudentPerformance`, `ClassAnalyticsSummary`) represent domain entities and calculations.
- **View:** Classes in `com.studentanalytics.ui` (`MainFrame`, `DashboardPanel`, `ModernTable`, `BarChartComponent`) render the graphical interface and receive user input.
- **Controller / Service:** Classes in `com.studentanalytics.service` (`StudentService`, `MarksService`, `AnalyticsService`, `ReportService`) encapsulate business rules, data validation, and database orchestration, keeping calculations completely out of UI event listeners.

#### Q32: How did you implement custom charts without heavy third-party web frameworks?
**Answer:**  
We designed custom Java2D components `BarChartComponent` and `PieChartComponent` extending Swing's `JComponent`. In their `paintComponent(Graphics g)` methods, we cast `Graphics` to `Graphics2D`, enable anti-aliasing via `RenderingHints`, compute geometric bar and arc angles dynamically based on actual student dataset numbers, and draw crisp gradients using `GradientPaint` and rounded geometries with `RoundRectangle2D`.

#### Q33: How does the application handle absent students and missing marks?
**Answer:**  
In `Mark.java`, `Double score` is an object wrapper rather than a primitive `double`. If a student is absent, `isAbsent` is set to `true`, and `score` remains `null`. In `AnalyticsService`, absent marks are clearly distinguished from pending or zero marks: an absent student is treated as having failed that specific examination, and missing marks are not silently converted to zero.

#### Q34: What is the Git workflow and branch distribution across your 4-member team?
**Answer:**  
The repository follows a clean Git feature branch workflow:
- **Member 1 (Branch: `feature/gui`):** Owned Swing UI, navigation, custom Java2D charts, and system integration.
- **Member 2 (Branch: `feature/database`):** Owned Student models, SQL schema, JDBC DAOs, and database connectivity.
- **Member 3 (Branch: `feature/analytics`):** Owned the Analytics engine, ranking comparator, Stream API analytics, and grading scale.
- **Member 4 (Branch: `feature/reports`):** Owned Report generation, CSV import/export, thread pools, and concurrency showcases.

#### Q35: If the external MySQL server is offline or unreachable, what happens?
**Answer:**  
The application defaults to persistent local Embedded H2 Demo mode (`./data/studentanalytics`), which runs self-contained without needing any external server. In the Settings view, if a user attempts to connect to an unreachable MySQL server, `DatabaseManager.switchMode()` safely catches the connection failure, rolls back to H2 mode, and alerts the user with an informative error dialog without crashing the application.
