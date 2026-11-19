package com.studentanalytics.service;

import com.studentanalytics.analytics.RankingComparator;
import com.studentanalytics.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core Analytics and Business Logic Service.
 * Performs all performance metrics, rankings, subject statistics, and class summaries.
 * Designed according to MVC principles to keep all calculations outside GUI event handlers.
 */
public class AnalyticsService {

    private final StudentService studentService;
    private final SubjectService subjectService;
    private final MarksService marksService;
    private GradingScale gradingScale;

    public AnalyticsService(StudentService studentService, SubjectService subjectService, MarksService marksService) {
        this.studentService = studentService;
        this.subjectService = subjectService;
        this.marksService = marksService;
        this.gradingScale = new GradingScale();
    }

    public GradingScale getGradingScale() {
        return gradingScale;
    }

    public void setGradingScale(GradingScale gradingScale) {
        if (gradingScale != null) {
            this.gradingScale = gradingScale;
        }
    }

    /**
     * Calculates the performance breakdown for a single student.
     */
    public StudentPerformance calculateStudentPerformance(Student student) {
        if (student == null) {
            return null;
        }

        List<Subject> allSubjects = subjectService.getAllSubjects();
        List<Mark> studentMarks = marksService.getMarksForStudent(student.getStudentId());

        Map<Integer, Mark> markBySubjectId = new HashMap<>();
        for (Mark m : studentMarks) {
            markBySubjectId.put(m.getSubjectId(), m);
        }

        StudentPerformance perf = new StudentPerformance(student);

        double totalObtained = 0.0;
        double totalMax = 0.0;
        Subject highestSub = null;
        double highestScore = -1.0;
        Subject lowestSub = null;
        double lowestScore = Double.MAX_VALUE;
        int missingCount = 0;
        int absentCount = 0;
        boolean allPassedSubjects = true;

        for (Subject subject : allSubjects) {
            Mark mark = markBySubjectId.get(subject.getSubjectId());
            perf.addMark(subject, mark);

            if (mark == null || mark.isMissing()) {
                missingCount++;
            } else if (mark.isAbsent()) {
                absentCount++;
                allPassedSubjects = false;
            } else if (mark.hasNumericScore()) {
                double score = mark.getScore();
                totalObtained += score;
                totalMax += subject.getMaxMarks();

                if (score > highestScore) {
                    highestScore = score;
                    highestSub = subject;
                }
                if (score < lowestScore) {
                    lowestScore = score;
                    lowestSub = subject;
                }

                if (score < subject.getPassingMarks()) {
                    allPassedSubjects = false;
                }
            }
        }

        perf.setTotalObtainedMarks(totalObtained);
        perf.setTotalMaxMarks(totalMax);
        perf.setMissingMarksCount(missingCount);
        perf.setAbsentCount(absentCount);

        double percentage = totalMax > 0 ? (totalObtained / totalMax) * 100.0 : 0.0;
        perf.setPercentage(percentage);
        perf.setGrade(gradingScale.calculateGrade(percentage));
        perf.setGpa(gradingScale.calculateGpa(percentage));

        // Passed if: overall percentage passes threshold AND student didn't fail individual subjects (unless absent/empty)
        boolean overallPass = gradingScale.isPass(percentage) && allPassedSubjects && absentCount == 0;
        perf.setPassed(overallPass);

        perf.setHighestSubject(highestSub);
        perf.setHighestScore(highestScore >= 0 ? highestScore : 0.0);
        perf.setLowestSubject(lowestSub);
        perf.setLowestScore(lowestScore != Double.MAX_VALUE ? lowestScore : 0.0);

        return perf;
    }

