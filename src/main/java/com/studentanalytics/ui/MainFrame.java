package com.studentanalytics.ui;

import com.studentanalytics.database.DatabaseConfig;
import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.demo.SampleDataGenerator;
import com.studentanalytics.service.*;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main application desktop window.
 * Features:
 * - Modern navy blue sidebar navigation with active highlight.
 * - Dynamic CardLayout view switching.
 * - Persistent active database status indicator (H2 Demo / MySQL).
 * - Responsive sizing and clean visual hierarchy.
 */
public class MainFrame extends JFrame {

    private final StudentService studentService;
    private final SubjectService subjectService;
    private final MarksService marksService;
    private final AnalyticsService analyticsService;
    private final ReportService reportService;
    private final SampleDataGenerator sampleDataGenerator;

    // View panels
    private CardLayout cardLayout;
    private JPanel cardsPanel;

    private DashboardPanel dashboardPanel;
    private StudentManagementPanel studentPanel;
    private SubjectManagementPanel subjectPanel;
    private MarksManagementPanel marksPanel;
    private StudentRankingsPanel rankingsPanel;
    private PerformanceAnalyticsPanel analyticsPanel;
    private StudentComparisonPanel comparisonPanel;
    private ReportsPanel reportsPanel;
    private JavaConceptsDemoPanel conceptsPanel;
    private SettingsPanel settingsPanel;

    // Sidebar navigation buttons
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private String currentView = "DASHBOARD";

    // Header & Status bar widgets
    private JLabel lblDbModeBadge;
    private JLabel lblFooterStats;

    public MainFrame() {
        super("Student Performance Analytics Tool - Chitkara University");

        // Initialize Services
        this.studentService = new StudentService();
        this.subjectService = new SubjectService();
        this.marksService = new MarksService(studentService, subjectService);
        this.analyticsService = new AnalyticsService(studentService, subjectService, marksService);
        this.reportService = new ReportService(analyticsService, subjectService);
        this.sampleDataGenerator = new SampleDataGenerator(studentService, subjectService, marksService);

        // Ensure database has demo data if running for first time
        sampleDataGenerator.seedDemoDataIfEmpty();

        initFrame();
    }

