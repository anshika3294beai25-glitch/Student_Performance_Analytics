# Contributing Guidelines - Student Performance Analytics Tool

This project is developed by a 4-member undergraduate engineering cohort at Chitkara University for **Programming in Java (25CSE0202)**.

---

### Code & Contribution Standards

1. **Java Version:** Java 21 LTS (`release 21`). Do not use preview features unless documented.
2. **Build Tool:** Apache Maven. All dependencies must be defined in `pom.xml`.
3. **Architecture:** Maintain strict MVC-style layering:
   - UI code must remain in `com.studentanalytics.ui.*`.
   - Business calculations must remain in `com.studentanalytics.service.*` or `com.studentanalytics.analytics.*`.
   - Database operations must remain in `com.studentanalytics.dao.*` or `com.studentanalytics.database.*`.
4. **Swing Concurrency Rules:**
   - Never perform database calls, file I/O, or long calculations directly inside Swing event listeners.
   - Use `ReportWorkerThreadPool.getInstance().submit(...)` for background processing.
   - Always marshal UI updates back onto the Event Dispatch Thread using `SwingUtilities.invokeLater(...)`.
5. **Database Practices:**
   - Never use string concatenation to construct SQL statements; always use `PreparedStatement` with `?` parameter placeholders.
   - Always close database resources (`Connection`, `Statement`, `ResultSet`) using `try-with-resources`.
   - Multi-step operations must be wrapped in `DatabaseManager.getInstance().executeInTransaction(...)`.
6. **Testing Requirement:**
   - Every new feature or service method must be accompanied by JUnit 5 tests.
   - Verify all tests pass before submitting code:
     ```bash
     ./mvnw test
     ```

---

### Pull Request & Review Checklist

- [ ] Code compiles without errors: `./mvnw compile`.
- [ ] All 21 JUnit 5 test cases pass: `./mvnw test`.
- [ ] No hardcoded database credentials or absolute file paths.
- [ ] Tested in Embedded H2 mode.
- [ ] Java CHO Mapping (`docs/JAVA_CHO_MAPPING.md`) updated if new curriculum concepts are introduced.
