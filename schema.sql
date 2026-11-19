-- Student Performance Analytics Tool
-- Relational Database Schema
-- Compatible with both MySQL 8+ and H2 Database (in MySQL compatibility mode or standard ANSI mode)

CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    course VARCHAR(100) NOT NULL,
    section VARCHAR(10) NOT NULL,
    email VARCHAR(120),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    max_marks DOUBLE NOT NULL,
    passing_marks DOUBLE NOT NULL,
    credits INT DEFAULT 4
);

CREATE TABLE IF NOT EXISTS marks (
    mark_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    score DOUBLE,
    is_absent BOOLEAN DEFAULT FALSE,
    remarks VARCHAR(255),
    CONSTRAINT uk_student_subject UNIQUE (student_id, subject_id),
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_marks_subject FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_student_roll ON students(roll_number);
CREATE INDEX IF NOT EXISTS idx_student_section ON students(section);
CREATE INDEX IF NOT EXISTS idx_subject_code ON subjects(code);
CREATE INDEX IF NOT EXISTS idx_marks_student ON marks(student_id);
CREATE INDEX IF NOT EXISTS idx_marks_subject ON marks(subject_id);
