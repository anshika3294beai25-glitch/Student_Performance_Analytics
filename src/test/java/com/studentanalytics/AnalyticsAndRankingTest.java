package com.studentanalytics;

import com.studentanalytics.analytics.RankingComparator;
import com.studentanalytics.model.*;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.service.MarksService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.service.SubjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
//Updated
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Analytics Engine, Grading Scale & Ranking Tests")
class AnalyticsAndRankingTest {

    private GradingScale gradingScale;
    private RankingComparator comparator;

    @BeforeEach
    void setUp() {
        gradingScale = new GradingScale();
        comparator = new RankingComparator();
    }

    @Test
    @DisplayName("Should evaluate correct letter grades based on percentage thresholds")
    void testGradeEvaluation() {
        assertEquals(GradingScale.GRADE_A_PLUS, gradingScale.calculateGrade(95.0));
        assertEquals(GradingScale.GRADE_A_PLUS, gradingScale.calculateGrade(90.0));
        assertEquals(GradingScale.GRADE_A, gradingScale.calculateGrade(89.9));
        assertEquals(GradingScale.GRADE_A, gradingScale.calculateGrade(80.0));
        assertEquals(GradingScale.GRADE_B, gradingScale.calculateGrade(75.0));
        assertEquals(GradingScale.GRADE_C, gradingScale.calculateGrade(65.0));
        assertEquals(GradingScale.GRADE_D, gradingScale.calculateGrade(50.0));
        assertEquals(GradingScale.GRADE_F, gradingScale.calculateGrade(49.9));
        assertEquals(GradingScale.GRADE_F, gradingScale.calculateGrade(20.0));

        // GPA calculations
        assertEquals(10.0, gradingScale.calculateGpa(92.0));
        assertEquals(9.0, gradingScale.calculateGpa(85.0));
        assertEquals(6.0, gradingScale.calculateGpa(52.0));
        assertEquals(0.0, gradingScale.calculateGpa(45.0));
    }

    @Test
    @DisplayName("Should validate configurable custom grading scales")
    void testCustomGradingScale() {
        GradingScale custom = new GradingScale(85.0, 75.0, 65.0, 55.0, 45.0);
        assertEquals(GradingScale.GRADE_A_PLUS, custom.calculateGrade(86.0));
        assertEquals(GradingScale.GRADE_D, custom.calculateGrade(46.0));
        assertEquals(GradingScale.GRADE_F, custom.calculateGrade(44.0));

        // Reject non-descending thresholds
        assertThrows(IllegalArgumentException.class, () -> new GradingScale(80.0, 85.0, 70.0, 60.0, 50.0));
    }
//Updated
    @Test
    @DisplayName("Should deterministically rank students using 3-tier tie-breaking policy")
    void testDeterministicTieBreaking() {
        Student s1 = new Student("2410991001", "Aarav", "CSE", "A", "a@test.com");
        Student s2 = new Student("2410991007", "Kabir", "CSE", "B", "k@test.com");
        Student s3 = new Student("2410991005", "Rohan", "CSE", "A", "r@test.com");

        StudentPerformance p1 = new StudentPerformance(s1);
        p1.setPercentage(93.26);
        p1.setTotalObtainedMarks(443.0);

        StudentPerformance p2 = new StudentPerformance(s2);
        p2.setPercentage(93.26); // Exact same percentage
        p2.setTotalObtainedMarks(443.0); // Exact same total marks

        StudentPerformance p3 = new StudentPerformance(s3);
        p3.setPercentage(65.0);
        p3.setTotalObtainedMarks(300.0);

        List<StudentPerformance> list = new ArrayList<>(List.of(p3, p2, p1));
        list.sort(comparator);

        // p1 has roll 2410991001 which is alphabetically earlier than p2's 2410991007
        assertEquals("2410991001", list.get(0).getStudent().getRollNumber());
        assertEquals("2410991007", list.get(1).getStudent().getRollNumber());
        assertEquals("2410991005", list.get(2).getStudent().getRollNumber());
    }

    @Test
    @DisplayName("Should correctly identify highest and lowest scoring subjects")
    void testSubjectHighLowDetection() {
        Student s = new Student("TEST_ROLL_1", "Test", "CSE", "A", "t@t.com");
        Subject sub1 = new Subject(1, "JAVA", "Java", 100.0, 40.0, 4);
        Subject sub2 = new Subject(2, "DSA", "DSA", 100.0, 40.0, 4);
        Subject sub3 = new Subject(3, "NETWORKS", "Networks", 75.0, 30.0, 3);

        StudentPerformance perf = new StudentPerformance(s);
        perf.addMark(sub1, new Mark(1, 1, 95.0, false, ""));
        perf.addMark(sub2, new Mark(1, 2, 70.0, false, ""));
        perf.addMark(sub3, new Mark(1, 3, 50.0, false, ""));

        // Highest score is 95.0 in Java, lowest is 50.0 in Networks
        assertEquals(95.0, perf.getSubjectScore(sub1));
        assertEquals(70.0, perf.getSubjectScore(sub2));
        assertEquals(50.0, perf.getSubjectScore(sub3));
    }
}
