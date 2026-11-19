package com.studentanalytics.ui;

import com.studentanalytics.analytics.StreamAnalytics;
import com.studentanalytics.concurrency.ProducerConsumerDemo;
import com.studentanalytics.concurrency.SynchronizationDemo;
import com.studentanalytics.concurrency.ThreadLifecycleDemo;
import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.model.Student;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.UITheme;
import com.studentanalytics.util.CollectionsDemo;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Interactive Java Concepts Laboratory for University Evaluation & Viva.
 * Directly maps to Chitkara University 25CSE0202 Course Learning Outcomes (CLO01 - CLO05).
 *
 * Demonstrates live:
 * 1. Collections Framework (Lists, Sets, Maps, Queues, Utilities)
 * 2. Multithreading (Thread states, wait/notify, race conditions vs synchronization)
 * 3. Stream API & Functional Programming (pipeline, reductions, collectors)
 * 4. JDBC Metadata (DatabaseMetaData, ResultSetMetaData, Transactions)
 * 5. Generics & Custom Exceptions
 */
public class JavaConceptsDemoPanel extends JPanel {

    private final StudentService studentService;
    private final AnalyticsService analyticsService;

    private JTextArea txtDemoOutput;
    private JLabel lblRunningStatus;

    public JavaConceptsDemoPanel(StudentService studentService, AnalyticsService analyticsService) {
        this.studentService = studentService;
        this.analyticsService = analyticsService;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Java Concepts Live Demonstration (Course Handout Mapping)");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Chitkara University (25CSE0202) - Interactive demonstrations for all curriculum units & lab experiments.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center Panel ---
        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setOpaque(false);

        // Action Toolbar
        CardPanel controlCard = new CardPanel(12);
        controlCard.setLayout(new GridLayout(2, 1, 6, 8));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.setOpaque(false);

        ModernButton btnCollections = new ModernButton("1. Collections Framework", ModernButton.ButtonType.PRIMARY);
        btnCollections.addActionListener(e -> runCollectionsDemo());

        ModernButton btnThreadLifecycle = new ModernButton("2. Thread Lifecycle & States", ModernButton.ButtonType.PRIMARY);
        btnThreadLifecycle.addActionListener(e -> runThreadLifecycleDemo());

        ModernButton btnSyncRace = new ModernButton("3. Race Conditions & Sync", ModernButton.ButtonType.PRIMARY);
        btnSyncRace.addActionListener(e -> runSyncDemo());

        ModernButton btnProdCons = new ModernButton("4. Producer-Consumer (Wait/Notify)", ModernButton.ButtonType.PRIMARY);
        btnProdCons.addActionListener(e -> runProducerConsumerDemo());

        row1.add(btnCollections);
        row1.add(btnThreadLifecycle);
        row1.add(btnSyncRace);
        row1.add(btnProdCons);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.setOpaque(false);

        ModernButton btnStreams = new ModernButton("5. Stream API & Lambdas", ModernButton.ButtonType.SECONDARY);
        btnStreams.addActionListener(e -> runStreamDemo());

        ModernButton btnDatabaseMeta = new ModernButton("6. JDBC DatabaseMetaData", ModernButton.ButtonType.SECONDARY);
        btnDatabaseMeta.addActionListener(e -> runDatabaseMetaDemo());

        ModernButton btnResultSetMeta = new ModernButton("7. JDBC ResultSetMetaData", ModernButton.ButtonType.SECONDARY);
        btnResultSetMeta.addActionListener(e -> runResultSetMetaDemo());

        ModernButton btnClear = new ModernButton("Clear Log", ModernButton.ButtonType.SECONDARY);
        btnClear.addActionListener(e -> txtDemoOutput.setText("Console cleared. Select a concept above to execute demonstration.\n"));

        row2.add(btnStreams);
        row2.add(btnDatabaseMeta);
        row2.add(btnResultSetMeta);
        row2.add(btnClear);

        controlCard.add(row1);
        controlCard.add(row2);

        centerPanel.add(controlCard, BorderLayout.NORTH);

        // Output Display Card
        CardPanel outputCard = new CardPanel(12);
        outputCard.setLayout(new BorderLayout(8, 8));

        JPanel outputHeader = new JPanel(new BorderLayout());
        outputHeader.setOpaque(false);

        JLabel outputTitle = new JLabel("Demonstration Execution Console");
        outputTitle.setFont(UITheme.FONT_SUBTITLE);
        outputTitle.setForeground(UITheme.TEXT_MAIN);

        lblRunningStatus = new JLabel("Status: Idle");
        lblRunningStatus.setFont(UITheme.FONT_BOLD);
        lblRunningStatus.setForeground(UITheme.TEXT_MUTED);

        outputHeader.add(outputTitle, BorderLayout.WEST);
        outputHeader.add(lblRunningStatus, BorderLayout.EAST);
        outputCard.add(outputHeader, BorderLayout.NORTH);

        txtDemoOutput = new JTextArea();
        txtDemoOutput.setFont(UITheme.FONT_MONO);
        txtDemoOutput.setEditable(false);
        txtDemoOutput.setBackground(new Color(15, 23, 42)); // Dark console background
        txtDemoOutput.setForeground(new Color(241, 245, 249)); // Crisp light code text
        txtDemoOutput.setCaretColor(Color.WHITE);
        txtDemoOutput.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        txtDemoOutput.setText("""
                ========================================================================================
                 CHITKARA UNIVERSITY - BE CSE (AI & ML) - PROGRAMMING IN JAVA (25CSE0202)
                 Java Concepts Live Laboratory & Viva Demonstration
                ========================================================================================
                 Click any button above to execute a live demonstration of core and advanced Java
                 concepts with real memory instances, multi-threading, Stream API pipelines, and JDBC.
                ========================================================================================
                """);

        JScrollPane scrollPane = new JScrollPane(txtDemoOutput);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1));
        outputCard.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(outputCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void runCollectionsDemo() {
        setRunning("Executing Collections Framework hierarchy...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("\n>>> [DEMO 1] JAVA COLLECTIONS FRAMEWORK DEMONSTRATION (Unit II / Lab 1)\n");
            sb.append("-".repeat(84)).append("\n");

            // List Hierarchy
            sb.append("A. LIST HIERARCHY (ArrayList vs LinkedList):\n");
            Map<String, Object> listResults = CollectionsDemo.demonstrateListHierarchy();
            listResults.forEach((k, v) -> sb.append(String.format("   • %-32s : %s\n", k, v)));
            sb.append("\n");

            // Set Hierarchy
            sb.append("B. SET HIERARCHY (HashSet vs LinkedHashSet vs TreeSet):\n");
            Map<String, Object> setResults = CollectionsDemo.demonstrateSetHierarchy();
            setResults.forEach((k, v) -> sb.append(String.format("   • %-32s : %s\n", k, v)));
            sb.append("\n");

            // Map Hierarchy
            sb.append("C. MAP HIERARCHY (HashMap vs LinkedHashMap vs TreeMap):\n");
            Map<String, Object> mapResults = CollectionsDemo.demonstrateMapHierarchy();
            mapResults.forEach((k, v) -> sb.append(String.format("   • %-32s : %s\n", k, v)));
            sb.append("\n");

            // Queue Hierarchy
            sb.append("D. QUEUE HIERARCHY (FIFO Queue vs Deque vs PriorityQueue Heap):\n");
            Map<String, Object> queueResults = CollectionsDemo.demonstrateQueueHierarchy();
            queueResults.forEach((k, v) -> sb.append(String.format("   • %-32s : %s\n", k, v)));
            sb.append("\n");

            // Utilities
            sb.append("E. COLLECTIONS UTILITY METHODS (sort, binarySearch, reverse, frequency, min, max):\n");
            Map<String, Object> utilResults = CollectionsDemo.demonstrateCollectionsUtilities();
            utilResults.forEach((k, v) -> sb.append(String.format("   • %-32s : %s\n", k, v)));

            sb.append("-".repeat(84)).append("\n");
            appendLog(sb.toString());
            setIdle();
        }).start();
    }

    private void runThreadLifecycleDemo() {
        setRunning("Running Thread Lifecycle and State transitions...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("\n>>> [DEMO 2] MULTITHREADING: THREAD LIFECYCLE, STATES & CONTROL (Unit III / Lab 2, 3, 4)\n");
            sb.append("-".repeat(84)).append("\n");
            try {
                List<String> traces = ThreadLifecycleDemo.runLifecycleTrace();
                for (String trace : traces) {
                    sb.append("   [State Trace] ").append(trace).append("\n");
                }
            } catch (InterruptedException e) {
                sb.append("   Interrupted: ").append(e.getMessage()).append("\n");
            }
            sb.append("-".repeat(84)).append("\n");
            appendLog(sb.toString());
            setIdle();
        }).start();
    }

    private void runSyncDemo() {
        setRunning("Executing race condition simulation...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("\n>>> [DEMO 3] SHARED DATA & SYNCHRONIZATION: RACE CONDITIONS (Unit III / Lab 5, 6)\n");
            sb.append("-".repeat(84)).append("\n");
            try {
                int threads = 10;
                int incrementsPerThread = 5000;
                sb.append(String.format("   Spawning %d concurrent threads, each incrementing counter %d times...\n",
                        threads, incrementsPerThread));

                SynchronizationDemo.DemoResult res = SynchronizationDemo.runComparison(threads, incrementsPerThread);

                sb.append(String.format("   • Expected Final Count       : %d\n", res.expected));
                sb.append(String.format("   • Unsynchronized Final Count : %d  --> [LOST UPDATES / RACE CONDITION OBSERVED!]\n", res.unsynchronizedFinal));
                sb.append(String.format("   • Synchronized Method Count  : %d  --> [EXACT MATCH / THREAD-SAFE]\n", res.synchronizedMethodFinal));
                sb.append(String.format("   • Synchronized Block Count   : %d  --> [EXACT MATCH / THREAD-SAFE]\n", res.synchronizedBlockFinal));
            } catch (InterruptedException e) {
                sb.append("   Simulation interrupted: ").append(e.getMessage()).append("\n");
            }
            sb.append("-".repeat(84)).append("\n");
            appendLog(sb.toString());
            setIdle();
        }).start();
    }

    private void runProducerConsumerDemo() {
        setRunning("Running producer-consumer coordination...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("\n>>> [DEMO 4] INTER-THREAD COMMUNICATION: wait(), notify(), notifyAll() (Unit III / Lab 7)\n");
            sb.append("-".repeat(84)).append("\n");
            try {
                List<String> logs = ProducerConsumerDemo.runSimulation(6);
                for (String entry : logs) {
                    sb.append("   ").append(entry).append("\n");
                }
            } catch (InterruptedException e) {
                sb.append("   Interrupted: ").append(e.getMessage()).append("\n");
            }
            sb.append("-".repeat(84)).append("\n");
            appendLog(sb.toString());
            setIdle();
        }).start();
    }

    private void runStreamDemo() {
        setRunning("Evaluating Stream API intermediate and terminal operations...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("\n>>> [DEMO 5] FUNCTIONAL PROGRAMMING & STREAM API (Unit V / Lab 17, 18, 19)\n");
            sb.append("-".repeat(84)).append("\n");

            var performances = analyticsService.calculateAllPerformances();
            var students = studentService.getAllStudents();

            // 1. filter() & count()
            long passedCount = performances.stream().filter(com.studentanalytics.model.StudentPerformance::isPassed).count();
            sb.append(String.format("   • filter(isPassed).count()                      : %d passed students\n", passedCount));

            // 2. map() & distinct() & sorted()
            List<String> distinctSections = StreamAnalytics.getDistinctSections(students);
            sb.append(String.format("   • map(getSection).distinct().sorted()          : %s\n", distinctSections));

            // 3. Collectors.joining()
            String topNames = StreamAnalytics.formatTopStudentNames(performances, 3);
            sb.append(String.format("   • map().limit(3).collect(joining())            : %s\n", topNames));

            // 4. Collectors.groupingBy() & counting()
            Map<String, Long> gradeCounts = StreamAnalytics.countStudentsByGrade(performances);
            sb.append(String.format("   • collect(groupingBy(grade, counting()))       : %s\n", gradeCounts));

            // 5. Collectors.partitioningBy()
            Map<Boolean, List<com.studentanalytics.model.StudentPerformance>> partitioned = StreamAnalytics.partitionPassedFailed(performances);
            sb.append(String.format("   • collect(partitioningBy(isPassed))            : True=%d, False=%d\n",
                    partitioned.get(true).size(), partitioned.get(false).size()));

            // 6. reduce()
            double totalMarksReduce = StreamAnalytics.calculateTotalMarksUsingReduce(performances);
            sb.append(String.format("   • map().reduce(0.0, Double::sum)               : %.2f\n", totalMarksReduce));

            // 7. Loop vs Stream comparison
            double avgLoop = StreamAnalytics.calculateAverageWithLoop(performances);
            double avgStream = StreamAnalytics.calculateAverageWithStream(performances);
            sb.append(String.format("   • Conventional Loop Average                    : %.2f%%\n", avgLoop));
            sb.append(String.format("   • Stream API mapToDouble().average()           : %.2f%%\n", avgStream));

            sb.append("-".repeat(84)).append("\n");
            appendLog(sb.toString());
            setIdle();
        }).start();
    }

    private void runDatabaseMetaDemo() {
        setRunning("Querying JDBC DatabaseMetaData...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("\n>>> [DEMO 6] JDBC DatabaseMetaData INSPECTOR (Unit IV / Lab 15)\n");
            sb.append("-".repeat(84)).append("\n");

            Map<String, Object> meta = DatabaseManager.getInstance().getDatabaseMetaDataDetails();
            meta.forEach((k, v) -> sb.append(String.format("   • %-26s : %s\n", k, v)));

            sb.append("-".repeat(84)).append("\n");
            appendLog(sb.toString());
            setIdle();
        }).start();
    }

    private void runResultSetMetaDemo() {
        setRunning("Querying JDBC ResultSetMetaData...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("\n>>> [DEMO 7] JDBC ResultSetMetaData INSPECTOR (Unit IV / Lab 15)\n");
            sb.append("-".repeat(84)).append("\n");
            sb.append("   SQL Query: SELECT * FROM students\n");

            List<Map<String, String>> cols = DatabaseManager.getInstance().inspectQueryMetaData("SELECT * FROM students");
            for (Map<String, String> col : cols) {
                sb.append(String.format("   Column #%-2s [%-14s] -> Type: %-12s Nullable: %-4s DisplaySize: %s\n",
                        col.get("Index"), col.get("Column Name"), col.get("Type Name"), col.get("Nullable"), col.get("Precision/Display Size")));
            }

            sb.append("-".repeat(84)).append("\n");
            appendLog(sb.toString());
            setIdle();
        }).start();
    }

    private void appendLog(String text) {
        SwingUtilities.invokeLater(() -> {
            txtDemoOutput.append(text);
            txtDemoOutput.setCaretPosition(txtDemoOutput.getDocument().getLength());
        });
    }

    private void setRunning(String msg) {
        SwingUtilities.invokeLater(() -> {
            lblRunningStatus.setText("Status: " + msg);
            lblRunningStatus.setForeground(UITheme.PRIMARY_BLUE);
        });
    }

    private void setIdle() {
        SwingUtilities.invokeLater(() -> {
            lblRunningStatus.setText("Status: Completed / Idle");
            lblRunningStatus.setForeground(UITheme.SUCCESS_GREEN);
        });
    }
}