    /**
     * Calculates performance for all enrolled students and assigns deterministic ranks.
     */
    public List<StudentPerformance> calculateAllPerformances() {
        List<Student> students = studentService.getAllStudents();
        List<Subject> subjects = subjectService.getAllSubjects();
        Map<Integer, Map<Integer, Mark>> marksMatrix = marksService.getAllMarksMatrix();

        List<StudentPerformance> list = new ArrayList<>();
        for (Student student : students) {
            Map<Integer, Mark> studentMarks = marksMatrix.getOrDefault(student.getStudentId(), Collections.emptyMap());
            StudentPerformance perf = new StudentPerformance(student);

            double totalObtained = 0.0;
            double totalMax = 0.0;
            Subject highestSub = null;
            double highestScore = -1.0;
            Subject lowestSub = null;
            double lowestScore = Double.MAX_VALUE;
            int missingCount = 0;
            int absentCount = 0;
            boolean allPassedSubjects = true;

            for (Subject subject : subjects) {
                Mark mark = studentMarks.get(subject.getSubjectId());
                perf.addMark(subject, mark);

                if (mark == null || mark.isMissing()) {
                    missingCount++;
                } else if (mark.isAbsent()) {
                    absentCount++;
                    allPassedSubjects = false;
                } else if (mark.hasNumericScore()) {
                    double score = mark.getScore();
                    totalObtained += score;
                    totalMax += subject.getMaxMarks();

                    if (score > highestScore) {
                        highestScore = score;
                        highestSub = subject;
                    }
                    if (score < lowestScore) {
                        lowestScore = score;
                        lowestSub = subject;
                    }

                    if (score < subject.getPassingMarks()) {
                        allPassedSubjects = false;
                    }
                }
            }

            perf.setTotalObtainedMarks(totalObtained);
            perf.setTotalMaxMarks(totalMax);
            perf.setMissingMarksCount(missingCount);
            perf.setAbsentCount(absentCount);

            double percentage = totalMax > 0 ? (totalObtained / totalMax) * 100.0 : 0.0;
            perf.setPercentage(percentage);
            perf.setGrade(gradingScale.calculateGrade(percentage));
            perf.setGpa(gradingScale.calculateGpa(percentage));
            perf.setPassed(gradingScale.isPass(percentage) && allPassedSubjects && absentCount == 0);

            perf.setHighestSubject(highestSub);
            perf.setHighestScore(highestScore >= 0 ? highestScore : 0.0);
            perf.setLowestSubject(lowestSub);
            perf.setLowestScore(lowestScore != Double.MAX_VALUE ? lowestScore : 0.0);

            list.add(perf);
        }

        // Deterministic sorting using RankingComparator
        list.sort(new RankingComparator());

        // Assign ranks (1-based index)
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(i + 1);
        }

