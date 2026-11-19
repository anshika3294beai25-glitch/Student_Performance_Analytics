# Student Performance Analytics Tool
## Comprehensive Project Overview

**Academic Institution:** Chitkara University Institute of Engineering and Technology  
**Department:** Department of Computer Science & Engineering  
**Programme:** Bachelor of Engineering (B.E.), Computer Science & Engineering (Artificial Intelligence and Machine Learning)  
**Course Name:** Programming in Java  
**Course Code:** 25CSE0202  
**Semester / Batch:** 3rd Semester / Batch 2025  
**Academic Session:** July – Dec 2026  
**Final Evaluation Date:** 25 November 2026  
**Course Coordinator:** Dr Ketti Ramachandran Ram Kumar  
**Collaborating Team:** 4 University Engineering Students (GitHub Collaboration)

---

### 1. Executive Summary & Problem Definition
In contemporary higher education, continuous assessment tracking, outcome-based grading, and academic mentoring require instructors to process complex multi-subject performance data across multiple cohorts. Traditional classroom spreadsheet practices or fragmented gradebooks are error-prone, lack real-time statistical rigor, and fail to provide immediate analytical feedback on class health, grade boundaries, and student risk identification.

The **Student Performance Analytics Tool** is a professional Java 21 desktop application designed from the ground up for academic educators, department mentors, and evaluation panels. Built upon an MVC-style layered architecture, it pairs an attractive Java Swing desktop interface with relational persistence (supporting both embedded H2 demo mode and enterprise MySQL servers via JDBC), a multi-threaded background reporting engine, and an analytics engine driven by Java Streams, Collections, and Lambdas.

---

### 2. Core Functional Capabilities

1. **Student Records Management:** Full CRUD operations for student demographics (unique student ID, unique roll number, full name, academic program, section, email) with regex validation and duplicate roll number protection.
2. **Curriculum Subject Configuration:** Dynamic addition and management of academic subjects with customized maximum marks (supporting 100-mark, 75-mark, or 50-mark exams), passing marks thresholds, and credit weightages.
3. **Marks Entry & Absenteeism Management:** Accurate scoring per student and subject, with strict input validation preventing negative marks or scores exceeding course maximums. Missing marks and medical leaves/absenteeism are tracked without silent zero conversion.
4. **Multi-Dimensional Score Matrix:** Tabular representation of the entire student body crossed with all enrolled subjects, displaying instantaneous totals and averages.
5. **Analytics & Statistical Engine:** Automatic computation of total obtained marks, maximum possible marks, percentages, GPAs on a 10.0 scale, pass/fail status, and identification of strongest and weakest scoring subjects.
6. **Deterministic Ranking Leaderboard:** Ranks students using Java `Comparator` with a documented 3-tier tie-breaking policy (Percentage $\rightarrow$ Total Marks $\rightarrow$ Roll Number).
7. **Subject-Wise Statistical Deep Dive:** Calculates mean marks, highest and lowest scores, enrolled count, appeared count, standard deviation ($\sigma$), and pass percentages for every subject.
8. **Student Comparative Analysis:** Direct side-by-side evaluation of two students with subject-by-subject differential meters and leading student indicators.
9. **Visual Analytics & Charts:** Custom anti-aliased Java2D charts displaying Grade Distributions (Donut Chart), Subject-Wise Class Averages (Bar Chart), Pass/Fail Distribution, and Section Averages.
10. **Asynchronous Report Generation:** Non-blocking background report rendering powered by an `ExecutorService` thread pool. Generates printable Individual Student Transcripts, Complete Class Performance Reports, Subject Statistics, and Official Leaderboards.
11. **File I/O & CSV Interoperability:** Exception-safe CSV import and export of student demographic registries and complete class evaluation rosters using `BufferedReader`, `BufferedWriter`, and `StreamTokenizer`.
12. **Dual-Mode Persistence Architecture:** Seamlessly switches between a zero-configuration persistent local embedded H2 database and an external MySQL server via unified DAO interfaces and transaction management.
13. **Interactive Java CHO Viva Laboratory:** A built-in educational laboratory running live demonstrations of all 20 Course Handout experiments and syllabus units.

---

### 3. Technical Specifications

| Parameter | Specification |
|:---|:---|
| **Programming Language** | Java 21 (LTS) |
| **GUI Framework** | Java Swing + Java2D (Anti-Aliased Custom Components) |
| **Build & Dependency Management**| Apache Maven 3.9+ |
| **Database Persistence** | Relational JDBC Architecture (Embedded H2 / MySQL 8+) |
| **Testing Framework** | JUnit 5 (Jupiter Engine) |
| **Architecture** | Layered Model-View-Controller (MVC) + DAO Pattern |
| **Concurrency** | ExecutorService, ScheduledExecutorService, Thread, Runnable, Guards |
| **Data Processing** | Java Collections Framework, Lambda Expressions, Stream API |
| **Target Operating Systems** | Cross-platform: macOS (Apple Silicon & Intel), Windows 10/11, Linux |
