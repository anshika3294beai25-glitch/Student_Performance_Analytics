# Student Performance Analytics Tool
## Database Design & Relational Schema Specification

```mermaid
erDiagram
    STUDENTS ||--o{ MARKS : "obtains"
    SUBJECTS ||--o{ MARKS : "evaluated_in"

    STUDENTS {
        int student_id PK "AUTO_INCREMENT"
        varchar roll_number UK "NOT NULL, Unique"
        varchar name "NOT NULL"
        varchar course "NOT NULL"
        varchar section "NOT NULL"
        varchar email "Optional"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    SUBJECTS {
        int subject_id PK "AUTO_INCREMENT"
        varchar code UK "NOT NULL, Unique Course Code"
        varchar name "NOT NULL"
        double max_marks "NOT NULL, Positive"
        double passing_marks "NOT NULL, >= 0"
        int credits "NOT NULL, Default 4"
    }

    MARKS {
        int mark_id PK "AUTO_INCREMENT"
        int student_id FK "NOT NULL, References STUDENTS"
        int subject_id FK "NOT NULL, References SUBJECTS"
        double score "Nullable (NULL when absent)"
        boolean is_absent "DEFAULT FALSE"
        varchar remarks "Optional notes"
    }
```

---

### 1. Relational Tables Specification

#### 1.1 `students` Table
Stores student demographic records.

| Column | Data Type | Constraints | Description |
|:---|:---|:---|:---|
| `student_id` | `INT` | `AUTO_INCREMENT PRIMARY KEY` | Surrogate primary key. |
| `roll_number` | `VARCHAR(32)` | `NOT NULL UNIQUE` | Natural business key (e.g. `2410991001`). Indexed. |
| `name` | `VARCHAR(100)` | `NOT NULL` | Student full legal name. |
| `course` | `VARCHAR(100)` | `NOT NULL` | Academic degree (e.g. `B.E. CSE (AI & ML)`). |
| `section` | `VARCHAR(10)` | `NOT NULL` | Cohort section (e.g. `AIML-A`). Indexed. |
| `email` | `VARCHAR(120)` | `NULL` | Student university email address. |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | System creation timestamp. |

#### 1.2 `subjects` Table
Stores curriculum courses and evaluation constraints.

| Column | Data Type | Constraints | Description |
|:---|:---|:---|:---|
| `subject_id` | `INT` | `AUTO_INCREMENT PRIMARY KEY` | Surrogate primary key. |
| `code` | `VARCHAR(20)` | `NOT NULL UNIQUE` | Course code (e.g. `25CSE0202`). Indexed. |
| `name` | `VARCHAR(100)` | `NOT NULL` | Full course title. |
| `max_marks` | `DOUBLE` | `NOT NULL` | Maximum marks for the exam (e.g., 100.0 or 75.0). |
| `passing_marks` | `DOUBLE` | `NOT NULL` | Minimum score required to pass (e.g., 40.0). |
| `credits` | `INT` | `NOT NULL DEFAULT 4` | Academic credit weighting. |

#### 1.3 `marks` Table
Associative entity modeling student evaluations across academic subjects.

| Column | Data Type | Constraints | Description |
|:---|:---|:---|:---|
| `mark_id` | `INT` | `AUTO_INCREMENT PRIMARY KEY` | Surrogate primary key. |
| `student_id` | `INT` | `NOT NULL, FK` | References `students(student_id)` with `ON DELETE CASCADE`. |
| `subject_id` | `INT` | `NOT NULL, FK` | References `subjects(subject_id)` with `ON DELETE CASCADE`. |
| `score` | `DOUBLE` | `NULL` | Obtained score. Nullable to represent absence or pending entry. |
| `is_absent` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` | Flag explicitly indicating exam absenteeism. |
| `remarks` | `VARCHAR(255)`| `NULL` | Teacher notes or exam remarks. |

**Composite Unique Constraint:**
```sql
CONSTRAINT uk_student_subject UNIQUE (student_id, subject_id)
```
Ensures that a student cannot have duplicate score records for the same subject.

---

### 2. Normalization Analysis

1. **First Normal Form (1NF):**
   - All columns contain atomic, non-decomposable values.
   - No repeating groups or multivalued arrays are stored in table cells.
   - A primary key uniquely identifies every record in each table.

2. **Second Normal Form (2NF):**
   - The schema is in 1NF.
   - All non-key attributes are fully functionally dependent on the entire primary key. In the `marks` table, the surrogate key `mark_id` or candidate key `(student_id, subject_id)` completely determines the `score`, `is_absent`, and `remarks` attributes without partial key dependencies.

3. **Third Normal Form (3NF):**
   - The schema is in 2NF.
   - There are no transitive dependencies: non-key attributes depend only on the primary key, not on other non-key attributes. For example, student details are not duplicated in the `marks` table; instead, they are accessed via the `student_id` foreign key.

4. **Boyce-Codd Normal Form (BCNF):**
   - For every functional dependency $X \rightarrow Y$, $X$ is a superkey. Both natural alternate keys (`roll_number`, `code`, `(student_id, subject_id)`) and surrogate keys are governed by strict unique constraints.

---

### 3. Performance Indexing Strategy
To ensure sub-millisecond query execution even with large student cohorts, the following indexes are generated:
- `idx_student_roll`: B-tree index on `students(roll_number)` for instant lookups by roll number.
- `idx_student_section`: Index on `students(section)` for section-filtered leaderboard queries.
- `idx_subject_code`: Index on `subjects(code)`.
- `idx_marks_student`: Foreign key index accelerating student transcript generation.
- `idx_marks_subject`: Foreign key index accelerating subject-wide statistics calculation.

---

### 4. Database Modes & Connection Management

The application features seamless dual-mode persistence controlled by `DatabaseConfig.java`:

1. **Embedded H2 Database Mode (Default):**
   - JDBC URL: `jdbc:h2:./data/studentanalytics;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=FALSE`
   - Zero installation required. The database engine runs embedded within the JVM and writes data files to the local `./data` folder.
   - Configured in MySQL compatibility mode (`MODE=MySQL`) so that DDL and DML statements execute identically across both engines.

2. **MySQL Server Mode:**
   - Driver: `com.mysql.cj.jdbc.Driver`
   - JDBC URL: `jdbc:mysql://localhost:3306/student_analytics_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true`
   - Configurable host, port, database name, and credentials via GUI Settings or `application.properties`.
   - Never exposes plaintext credentials in source code.