        return list;
    }

    /**
     * Calculates statistics for a single subject.
     */
    public SubjectStatistics calculateSubjectStatistics(Subject subject) {
        if (subject == null) {
            return null;
        }

        List<Mark> marks = marksService.getMarksForSubject(subject.getSubjectId());
        SubjectStatistics stats = new SubjectStatistics(subject);
        stats.setTotalEnrolled((int) studentService.getTotalStudentCount());

        List<Double> validScores = new ArrayList<>();
        int absentCount = 0;
        int passedCount = 0;
        int failedCount = 0;

        for (Mark m : marks) {
            if (m.isAbsent()) {
                absentCount++;
                failedCount++;
            } else if (m.hasNumericScore()) {
                double score = m.getScore();
                validScores.add(score);
                if (score >= subject.getPassingMarks()) {
                    passedCount++;
                } else {
                    failedCount++;
                }
            }
        }

        int appearedCount = validScores.size();
        stats.setTotalAppeared(appearedCount);
        stats.setTotalAbsent(absentCount);
        stats.setTotalMissing(Math.max(0, stats.getTotalEnrolled() - (appearedCount + absentCount)));

        if (!validScores.isEmpty()) {
            double sum = validScores.stream().mapToDouble(Double::doubleValue).sum();
            double avg = sum / validScores.size();
            double max = validScores.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
            double min = validScores.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);

            // Standard deviation
            double variance = validScores.stream()
                    .mapToDouble(s -> Math.pow(s - avg, 2))
                    .average()
                    .orElse(0.0);
            double stdDev = Math.sqrt(variance);

            stats.setAverageMarks(avg);
            stats.setHighestScore(max);
            stats.setLowestScore(min);
            stats.setStandardDeviation(stdDev);
        } else {
            stats.setAverageMarks(0.0);
            stats.setHighestScore(0.0);
            stats.setLowestScore(0.0);
            stats.setStandardDeviation(0.0);
        }

        stats.setPassedCount(passedCount);
        stats.setFailedCount(failedCount);
        int totalEvaluated = passedCount + failedCount;
        double passRate = totalEvaluated > 0 ? ((double) passedCount / totalEvaluated) * 100.0 : 0.0;
        stats.setPassRatePercentage(passRate);

        return stats;
    }

    /**
     * Generates a complete class summary.
     */
    public ClassAnalyticsSummary generateClassSummary() {
        List<StudentPerformance> performances = calculateAllPerformances();
        List<Subject> subjects = subjectService.getAllSubjects();

        ClassAnalyticsSummary summary = new ClassAnalyticsSummary();
        summary.setTotalStudents(performances.size());
        summary.setTotalSubjects(subjects.size());
        summary.setRankedStudents(performances);

        if (!performances.isEmpty()) {
            DoubleSummaryStatistics pctStats = performances.stream()
                    .map(StudentPerformance::getPercentage)
                    .collect(Collectors.summarizingDouble(Double::doubleValue));

            summary.setClassAveragePercentage(pctStats.getAverage());
            summary.setHighestPercentage(pctStats.getMax());
            summary.setLowestPercentage(pctStats.getMin());

            long passCount = performances.stream().filter(StudentPerformance::isPassed).count();
            summary.setTotalPassed((int) passCount);
            summary.setTotalFailed(performances.size() - (int) passCount);
            summary.setClassPassRate(((double) passCount / performances.size()) * 100.0);

            // Grade distribution
            Map<String, Long> gradeDist = new LinkedHashMap<>();
            gradeDist.put(GradingScale.GRADE_A_PLUS, 0L);
            gradeDist.put(GradingScale.GRADE_A, 0L);
            gradeDist.put(GradingScale.GRADE_B, 0L);
            gradeDist.put(GradingScale.GRADE_C, 0L);
            gradeDist.put(GradingScale.GRADE_D, 0L);
            gradeDist.put(GradingScale.GRADE_F, 0L);

            Map<String, Long> actualDist = performances.stream()
                    .collect(Collectors.groupingBy(StudentPerformance::getGrade, Collectors.counting()));
            gradeDist.putAll(actualDist);
            summary.setGradeDistribution(gradeDist);

            // Section averages
            Map<String, Double> sectionAvgs = performances.stream()
                    .filter(p -> p.getStudent() != null && p.getStudent().getSection() != null)
                    .collect(Collectors.groupingBy(
                            p -> p.getStudent().getSection(),
                            TreeMap::new,
                            Collectors.averagingDouble(StudentPerformance::getPercentage)
                    ));
            summary.setSectionAverages(sectionAvgs);
        } else {
            summary.setClassAveragePercentage(0.0);
            summary.setHighestPercentage(0.0);
            summary.setLowestPercentage(0.0);
            summary.setClassPassRate(0.0);
        }

        // Subject statistics map
        Map<Subject, SubjectStatistics> subjectStats = new LinkedHashMap<>();
        for (Subject sub : subjects) {
            subjectStats.put(sub, calculateSubjectStatistics(sub));
        }
        summary.setSubjectStatisticsMap(subjectStats);

        return summary;
    }

    /**
     * Compares two students side-by-side.
     */
    public Map<String, Object> compareStudents(int studentId1, int studentId2) {
        Student s1 = studentService.getStudentById(studentId1);
        Student s2 = studentService.getStudentById(studentId2);

        StudentPerformance p1 = calculateStudentPerformance(s1);
        StudentPerformance p2 = calculateStudentPerformance(s2);

        Map<String, Object> comparison = new LinkedHashMap<>();
        comparison.put("student1", p1);
        comparison.put("student2", p2);
        comparison.put("percentageDiff", p1.getPercentage() - p2.getPercentage());
        comparison.put("totalMarksDiff", p1.getTotalObtainedMarks() - p2.getTotalObtainedMarks());
        comparison.put("higherPerformer", p1.getPercentage() >= p2.getPercentage() ? s1.getName() : s2.getName());

        return comparison;
    }
}