    private void initFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null); // center on screen

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // --- Sidebar Navigation ---
        JPanel sidebar = createSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // --- Main Content Area (Header + Dynamic Cards + Footer) ---
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setOpaque(false);

        // Header
        JPanel topHeader = createTopHeader();
        mainArea.add(topHeader, BorderLayout.NORTH);

        // CardLayout Panel
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setOpaque(false);

        // Instantiate view panels
        dashboardPanel = new DashboardPanel(analyticsService, reportService, this::navigateTo);
        studentPanel = new StudentManagementPanel(studentService, this::handleDataChanged);
        subjectPanel = new SubjectManagementPanel(subjectService, this::handleDataChanged);
        marksPanel = new MarksManagementPanel(studentService, subjectService, marksService, this::handleDataChanged);
        rankingsPanel = new StudentRankingsPanel(analyticsService, subjectService, reportService);
        analyticsPanel = new PerformanceAnalyticsPanel(analyticsService, subjectService);
        comparisonPanel = new StudentComparisonPanel(studentService, subjectService, analyticsService);
        reportsPanel = new ReportsPanel(reportService, studentService);
        conceptsPanel = new JavaConceptsDemoPanel(studentService, analyticsService);
        settingsPanel = new SettingsPanel(analyticsService, sampleDataGenerator, this::handleConfigChanged);

        cardsPanel.add(dashboardPanel, "DASHBOARD");
        cardsPanel.add(studentPanel, "STUDENT_MANAGEMENT");
        cardsPanel.add(subjectPanel, "SUBJECT_MANAGEMENT");
        cardsPanel.add(marksPanel, "MARKS_MANAGEMENT");
        cardsPanel.add(rankingsPanel, "RANKINGS");
        cardsPanel.add(analyticsPanel, "ANALYTICS");
        cardsPanel.add(comparisonPanel, "COMPARISON");
        cardsPanel.add(reportsPanel, "REPORTS");
        cardsPanel.add(conceptsPanel, "JAVA_CONCEPTS");
        cardsPanel.add(settingsPanel, "SETTINGS");

        mainArea.add(cardsPanel, BorderLayout.CENTER);

        // Footer / Status bar
        JPanel footer = createFooter();
        mainArea.add(footer, BorderLayout.SOUTH);

        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);

        // Default view
        navigateTo("DASHBOARD");
        updateFooterStats();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UITheme.NAVY_SIDEBAR);

        // Brand Title
        JPanel brandPanel = new JPanel(new BorderLayout(8, 4));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));

        JLabel brandTitle = new JLabel("Academic Analytics");
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("Chitkara University • 25CSE0202");
        brandSub.setFont(UITheme.FONT_SMALL);
        brandSub.setForeground(UITheme.TEXT_LIGHT);

        brandPanel.add(brandTitle, BorderLayout.NORTH);
        brandPanel.add(brandSub, BorderLayout.SOUTH);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Navigation Items List
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));

        addNavItem(navList, "DASHBOARD", "📊  Dashboard");
        addNavItem(navList, "STUDENT_MANAGEMENT", "👥  Student Management");
        addNavItem(navList, "SUBJECT_MANAGEMENT", "📚  Subject Management");
        addNavItem(navList, "MARKS_MANAGEMENT", "📝  Marks Management");
        addNavItem(navList, "RANKINGS", "🏆  Student Rankings");
        addNavItem(navList, "ANALYTICS", "📈  Performance Analytics");
        addNavItem(navList, "COMPARISON", "⚖️  Student Comparison");
        addNavItem(navList, "REPORTS", "📄  Reports Center");
        addNavItem(navList, "JAVA_CONCEPTS", "☕  Java CHO Lab");
        addNavItem(navList, "SETTINGS", "⚙️  Settings & DB");

        JScrollPane scrollNav = new JScrollPane(navList);
        scrollNav.setBorder(null);
        scrollNav.setOpaque(false);
        scrollNav.getViewport().setOpaque(false);
        sidebar.add(scrollNav, BorderLayout.CENTER);

        // Sidebar Footer (Team badge)
        JPanel teamPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        teamPanel.setOpaque(false);
        teamPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 14, 16));

        JLabel teamLbl = new JLabel("Team 4 - B.E. CSE (AI & ML)");
        teamLbl.setFont(UITheme.FONT_SMALL);
        teamLbl.setForeground(UITheme.TEXT_LIGHT);

        JLabel dateLbl = new JLabel("Evaluation: 25 Nov 2026");
        dateLbl.setFont(UITheme.FONT_SMALL);
        dateLbl.setForeground(new Color(148, 163, 184));

        teamPanel.add(teamLbl);
        teamPanel.add(dateLbl);
        sidebar.add(teamPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavItem(JPanel container, String key, String title) {
        NavButton btn = new NavButton(title, () -> navigateTo(key));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private JPanel createTopHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.CARD_BORDER),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)
        ));

        // Course subtitle
        JLabel lblCourse = new JLabel("Programming in Java (25CSE0202) • Chitkara University Institute of Engineering & Technology");
        lblCourse.setFont(UITheme.FONT_REGULAR);
        lblCourse.setForeground(UITheme.TEXT_MUTED);

        // Right side: Database Mode Badge + Quick Refresh
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);

        lblDbModeBadge = new JLabel();
        lblDbModeBadge.setFont(UITheme.FONT_SMALL);
        lblDbModeBadge.setOpaque(true);
        lblDbModeBadge.setBackground(UITheme.BLUE_LIGHT);
        lblDbModeBadge.setForeground(UITheme.PRIMARY_BLUE);
        lblDbModeBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254), 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        updateDbBadge();

        ModernButton btnRefresh = new ModernButton("⟳ Refresh", ModernButton.ButtonType.SECONDARY);
        btnRefresh.setFont(UITheme.FONT_SMALL);
        btnRefresh.addActionListener(e -> handleDataChanged());

        rightHeader.add(lblDbModeBadge);
        rightHeader.add(btnRefresh);

        header.add(lblCourse, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        return header;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.CARD_BORDER),
                BorderFactory.createEmptyBorder(6, 24, 6, 24)
        ));

        lblFooterStats = new JLabel("Loading statistics...");
        lblFooterStats.setFont(UITheme.FONT_SMALL);
        lblFooterStats.setForeground(UITheme.TEXT_MUTED);

        JLabel lblCopyright = new JLabel("Java 21 LTS • Swing Desktop • JDBC & H2/MySQL Architecture");
        lblCopyright.setFont(UITheme.FONT_SMALL);
        lblCopyright.setForeground(UITheme.TEXT_MUTED);

        footer.add(lblFooterStats, BorderLayout.WEST);
        footer.add(lblCopyright, BorderLayout.EAST);

        return footer;
    }

    public void navigateTo(String viewKey) {
        this.currentView = viewKey;
        cardLayout.show(cardsPanel, viewKey);

        // Update nav button selection
        navButtons.forEach((k, btn) -> btn.setActive(k.equals(viewKey)));

        // Specific refreshes when switching
        switch (viewKey) {
            case "DASHBOARD" -> dashboardPanel.refreshData();
            case "STUDENT_MANAGEMENT" -> studentPanel.refreshTable();
            case "SUBJECT_MANAGEMENT" -> subjectPanel.refreshTable();
            case "MARKS_MANAGEMENT" -> {
                marksPanel.refreshDropdowns();
                marksPanel.refreshMatrixTable();
            }
            case "RANKINGS" -> rankingsPanel.refreshRankings();
            case "ANALYTICS" -> analyticsPanel.refreshAnalytics();
            case "COMPARISON" -> comparisonPanel.refreshDropdowns();
            case "REPORTS" -> reportsPanel.refreshStudents();
            case "SETTINGS" -> settingsPanel.loadCurrentSettings();
        }

        updateFooterStats();
    }

    private void handleDataChanged() {
        dashboardPanel.refreshData();
        studentPanel.refreshTable();
        subjectPanel.refreshTable();
        marksPanel.refreshDropdowns();
        marksPanel.refreshMatrixTable();
        rankingsPanel.refreshRankings();
        analyticsPanel.refreshAnalytics();
        comparisonPanel.refreshDropdowns();
        reportsPanel.refreshStudents();
        updateFooterStats();
    }

    private void handleConfigChanged() {
        updateDbBadge();
        handleDataChanged();
    }

    private void updateDbBadge() {
        DatabaseConfig.DatabaseMode mode = DatabaseManager.getInstance().getConfig().getCurrentMode();
        lblDbModeBadge.setText("● Active DB: " + mode.getDisplayName());
        if (mode == DatabaseConfig.DatabaseMode.H2) {
            lblDbModeBadge.setForeground(UITheme.PRIMARY_BLUE);
            lblDbModeBadge.setBackground(UITheme.BLUE_LIGHT);
        } else {
            lblDbModeBadge.setForeground(new Color(5, 150, 105));
            lblDbModeBadge.setBackground(new Color(236, 253, 245));
        }
    }

    private void updateFooterStats() {
        long students = studentService.getTotalStudentCount();
        long subjects = subjectService.getTotalSubjectCount();
        lblFooterStats.setText(String.format("Enrolled Students: %d  |  Academic Subjects: %d  |  Active Mode: %s",
                students, subjects, DatabaseManager.getInstance().getConfig().getCurrentMode().name()));
    }

    /**
     * Custom sidebar navigation button with hover and active states.
     */
    private static class NavButton extends JPanel {
        private final JLabel label;
        private boolean isActive = false;
        private boolean isHovered = false;

        public NavButton(String text, Runnable onClick) {
            setLayout(new BorderLayout());
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

            label = new JLabel(text);
            label.setFont(UITheme.FONT_REGULAR);
            label.setForeground(UITheme.TEXT_LIGHT);
            add(label, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    onClick.run();
                }
            });
        }

        public void setActive(boolean active) {
            this.isActive = active;
            label.setFont(active ? UITheme.FONT_BOLD : UITheme.FONT_REGULAR);
            label.setForeground(active ? Color.WHITE : UITheme.TEXT_LIGHT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAntiAliasing(g2);

            if (isActive) {
                g2.setColor(UITheme.NAVY_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            } else if (isHovered) {
                g2.setColor(UITheme.NAVY_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
