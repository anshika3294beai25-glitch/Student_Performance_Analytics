# Student Performance Analytics Tool

> **A professional desktop educational analytics and grading application built with Java 21 LTS, Java Swing, Java2D, JDBC, and Apache Maven.**

Designed for academic mentors, teachers, and evaluation panels at **Chitkara University Institute of Engineering and Technology**.

---

## Academic Context

- **Course:** Programming in Java (`25CSE0202`)
- **Programme:** Bachelor of Engineering (B.E.), Computer Science & Engineering (Artificial Intelligence and Machine Learning)
- **Semester / Batch:** 3rd Semester / Batch 2025
- **Academic Session:** July – Dec 2026
- **Evaluation Date:** 25 November 2026
- **Course Coordinator:** Dr Ketti Ramachandran Ram Kumar
- **Team Size:** 4 Engineering Students (Collaborative GitHub Workflow)

---

## Key Features

1. **Student Demographics Management:** Add, edit, search, filter, and delete student records with duplicate roll number checks and validation.
2. **Curriculum Subject Management:** Manage subjects with flexible maximum marks (e.g. 100, 75, 50), credit points, and passing thresholds.
3. **Marks Management & Multi-Dimensional Matrix:** Enter marks, record absenteeism without silent zero-corruption, and inspect the complete student-by-subject score matrix.
4. **Analytics & Grading Engine:** Automated calculations for total obtained marks, maximum marks, percentages, letter grades (A+, A, B, C, D, F), GPA on a 10.0 scale, and pass/fail evaluation.
5. **Deterministic Leaderboard Ranking:** Sorts students via Java `Comparator` using a documented 3-tier tie-breaking policy:
   1. Percentage (Descending) $\rightarrow$ 2. Total Marks (Descending) $\rightarrow$ 3. Roll Number (Ascending).
6. **Performance Analytics & Statistics:** Subject standard deviation ($\sigma$), mean, min, max, pass rate, and section comparison.
7. **Student Comparative Analysis:** Direct side-by-side metric and subject-level score comparison between any two students.
8. **Asynchronous Report Generation:** Non-blocking background reports generated via an `ExecutorService` thread pool. Formats individual transcripts, complete class rosters, and subject statistics with printable preview and text file save.
9. **File I/O & CSV Interoperability:** Exception-safe CSV import and export of student demographic records and complete evaluation rosters using `BufferedReader`, `BufferedWriter`, and `StreamTokenizer`.
10. **Dual-Mode Relational Persistence:** Supports both a **zero-configuration embedded persistent local H2 database** and an **external MySQL 8+ server** via unified JDBC DAO interfaces and transaction management.
11. **Interactive Java CHO Viva Laboratory:** A built-in educational laboratory running live demonstrations of all 20 Course Handout experiments (Collections, Multithreading states, Race conditions vs Synchronized blocks, Producer-Consumer `wait()`/`notifyAll()`, Stream API pipelines, and JDBC Metadata).

---

## Technical Stack & Architecture

- **Language:** Java 21 (LTS)
- **GUI Framework:** Java Swing + Java2D (Anti-aliased custom charts and modern navy/blue aesthetic)
- **Build System:** Apache Maven 3.9+ (includes `mvnw` Maven Wrapper)
- **Database:** Embedded H2 Database (Default) & MySQL Connector/J (JDBC PreparedStatement, transactions, commit/rollback)
- **Testing:** JUnit 5 (Jupiter Engine) - **21/21 Tests Passing (100% Success Rate)**
- **Architecture:** Layered Model-View-Controller (MVC) + Data Access Object (DAO) pattern
- **Concurrency:** `ExecutorService`, `ScheduledExecutorService`, `Thread`, `Runnable`, `wait()`, `notifyAll()`, `synchronized`

---

## Quickstart Guide

### 1. Prerequisites
- **Java Development Kit (JDK):** Version 21 or newer (Java 21 LTS through Java 26 supported).
- **Maven:** Bundled via `./mvnw` wrapper. No separate Maven installation required.

### 2. Run Automated Unit Tests
To compile and execute the complete test suite:
```bash
./mvnw test
```
*Executes all 21 test cases verifying database transactions, exception handling, ranking tie-breakers, CSV import/export, and concurrency.*

### 3. Launch the Desktop Application
Run the convenient launch script:
```bash
./run.sh
```

Or build and run the standalone fat JAR:
```bash
./mvnw package -DskipTests
/Library/Java/JavaVirtualMachines/jdk-26.jdk/Contents/Home/bin/java -jar target/student-performance-analytics.jar
```

