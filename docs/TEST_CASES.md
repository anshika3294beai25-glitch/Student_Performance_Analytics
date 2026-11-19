# Student Performance Analytics Tool
## Automated Test Suite & Test Cases Specification

**Testing Framework:** JUnit 5 (Jupiter Engine)  
**Execution Environment:** Java 21 / Maven Surefire Plugin 3.2.5  
**Total Tests:** 21  
**Failures:** 0  
**Errors:** 0  
**Status:** PASSING (100% Success Rate)

---

### Test Suite Execution Summary

```
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
Running com.studentanalytics.SmokeTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s
Running com.studentanalytics.StudentServiceTest
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.120 s
Running com.studentanalytics.SubjectAndMarksServiceTest
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s
Running com.studentanalytics.AnalyticsAndRankingTest
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s
Running com.studentanalytics.DatabaseAndTransactionTest
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s
Running com.studentanalytics.CsvAndReportTest
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.030 s
Running com.studentanalytics.ConcurrencyAndCollectionsTest
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.525 s

Results:
Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

### Detailed Test Specifications

| Test Case ID | Test Class | Method Name | Objective & Scenario | Expected Result | Status |
|:---|:---|:---|:---|:---|:---|
| **TC-01** | `SmokeTest` | `testBootstrap()` | Verify JUnit 5 test environment initialization. | Returns true without exception. | **PASSED** |
| **TC-02** | `StudentServiceTest` | `testAddStudentSuccess()` | Insert valid student record into database. | Student persisted with generated ID > 0. | **PASSED** |
| **TC-03** | `StudentServiceTest` | `testDuplicateRollNumberThrowsException()` | Attempt to add a second student with identical roll number. | Throws checked `DuplicateRollNumberException`. | **PASSED** |
| **TC-04** | `StudentServiceTest` | `testInvalidStudentInputs()` | Pass blank roll number or empty student name. | Throws `IllegalArgumentException`. | **PASSED** |
| **TC-05** | `StudentServiceTest` | `testSearchAndFilter()` | Search student records by keyword and section code. | Returns matching students matching criteria. | **PASSED** |
| **TC-06** | `StudentServiceTest` | `testStudentNotFound()` | Query non-existent student ID (e.g. 999999). | Throws unchecked `StudentNotFoundException`. | **PASSED** |
| **TC-07** | `SubjectAndMarksServiceTest` | `testSubjectValidation()` | Add subjects with negative max marks or invalid passing thresholds. | Rejects invalid configurations with exceptions. | **PASSED** |
| **TC-08** | `SubjectAndMarksServiceTest` | `testMarksValidation()` | 1. Enter valid mark<br>2. Enter negative mark<br>3. Enter mark exceeding subject max<br>4. Mark student as absent. | 1. Valid saved<br>2. Throws `InvalidMarksException`<br>3. Throws `InvalidMarksException`<br>4. Absent saved with null score. | **PASSED** |
| **TC-09** | `AnalyticsAndRankingTest` | `testGradeEvaluation()` | Verify letter grade thresholds (A+, A, B, C, D, F) and GPA calculation. | Accurately assigns letter grades and GPAs based on scale. | **PASSED** |
| **TC-10** | `AnalyticsAndRankingTest` | `testCustomGradingScale()` | Change grade thresholds dynamically and verify new boundary calculation. | Recalculates grades; rejects non-descending scales. | **PASSED** |
| **TC-11** | `AnalyticsAndRankingTest` | `testDeterministicTieBreaking()` | Rank two students with identical percentages and total marks. | Resolves tie deterministically using roll number ascending. | **PASSED** |
| **TC-12** | `AnalyticsAndRankingTest` | `testSubjectHighLowDetection()` | Identify highest and lowest scoring subject for a student. | Identifies correct strong and weak subjects. | **PASSED** |
| **TC-13** | `DatabaseAndTransactionTest` | `testDatabaseMetaData()` | Inspect JDBC `DatabaseMetaData` for product, version, and tables. | Validates metadata presence and table names. | **PASSED** |
| **TC-14** | `DatabaseAndTransactionTest` | `testResultSetMetaData()` | Inspect JDBC `ResultSetMetaData` column count, labels, and types. | Confirms column schema for `students` table. | **PASSED** |
| **TC-15** | `DatabaseAndTransactionTest` | `testTransactionRollback()` | Execute a 2-step transaction where step 2 fails with duplicate key error. | Verifies automatic transaction rollback; step 1 record is not saved. | **PASSED** |
| **TC-16** | `CsvAndReportTest` | `testCsvExportAndImport()` | Export student records to CSV file and read them back into memory. | Successfully exports and parses CSV into student entities. | **PASSED** |
| **TC-17** | `CsvAndReportTest` | `testStreamTokenizer()` | Tokenize a text file using Java `StreamTokenizer`. | Accurately identifies words, numbers, and EOL tokens. | **PASSED** |
| **TC-18** | `ConcurrencyAndCollectionsTest`| `testThreadLifecycle()` | Trace thread states: `NEW`, `RUNNABLE`, `TIMED_WAITING`, `TERMINATED`. | Records all lifecycle transitions accurately. | **PASSED** |
| **TC-19** | `ConcurrencyAndCollectionsTest`| `testSynchronizationAndRaceConditions()` | Concurrently increment shared counter using unsynchronized vs synchronized code. | Unsynchronized counter suffers lost updates; synchronized methods produce exact count. | **PASSED** |
| **TC-20** | `ConcurrencyAndCollectionsTest`| `testProducerConsumer()` | Coordinate producer and consumer threads using bounded queue with `wait()`/`notifyAll()`. | Producer waits when buffer full; consumer waits when empty; all items processed. | **PASSED** |
| **TC-21** | `ConcurrencyAndCollectionsTest`| `testCollectionsHierarchy()` | Test operational properties of `ArrayList`, `LinkedList`, `HashSet`, `TreeSet`, `HashMap`, `TreeMap`, `PriorityQueue`. | Confirms behavior, order preservation, and heap extraction. | **PASSED** |
