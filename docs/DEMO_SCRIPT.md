# Student Performance Analytics Tool
## University Project Demonstration & Viva Presentation Script

**Course:** Programming in Java (25CSE0202)  
**Programme:** B.E. Computer Science & Engineering (AI & ML), 3rd Semester  
**Evaluation Date:** 25 November 2026  
**Venue:** Chitkara University Institute of Engineering & Technology

---

### Phase 1: Project Introduction & Architecture Walkthrough (2 Minutes)

1. **Opening Statement:**
   > "Good morning, respected evaluators. We are presenting our semester project: the **Student Performance Analytics Tool**, engineered specifically for Course **25CSE0202 (Programming in Java)**.
   > The application is a fully functional, production-grade Java 21 desktop application built using a clean MVC-style layered architecture, Java Swing with custom anti-aliased Java2D visualizations, relational persistence supporting both Embedded H2 and MySQL via JDBC, and a multi-threaded report processing engine."

2. **Terminal Build & Test Verification:**
   Open terminal and execute:
   ```bash
   ./mvnw test
   ```
   **Talking Point:**  
   > "As demonstrated, all 21 comprehensive JUnit 5 test cases pass cleanly with zero failures and zero errors, verifying database transactions, exception validation, ranking algorithms, CSV file handling, and multi-threading."

3. **Launch the Application:**
   ```bash
   ./run.sh
   ```
   *(Or `/Library/Java/JavaVirtualMachines/jdk-26.jdk/Contents/Home/bin/java -jar target/student-performance-analytics.jar`)*

---

### Phase 2: Live Feature & View Walkthrough (6 Minutes)

#### 1. Dashboard (`📊 Dashboard`)
- **Action:** Observe the initial dashboard screen.
- **Showcase:**
  - Notice the **5 Metric Cards** at the top: *Total Students (18)*, *Total Subjects (5)*, *Class Average (73.8%)*, *Highest Score (93.3%)*, *Class Pass Rate (88.9%)*.
  - Point to the **Grade Distribution Donut Chart** and the **Subject Averages Bar Chart** rendered with custom Java2D anti-aliasing and gradients.
  - Point to the **Active Database Badge** in the top right header: `● Active DB: Embedded H2 Demo Database (Zero-Config)`.

#### 2. Student Management (`👥 Student Management`)
- **Action 1 (Add a Student):**
  - Enter Roll Number: `2410991099`
  - Name: `Gurnoor Singh`
  - Course: `B.E. CSE (AI & ML)`
  - Section: `AIML-A`
  - Email: `gurnoor@chitkara.edu.in`
  - Click **Save / Add**. Notice the instant success confirmation dialog and the new student appearing in the table.
- **Action 2 (Demonstrate Checked Exception):**
  - Click **Save / Add** again with the same Roll Number `2410991099`.
  - Notice the warning dialog: *"A student with roll number '2410991099' already exists in the system."*
  - **Talking Point:** *"This proves our custom checked `DuplicateRollNumberException` propagating from the service layer to the Swing UI."*
- **Action 3 (Search & Filter):**
  - Type `Aarav` in the search box and click **Filter**. Table instantly narrows to Aarav Sharma. Click **Reset**.

#### 3. Subject Management (`📚 Subject Management`)
- **Action:** Select a subject (e.g. `25CSE0204 - Computer Communication Networks`).
- **Showcase:** Explain that maximum marks can differ per course (e.g. Networks is 75 marks, while Java is 100 marks).
- **Test Validation:** Try to set maximum marks to `-10` or passing marks to `120`. Notice the validation dialog catching invalid thresholds before saving.

#### 4. Marks Management & Multi-Dimensional Matrix (`📝 Marks Management`)
- **Action 1 (Record Score):**
  - Select student `Gurnoor Singh` and subject `Programming in Java`.
  - Try entering `105` (exceeding max marks of 100). Click **Save Mark Record**. Notice the `InvalidMarksException` alert!
  - Enter a valid score `88.5` and click **Save Mark Record**.
- **Action 2 (Absenteeism Handling):**
  - Select another subject, check **Student Absent**, and click **Save Mark Record**.
  - **Talking Point:** *"Notice the score text field disables automatically. Absent marks are stored with `is_absent = true` and `score = null`, preventing absent exams from silently becoming zero."*
- **Action 3 (Multi-Dimensional Score Matrix):**
  - Scroll through the bottom table: point out the multi-dimensional student-by-subject marks grid with total scores dynamically updated.

#### 5. Official Student Rankings & Deterministic Tie-Breaker (`🏆 Student Rankings`)
- **Action:** Switch to the Rankings view.
- **Showcase the Tie-Breaker:**
  - Notice Rank #1 (`Aarav Sharma`) and Rank #2 (`Kabir Singh`).
  - Both students have an identical total score of **443.0 / 475.0** and an identical percentage of **93.26%**!
  - **Talking Point:** *"Notice our deterministic 3-tier tie-breaking policy in `RankingComparator.java`. Since percentages and total marks are tied, Aarav Sharma (Roll `2410991001`) deterministically ranks ahead of Kabir Singh (Roll `2410991007`) by alphabetical roll number order. No arbitrary or random ranking occurs!"*

