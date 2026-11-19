# Student Performance Analytics Tool
## System Architecture & Engineering Design

```mermaid
flowchart TD
    subgraph UI_Layer ["Presentation Layer (Java Swing & Java2D)"]
        MF["MainFrame (Responsive Layout & Sidebar)"]
        DP["DashboardPanel (Cards & Charts)"]
        SMP["StudentManagementPanel (CRUD & Table)"]
        SBMP["SubjectManagementPanel (Curriculum)"]
        MMP["MarksManagementPanel (Score Matrix)"]
        SRP["StudentRankingsPanel (Leaderboard)"]
        PAP["PerformanceAnalyticsPanel (Stats)"]
        SCP["StudentComparisonPanel (Side-by-Side)"]
        RP["ReportsPanel (Print Preview & Export)"]
        JCDP["JavaConceptsDemoPanel (Viva Lab)"]
        SP["SettingsPanel (DB Mode & Scale)"]
    end

    subgraph Service_Layer ["Business Logic & Analytics Services"]
        SS["StudentService (Demographics & Uniqueness)"]
        SBS["SubjectService (Curriculum & Passing Thresholds)"]
        MS["MarksService (Entry, Absenteeism, Validation)"]
        AS["AnalyticsService (Totals, Percentages, Grades, GPA)"]
        RS["ReportService (Asynchronous Background Dispatch)"]
    end

    subgraph Concurrency_Layer ["Concurrency & Thread Management"]
        TP["ReportWorkerThreadPool (Fixed Thread Pool)"]
        EDT["Swing Event Dispatch Thread (UI Safety)"]
    end

    subgraph Domain_Layer ["Domain Models & Analytics Engine"]
        M_STU["Student"]
        M_SUB["Subject"]
        M_MRK["Mark"]
        M_PRF["StudentPerformance"]
        M_SST["SubjectStatistics"]
        M_CAS["ClassAnalyticsSummary"]
        M_GRD["GradingScale"]
        RC["RankingComparator (3-Tier Tie Breaker)"]
        SA["StreamAnalytics (Pipelines & Collectors)"]
    end

    subgraph DAO_Layer ["Persistence & Data Access Layer"]
        GDAO["GenericDao<T, ID> (Bounded Generics)"]
        SDAO["JdbcStudentDao (PreparedStatement)"]
        SUBDAO["JdbcSubjectDao (Parameterized SQL)"]
        MDAO["JdbcMarkDao (Batch Upsert & Matrix)"]
    end

    subgraph DB_Layer ["Database Management & Relational Storage"]
        DM["DatabaseManager (Transactions & Connection Factory)"]
        DC["DatabaseConfig (H2 Demo / MySQL Dynamic Switch)"]
        H2[("Embedded H2 DB (Local Persistent)")]
        MYSQL[("External MySQL 8+ Server")]
    end

    MF --> DP & SMP & SBMP & MMP & SRP & PAP & SCP & RP & JCDP & SP

    DP & SMP & SBMP & MMP & SRP & PAP & SCP & RP --> SS & SBS & MS & AS & RS

    RS --> TP
    TP -.->|SwingUtilities.invokeLater| EDT

    SS & SBS & MS & AS --> Domain_Layer
    SS & SBS & MS --> SDAO & SUBDAO & MDAO

    SDAO & SUBDAO & MDAO --> GDAO
    SDAO & SUBDAO & MDAO --> DM
    DM --> DC
    DC --> H2
    DC --> MYSQL
```

---

### 1. Layered Architecture Overview
The application is structured using a clean, layered Model-View-Controller (MVC) pattern combined with the Data Access Object (DAO) pattern to maintain separation of concerns:

1. **Presentation Layer (`com.studentanalytics.ui`):**
   - Pure Java Swing desktop interface adhering to a modern navy blue, white, and blue theme.
   - Decoupled from database and calculations: event listeners invoke service methods and receive domain models or immutable data projections.
   - Dynamic view switching via `CardLayout` across 10 modular views.
   - Custom Java2D components (`BarChartComponent`, `PieChartComponent`) providing lightweight, high-performance visualizations without external web engines.

2. **Service & Controller Layer (`com.studentanalytics.service`):**
   - Coordinates business workflows, cross-entity validations, and transaction boundaries.
   - `AnalyticsService` executes all grading, GPA, statistical aggregates, and student comparisons outside the GUI event thread.
   - `ReportService` dispatches heavy report generation and CSV file creation tasks to a dedicated worker thread pool.

3. **Concurrency & Threading Model (`com.studentanalytics.concurrency`):**
   - Strict separation between the Event Dispatch Thread (EDT) and background worker threads.
   - `ReportWorkerThreadPool` manages a fixed thread pool of daemon workers created using a custom `ThreadFactory`.
   - Results are marshaled back onto the EDT using `SwingUtilities.invokeLater()`, guaranteeing UI responsiveness and thread safety.

4. **Domain & Analytics Layer (`com.studentanalytics.model`, `com.studentanalytics.analytics`):**
   - Encapsulated business entities: `Student`, `Subject`, `Mark`, `GradingScale`.
   - Aggregate analytical models: `StudentPerformance`, `SubjectStatistics`, `ClassAnalyticsSummary`.
   - Sorting and ranking logic: `RankingComparator` implementing deterministic multi-tiered tie-breaking.
   - Functional data transformation: `StreamAnalytics` utilizing intermediate operations (`filter`, `map`, `sorted`, `distinct`, `limit`, `skip`) and terminal collectors (`groupingBy`, `partitioningBy`, `summarizingDouble`, `joining`).