### 4. Run in Headless / CI Environment
If evaluating in a headless terminal, Docker container, or CI/CD environment where no display server is attached, pass the `--headless` flag:
```bash
./run.sh --headless
```
*Generates the complete class performance report and leaderboard directly to the terminal console.*

---

## Desktop Interface Overview

The interface features a modern navy blue (`#0F172A` / `#1E293B`) sidebar and crisp white surfaces with vibrant blue accents:

1. **Dashboard:** KPI summary cards, Grade Distribution donut chart, Subject Averages bar chart, and Top 5 Leaderboard.
2. **Student Management:** Full CRUD form with roll number validation, real-time search, section filter, and CSV import/export.
3. **Subject Management:** Curriculum course configuration with max marks, passing marks, and credit weights.
4. **Marks Management:** Individual score entry, absenteeism toggle, and multi-dimensional student-subject matrix.
5. **Student Rankings:** Official academic leaderboard with deterministic tie-breaking and section filtering.
6. **Performance Analytics:** In-depth statistical analytics, section percentage charts, and subject standard deviations.
7. **Student Comparison:** Side-by-side comparative analysis of two students with point differentials.
8. **Reports Center:** Monospaced transcript preview, text export, and printable reports generated asynchronously.
9. **Java CHO Lab:** Live interactive demonstrator for university viva examination (Collections, Threads, Synchronization, Streams, JDBC).
10. **Settings & DB:** Persistence mode switcher (Embedded H2 / MySQL), configurable grading scale thresholds, and sample data seeder.

---

## Database Configuration & Dual-Mode Persistence

Configuration is maintained in `src/main/resources/application.properties`:

- **Embedded H2 Mode (Default):**
  ```properties
  db.mode=h2
  h2.url=jdbc:h2:./data/studentanalytics;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=FALSE
  ```
  Requires zero server setup. All data is persisted locally in `./data/studentanalytics.mv.db`.

- **MySQL Server Mode:**
  ```properties
  db.mode=mysql
  mysql.url=jdbc:mysql://localhost:3306/student_analytics_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true
  mysql.user=root
  mysql.password=your_password
  ```
  Switch between modes anytime with one click in the **Settings & DB** view!

---

## 4-Member Team Collaboration & Git Branches

This university project is designed for clean collaboration among 4 engineering students:

| Member | Branch | Domain Ownership |
|:---|:---|:---|
| **Member 1** | `feature/gui` | Presentation Layer, Java Swing MainFrame, Java2D Chart Components, Project Integration. |
| **Member 2** | `feature/database` | Student/Subject/Marks Models, Relational Schema (`schema.sql`), JDBC DAOs, Transactions. |
| **Member 3** | `feature/analytics` | Analytics Engine, Grading Scale, Ranking Comparator with Tie-Breaker, Stream API Pipelines. |
| **Member 4** | `feature/reports` | Report Generator, CSV I/O (`BufferedReader`/`StreamTokenizer`), ExecutorService Concurrency Pool. |

---

## Project Documentation Index

Comprehensive documentation is provided in the `docs/` directory:

- [Project Overview](file:///Users/asiskaur/Downloads/Java_Project/docs/PROJECT_OVERVIEW.md): Detailed educational goals and capabilities.
- [System Architecture](file:///Users/asiskaur/Downloads/Java_Project/docs/ARCHITECTURE.md): Layered design, Mermaid diagrams, and concurrency model.
- [Database Design](file:///Users/asiskaur/Downloads/Java_Project/docs/DATABASE_DESIGN.md): Relational schema, ER diagrams, indexes, and normalization.
- [Java CHO Mapping](file:///Users/asiskaur/Downloads/Java_Project/docs/JAVA_CHO_MAPPING.md): Detailed mapping of all 20 syllabus labs and units to actual code methods.
- [Test Cases](file:///Users/asiskaur/Downloads/Java_Project/docs/TEST_CASES.md): Full specification of the 21 automated JUnit 5 test cases.
- [Viva Questions](file:///Users/asiskaur/Downloads/Java_Project/docs/VIVA_QUESTIONS.md): 35 in-depth technical viva questions and model answers based on the implemented code.
- [Demonstration Script](file:///Users/asiskaur/Downloads/Java_Project/docs/DEMO_SCRIPT.md): Step-by-step presentation script for the 25 November 2026 evaluation.
- [Team Contributions](file:///Users/asiskaur/Downloads/Java_Project/docs/TEAM_CONTRIBUTIONS.md): Role breakdown and package ownership.

---

## License & Academic Integrity

This software is developed strictly for educational evaluation under Course **25CSE0202 (Programming in Java)** at **Chitkara University**. All implementations represent original student engineering work adhering to university academic integrity standards.
