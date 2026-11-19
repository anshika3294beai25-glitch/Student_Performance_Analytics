# Student Performance Analytics Tool
## 4-Member Team Roles & Collaboration Matrix

**Course:** Programming in Java (25CSE0202)  
**Programme:** B.E. Computer Science & Engineering (AI & ML), 3rd Semester  
**Evaluation Date:** 25 November 2026  
**Institution:** Chitkara University Institute of Engineering & Technology

---

### Team Composition & Module Ownership

| Team Member | Functional Role | Git Feature Branch | Owned Packages & Files | Key Responsibilities |
|:---|:---|:---|:---|:---|
| **Member 1** | **GUI Architect & Project Integration Lead** | `feature/gui` | `com.studentanalytics.ui.*`<br>`com.studentanalytics.ui.components.*`<br>`com.studentanalytics.Main` | • Designed modern navy blue and white Java Swing UI.<br>• Implemented responsive `CardLayout` across all 10 views.<br>• Authored custom anti-aliased Java2D `BarChartComponent` and `PieChartComponent`.<br>• Integrated presentation layer with backend services on the Event Dispatch Thread (EDT). |
| **Member 2** | **Data Architect & Persistence Engineer** | `feature/database` | `com.studentanalytics.model.*` (Entities)<br>`com.studentanalytics.dao.*`<br>`com.studentanalytics.database.*`<br>`schema.sql` | • Designed normalized relational database schema (students, subjects, marks).<br>• Implemented JDBC DAO pattern (`JdbcStudentDao`, `JdbcSubjectDao`, `JdbcMarkDao`).<br>• Developed dual-mode persistence (`DatabaseConfig`) supporting Embedded H2 and MySQL.<br>• Engineered transaction manager with auto-commit disabling and rollback handlers. |
| **Member 3** | **Analytics & Functional Programming Lead** | `feature/analytics` | `com.studentanalytics.service.AnalyticsService`<br>`com.studentanalytics.analytics.RankingComparator`<br>`com.studentanalytics.analytics.StreamAnalytics`<br>`com.studentanalytics.model.GradingScale` | • Engineered core analytics engine for totals, percentages, grades, and GPA.<br>• Implemented `RankingComparator` with deterministic 3-tier tie-breaking.<br>• Authored functional programming and Stream API pipelines (`filter`, `map`, `reduce`, `groupingBy`, `partitioningBy`).<br>• Built student comparison engine and subject standard deviation calculations. |
| **Member 4** | **Reporting, Concurrency & Advanced Java Specialist** | `feature/reports` | `com.studentanalytics.concurrency.*`<br>`com.studentanalytics.report.*`<br>`com.studentanalytics.util.*`<br>`com.studentanalytics.demo.*` | • Designed `ReportWorkerThreadPool` using `ExecutorService` and daemon threads.<br>• Built asynchronous non-blocking report generation and formatted transcript printers.<br>• Implemented exception-safe CSV import and export with `StreamTokenizer` demo.<br>• Engineered educational concurrency demos (`ThreadLifecycleDemo`, `ProducerConsumerDemo`, `SynchronizationDemo`). |

---

### Suggested Git Branches

```bash
# Branch creation recommendations:
git checkout -b feature/gui
git checkout -b feature/database
git checkout -b feature/analytics
git checkout -b feature/reports
```