5. **Persistence & Data Access Layer (`com.studentanalytics.dao`, `com.studentanalytics.database`):**
   - `GenericDao<T, ID>` establishes type-safe generic CRUD contracts.
   - Specialized JDBC DAOs (`JdbcStudentDao`, `JdbcSubjectDao`, `JdbcMarkDao`) execute parameterized SQL using `PreparedStatement` to eliminate SQL injection vulnerabilities.
   - `DatabaseManager` acts as the connection factory, schema runner, and transaction controller, providing atomic `commit` and `rollback` capabilities.
   - `DatabaseConfig` enables transparent switching between local embedded H2 storage and an external MySQL instance.

---

### 2. Package Organization

```
com.studentanalytics
│
├── Main.java                          # Bootstrap & application entry point
│
├── model/                             # Domain entities & data models
│   ├── Student.java                   # Encapsulated student demographic entity
│   ├── Subject.java                   # Curriculum subject with max/passing marks
│   ├── Mark.java                      # Subject mark, score wrapper, absenteeism
│   ├── GradingScale.java              # Configurable project grading boundaries
│   ├── StudentPerformance.java        # Comprehensive calculated academic performance
│   ├── SubjectStatistics.java         # Subject-level mean, min, max, std dev
│   └── ClassAnalyticsSummary.java      # Class-wide aggregates & distributions
│
├── dao/                               # Data Access Object pattern
│   ├── GenericDao.java                # Generic repository interface with bounded types
│   ├── StudentDao.java                # Specialized student query contracts
│   ├── SubjectDao.java                # Subject query contracts
│   ├── MarkDao.java                   # Marks query & matrix contracts
│   ├── JdbcStudentDao.java            # JDBC PreparedStatement implementation for students
│   ├── JdbcSubjectDao.java            # JDBC implementation for subjects
│   └── JdbcMarkDao.java               # JDBC batch upsert & matrix mapping for marks
│
├── database/                          # Relational persistence & connection management
│   ├── DatabaseConfig.java            # Properties loader & mode switcher (H2/MySQL)
│   └── DatabaseManager.java           # Connection factory, schema init & transactions
│
├── service/                           # Business logic & application workflows
│   ├── StudentService.java            # Student registration & uniqueness validation
│   ├── SubjectService.java            # Subject management
│   ├── MarksService.java              # Marks recording & range validation
│   ├── AnalyticsService.java          # Aggregates, rankings, stats & student comparisons
│   └── ReportService.java             # Asynchronous background report dispatching
│
├── analytics/                         # Sorting, comparison & functional stream logic
│   ├── RankingComparator.java         # Deterministic 3-tier tie-breaking comparator
│   └── StreamAnalytics.java           # Demonstration of Stream API operations & collectors
│
├── report/                            # Printable transcripts & CSV handling
│   ├── ReportGenerator.java           # Formatted monospace transcripts & tables
│   ├── CsvExporter.java               # Exception-safe CSV export (BufferedWriter)
│   └── CsvImporter.java               # CSV import (BufferedReader) & StreamTokenizer
│
├── concurrency/                       # Thread management & educational demonstrations
│   ├── ReportWorkerThreadPool.java    # Managed ExecutorService & ScheduledExecutor
│   ├── ThreadLifecycleDemo.java       # State observation (NEW, RUNNABLE, etc.)
│   ├── ProducerConsumerDemo.java      # Guarded blocks using wait() and notifyAll()
│   └── SynchronizationDemo.java       # Race condition & synchronization comparisons
│
├── util/                              # Utilities & collection showcases
│   ├── ValidationUtil.java            # Regex validation & thread-safe StringBuffer
│   └── CollectionsDemo.java           # Complete Java Collections Framework laboratory
│
├── demo/                              # Realistic seed datasets
│   └── SampleDataGenerator.java       # Populates Chitkara University sample cohort
│
└── ui/                                # Presentation layer & desktop GUI
    ├── MainFrame.java                 # Main window, navigation sidebar, card manager
    ├── DashboardPanel.java            # Analytical summary cards, top 5, charts
    ├── StudentManagementPanel.java    # Student CRUD form, search & table
    ├── SubjectManagementPanel.java    # Subject CRUD form & table
    ├── MarksManagementPanel.java      # Score entry & multi-dimensional matrix
    ├── StudentRankingsPanel.java      # Official leaderboard with rank badges
    ├── PerformanceAnalyticsPanel.java # In-depth statistical analysis & section avgs
    ├── StudentComparisonPanel.java    # Side-by-side student comparison
    ├── ReportsPanel.java              # Document generator with print & export
    ├── JavaConceptsDemoPanel.java     # Live interactive Java viva demonstration tab
    ├── SettingsPanel.java             # Database mode toggle, grading scale config
    └── components/                    # Reusable visual components
        ├── UITheme.java               # Palette constants, typography & anti-aliasing
        ├── CardPanel.java             # Modern rounded surface container
        ├── ModernButton.java          # Styled button with hover/pressed states
        ├── ModernTable.java           # Styled JTable with custom renderers
        ├── BarChartComponent.java     # Custom Java2D anti-aliased bar chart
        └── PieChartComponent.java     # Custom Java2D anti-aliased donut/pie chart
```
