# Student Performance Analytics Tool
## 4-Member Team Roles & Collaboration Matrix

**Course:** Programming in Java (25CSE0202)  
**Programme:** B.E. Computer Science & Engineering (AI & ML), 3rd Semester  
**Evaluation Date:** 25 November 2026  
**Institution:** Chitkara University Institute of Engineering & Technology

---

### 1. Team Composition & Module Ownership

| Team Member | Functional Role | Git Feature Branch | Owned Packages & Files | Key Responsibilities |
|:---|:---|:---|:---|:---|
| **Member 1** | **GUI Architect & Project Integration Lead** | `feature/gui` | `com.studentanalytics.ui.*`<br>`com.studentanalytics.ui.components.*`<br>`com.studentanalytics.Main` | • Designed modern navy blue and white Java Swing UI.<br>• Implemented responsive `CardLayout` across all 10 views.<br>• Authored custom anti-aliased Java2D `BarChartComponent` and `PieChartComponent`.<br>• Integrated presentation layer with backend services on the Event Dispatch Thread (EDT). |
| **Member 2** | **Data Architect & Persistence Engineer** | `feature/database` | `com.studentanalytics.model.*` (Entities)<br>`com.studentanalytics.dao.*`<br>`com.studentanalytics.database.*`<br>`schema.sql` | • Designed normalized relational database schema (students, subjects, marks).<br>• Implemented JDBC DAO pattern (`JdbcStudentDao`, `JdbcSubjectDao`, `JdbcMarkDao`).<br>• Developed dual-mode persistence (`DatabaseConfig`) supporting Embedded H2 and MySQL.<br>• Engineered transaction manager with auto-commit disabling and rollback handlers. |
| **Member 3** | **Analytics & Functional Programming Lead** | `feature/analytics` | `com.studentanalytics.service.AnalyticsService`<br>`com.studentanalytics.analytics.RankingComparator`<br>`com.studentanalytics.analytics.StreamAnalytics`<br>`com.studentanalytics.model.GradingScale` | • Engineered core analytics engine for totals, percentages, grades, and GPA.<br>• Implemented `RankingComparator` with deterministic 3-tier tie-breaking.<br>• Authored functional programming and Stream API pipelines (`filter`, `map`, `reduce`, `groupingBy`, `partitioningBy`).<br>• Built student comparison engine and subject standard deviation calculations. |
| **Member 4** | **Reporting, Concurrency & Advanced Java Specialist** | `feature/reports` | `com.studentanalytics.concurrency.*`<br>`com.studentanalytics.report.*`<br>`com.studentanalytics.util.*`<br>`com.studentanalytics.demo.*` | • Designed `ReportWorkerThreadPool` using `ExecutorService` and daemon threads.<br>• Built asynchronous non-blocking report generation and formatted transcript printers.<br>• Implemented exception-safe CSV import and export with `StreamTokenizer` demo.<br>• Engineered educational concurrency demos (`ThreadLifecycleDemo`, `ProducerConsumerDemo`, `SynchronizationDemo`). |

---

### 2. Git Branching Strategy & Recommended Workflow

```
main (Production / Evaluation Ready)
 │
 ├── develop (Integration & Staging)
      │
      ├── feature/gui         (Member 1: Swing desktop interface & Java2D components)
      ├── feature/database    (Member 2: Domain entities, JDBC DAOs, H2 & MySQL)
      ├── feature/analytics   (Member 3: Calculation engine, RankingComparator, Streams)
      └── feature/reports     (Member 4: Concurrency pool, report generator, CSV I/O)
```

#### Branch Workflow Guidelines:
1. **Never commit directly to `main`:** All code originates on feature branches.
2. **Branch Naming:** Always use `feature/<module-name>`.
3. **Pull Request Protocol:** Before merging into `develop` or `main`:
   - Run the automated test suite: `./mvnw test` (must pass 21/21 tests).
   - Verify zero compilation warnings: `./mvnw compile`.
   - Conduct peer review with at least one other team member.
4. **Merge Strategy:** Use non-fast-forward merges (`git merge --no-ff`) to preserve branch provenance in the Git commit graph.

---

### 3. Package Ownership Guidelines

To avoid merge conflicts during concurrent development:
- **UI developers** touch only `com.studentanalytics.ui.*` and invoke service interfaces.
- **Database developers** maintain `com.studentanalytics.dao.*`, `database.*`, and `schema.sql`.
- **Analytics developers** maintain calculations in `com.studentanalytics.analytics.*` and `AnalyticsService.java`.
- **Reporting & Concurrency developers** maintain `com.studentanalytics.report.*` and `com.studentanalytics.concurrency.*`.
- Shared entities in `com.studentanalytics.model.*` are modified only with consensus from all members.
