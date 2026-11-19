package com.studentanalytics.analytics;

import com.studentanalytics.model.Student;
import com.studentanalytics.model.StudentPerformance;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Dedicated demonstration class showcasing modern Java Functional Programming and Stream API.
 * Maps directly to Course Plan Syllabus Unit V & Lab 17, 18, 19.
 *
 * Demonstrates:
 * - Functional Interfaces: Predicate, Function, Consumer, Supplier, Method References.
 * - Intermediate Stream Operations: filter, map, sorted, distinct, limit, skip.
 * - Terminal Stream Operations: count, min, max, findFirst, anyMatch, reduce, collect.
 * - Collectors: toList, toSet, groupingBy, partitioningBy, counting, summarizingDouble, joining.
 * - Conventional loop vs Stream pipeline comparison.
 */
public class StreamAnalytics {

    /**
     * Filters students by passing status.
     * Demonstrates: filter(), Predicate<T>.
     */
    public static List<StudentPerformance> filterPassedStudents(List<StudentPerformance> list) {
        Predicate<StudentPerformance> isPassed = StudentPerformance::isPassed;
        return list.stream()
                .filter(isPassed)
                .collect(Collectors.toList());
    }

    /**
     * Filters students belonging to a target section.
     */
    public static List<StudentPerformance> filterBySection(List<StudentPerformance> list, String section) {
        if (section == null || section.isBlank() || "ALL".equalsIgnoreCase(section)) {
            return new ArrayList<>(list);
        }
        return list.stream()
                .filter(p -> p.getStudent() != null && section.equalsIgnoreCase(p.getStudent().getSection()))
                .collect(Collectors.toList());
    }

    /**
     * Extracts student names into a comma-delimited string.
     * Demonstrates: map(), Collectors.joining().
     */
    public static String formatTopStudentNames(List<StudentPerformance> list, int limit) {
        return list.stream()
                .map(p -> p.getStudent().getName())
                .limit(limit)
                .collect(Collectors.joining(", ", "[Top Students: ", "]"));
    }

    /**
     * Groups students by Grade.
     * Demonstrates: Collectors.groupingBy(), Collectors.counting().
     */
    public static Map<String, Long> countStudentsByGrade(List<StudentPerformance> list) {
        return list.stream()
                .collect(Collectors.groupingBy(
                        StudentPerformance::getGrade,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    /**
     * Partitions students into Passed vs Failed groups.
     * Demonstrates: Collectors.partitioningBy().
     */
    public static Map<Boolean, List<StudentPerformance>> partitionPassedFailed(List<StudentPerformance> list) {
        return list.stream()
                .collect(Collectors.partitioningBy(StudentPerformance::isPassed));
    }

    /**
     * Calculates statistical summary of student percentages (count, sum, min, average, max).
     * Demonstrates: Collectors.summarizingDouble().
     */
    public static DoubleSummaryStatistics getPercentageSummaryStatistics(List<StudentPerformance> list) {
        return list.stream()
                .collect(Collectors.summarizingDouble(StudentPerformance::getPercentage));
    }

    /**
     * Calculates total marks across all students using reduce.
     * Demonstrates: map(), reduce() with identity and accumulator.
     */
    public static double calculateTotalMarksUsingReduce(List<StudentPerformance> list) {
        return list.stream()
                .map(StudentPerformance::getTotalObtainedMarks)
                .reduce(0.0, Double::sum);
    }

    /**
     * Demonstrates findFirst() and anyMatch() with Optional handling.
     */
    public static Optional<StudentPerformance> findTopScorer(List<StudentPerformance> list) {
        return list.stream()
                .sorted(new RankingComparator())
                .findFirst();
    }

    public static boolean hasAnyDistinction(List<StudentPerformance> list) {
        return list.stream()
                .anyMatch(p -> p.getPercentage() >= 90.0);
    }

    /**
     * Retrieves unique section names using distinct().
     * Demonstrates: map(), distinct(), sorted().
     */
    public static List<String> getDistinctSections(List<Student> students) {
        return students.stream()
                .map(Student::getSection)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Demonstrates skip() and limit() for pagination.
     */
    public static List<StudentPerformance> paginateRankings(List<StudentPerformance> list, int pageNumber, int pageSize) {
        int skipCount = Math.max(0, (pageNumber - 1) * pageSize);
        return list.stream()
                .sorted(new RankingComparator())
                .skip(skipCount)
                .limit(pageSize)
                .collect(Collectors.toList());
    }

    /**
     * Educational Comparison: Conventional For-Loop vs Stream Pipeline calculation of Class Average.
     */
    public static double calculateAverageWithLoop(List<StudentPerformance> list) {
        if (list == null || list.isEmpty()) return 0.0;
        double sum = 0.0;
        int count = 0;
        for (StudentPerformance p : list) {
            sum += p.getPercentage();
            count++;
        }
        return count > 0 ? (sum / count) : 0.0;
    }

    public static double calculateAverageWithStream(List<StudentPerformance> list) {
        if (list == null || list.isEmpty()) return 0.0;
        return list.stream()
                .mapToDouble(StudentPerformance::getPercentage)
                .average()
                .orElse(0.0);
    }

    /**
     * Demonstration of standard functional interfaces: Predicate, Function, Consumer, Supplier.
     */
    public static void demonstrateFunctionalInterfaces(List<Student> students,
                                                       Predicate<Student> filterPredicate,
                                                       Function<Student, String> nameTransform,
                                                       Consumer<String> outputConsumer,
                                                       Supplier<String> fallbackSupplier) {
        boolean found = false;
        for (Student s : students) {
            if (filterPredicate.test(s)) {
                String result = nameTransform.apply(s);
                outputConsumer.accept(result);
                found = true;
            }
        }
        if (!found) {
            outputConsumer.accept(fallbackSupplier.get());
        }
    }
}