#### 6. Performance Analytics & Statistical Breakdown (`📈 Performance Analytics`)
- **Action:** Switch to the Performance Analytics view.
- **Showcase:**
  - Point to the **Section-Wise Average Percentage** chart (AIML-A: 77.4%, AIML-B: 77.5%, AIML-C: 66.4%).
  - Point to the **Pass/Fail Distribution Chart**.
  - Show the **Subject-Wise Statistical Table** displaying the standard deviation ($\sigma$), average marks, and pass rate per subject.

#### 7. Student Comparative Analysis (`⚖️ Student Comparison`)
- **Action:**
  - Select **Student A:** `Aarav Sharma`
  - Select **Student B:** `Ishaan Verma`
  - Click **Compare Students**.
- **Showcase:**
  - Side-by-side metric comparison cards.
  - Notice the outcome badge: `▲ Aarav Sharma leads by +10.53%`.
  - Look at the subject-by-subject difference table showing exact point differentials and identifying the leading student in each course.

#### 8. Reports Generation Center (`📄 Reports Center`)
- **Action 1 (Individual Report Card):**
  - Select any student and click **Generate Student Report Card**.
  - Watch the non-blocking progress indicator while the background worker thread computes the report.
  - View the formatted transcript in the monospaced viewer.
- **Action 2 (Complete Class Report):**
  - Click **Complete Class Report**. Show the full academic evaluation summary with ASCII grade distribution bar graph.
  - Click **Save Report (.txt)** or demonstrate CSV export.

---

### Phase 3: Live Java CHO Syllabus Laboratory (`☕ Java CHO Lab`) (3 Minutes)

This tab is dedicated to demonstrating the Course Handout experiments directly to the viva examiner:

1. **Button 1 (Collections Framework):**
   - Click **1. Collections Framework**.
   - Show the live console output explaining:
     - `ArrayList` vs `LinkedList` with `ListIterator` bidirectional traversal.
     - `HashSet` (unordered), `LinkedHashSet` (insertion-ordered), and `TreeSet` (sorted).
     - `HashMap`, `LinkedHashMap`, and `TreeMap`.
     - `FIFO Queue`, `Deque`, and `PriorityQueue` min-heap extraction (`12, 42, 73, 85, 99`).
2. **Button 2 (Thread Lifecycle & States):**
   - Click **2. Thread Lifecycle & States**.
   - Show the live state trace transitions: `NEW` $\rightarrow$ `RUNNABLE` $\rightarrow$ `TIMED_WAITING` $\rightarrow$ `TERMINATED`, plus interrupt handling and daemon thread execution.
3. **Button 3 (Race Conditions & Synchronization):**
   - Click **3. Race Conditions & Sync**.
   - Watch the live execution of 10 concurrent threads incrementing 50,000 times:
     - Unsynchronized count loses increments (~43,000).
     - Synchronized method and synchronized block achieve the exact target count of 50,000.
4. **Button 4 (Producer-Consumer Coordination):**
   - Click **4. Producer-Consumer (Wait/Notify)**.
   - Show the bounded buffer output proving producer threads waiting when buffer is full (3 items) and consumer waking it with `notifyAll()`.
5. **Button 5 (Stream API & Lambdas):**
   - Click **5. Stream API & Lambdas**.
   - Show `filter()`, `map()`, `distinct()`, `reduce()`, `Collectors.groupingBy()`, `Collectors.partitioningBy()`, and the performance comparison between a conventional loop and a Stream pipeline.
6. **Buttons 6 & 7 (JDBC Metadata):**
   - Click **6. JDBC DatabaseMetaData** and **7. JDBC ResultSetMetaData**.
   - Show the dynamic inspection of database product name, JDBC driver version, and runtime column types.

---

### Phase 4: Settings & Database Mode Toggle (`⚙️ Settings & DB`) (1 Minute)

1. Show the **Grading Scale Configuration**:
   - Point out that grading boundaries (A+, A, B, C, D, F) are configurable project rules.
2. Show the **Database Persistence Toggle**:
   - Point out that the tool is currently running in local persistent Embedded H2 mode (`./data/studentanalytics`).
   - If a local MySQL server is running, demonstrate connecting to MySQL with a single click.
   - Explain how `DatabaseManager` handles connection switching without modifying any application code.

---

### Phase 5: Concluding Viva Summary
> "In summary, the Student Performance Analytics Tool provides complete coverage of Chitkara University's 25CSE0202 syllabus. It integrates Object-Oriented Design, Collections, Concurrency, JDBC transactions, Streams, Generics, and File I/O into a unified, tested, and production-ready Java application.
> We welcome any questions from the panel."
