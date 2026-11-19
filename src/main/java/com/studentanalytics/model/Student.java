package com.studentanalytics.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Model class representing an academic student entity.
 * Demonstrates:
 * - OOP: Encapsulation, Constructor Overloading, Constructor Chaining (this()),
 *   static members, method overriding (equals, hashCode, toString).
 * - Collections / Sorting: Implements Comparable for natural roll-number ordering.
 */
public class Student implements Comparable<Student>, Serializable {

    private static final long serialVersionUID = 1L;

    // Static counter for session tracking / ID generation in memory
    private static int instanceCount = 0;

    private int studentId;
    private String rollNumber;
    private String name;
    private String course;
    private String section;
    private String email;

    /**
     * Default no-arg constructor.
     */
    public Student() {
        incrementCount();
    }

    /**
     * Constructor without studentId (for creating new students before DB auto-increment).
     */
    public Student(String rollNumber, String name, String course, String section, String email) {
        this(0, rollNumber, name, course, section, email);
    }

    /**
     * Full parameterized constructor.
     */
    public Student(int studentId, String rollNumber, String name, String course, String section, String email) {
        this.studentId = studentId;
        this.rollNumber = rollNumber != null ? rollNumber.trim() : "";
        this.name = name != null ? name.trim() : "";
        this.course = course != null ? course.trim() : "";
        this.section = section != null ? section.trim().toUpperCase() : "";
        this.email = email != null ? email.trim().toLowerCase() : "";
        incrementCount();
    }

    private static synchronized void incrementCount() {
        instanceCount++;
    }

    public static int getInstanceCount() {
        return instanceCount;
    }

    // Getters and Setters (Encapsulation)

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber != null ? rollNumber.trim() : "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course != null ? course.trim() : "";
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section != null ? section.trim().toUpperCase() : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : "";
    }

    /**
     * Natural ordering based on roll number.
     */
    @Override
    public int compareTo(Student other) {
        if (other == null) {
            return 1;
        }
        if (this.rollNumber == null && other.rollNumber == null) {
            return 0;
        }
        if (this.rollNumber == null) {
            return -1;
        }
        return this.rollNumber.compareToIgnoreCase(other.rollNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        // Business key is rollNumber; fall back to studentId if both are non-zero
        if (rollNumber != null && !rollNumber.isEmpty()) {
            return rollNumber.equalsIgnoreCase(student.rollNumber);
        }
        return studentId == student.studentId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rollNumber != null ? rollNumber.toUpperCase() : studentId);
    }

    @Override
    public String toString() {
        return String.format("Student[id=%d, roll='%s', name='%s', course='%s', section='%s']",
                studentId, rollNumber, name, course, section);
    }
}
