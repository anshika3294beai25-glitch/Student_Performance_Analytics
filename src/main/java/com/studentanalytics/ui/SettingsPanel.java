package com.studentanalytics.ui;

import com.studentanalytics.database.DatabaseConfig;
import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.demo.SampleDataGenerator;
import com.studentanalytics.model.GradingScale;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Settings and Configuration panel.
 * Allows toggling between embedded H2 demo database and external MySQL,
 * configuring academic grading scale thresholds, and resetting sample records.
 */
public class SettingsPanel extends JPanel {

    private final AnalyticsService analyticsService;
    private final SampleDataGenerator sampleDataGenerator;
    private final Runnable onConfigChangedCallback;

    // Database fields
    private JLabel lblCurrentDbMode;
    private JTextField txtMysqlHost;
    private JTextField txtMysqlPort;
    private JTextField txtMysqlDb;
    private JTextField txtMysqlUser;
    private JPasswordField txtMysqlPass;

    // Grading fields
    private JTextField txtMinAPlus;
    private JTextField txtMinA;
    private JTextField txtMinB;
    private JTextField txtMinC;
    private JTextField txtMinD;

    public SettingsPanel(AnalyticsService analyticsService, SampleDataGenerator sampleDataGenerator, Runnable onConfigChangedCallback) {
        this.analyticsService = analyticsService;
        this.sampleDataGenerator = sampleDataGenerator;
        this.onConfigChangedCallback = onConfigChangedCallback;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        loadCurrentSettings();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("System Settings & Database Preferences");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Manage persistence mode (H2 / MySQL), configure evaluation grading rules, and manage demo datasets.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center Scrollable Layout ---
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // 1. Database Configuration Card
        CardPanel dbCard = new CardPanel(12);
        dbCard.setLayout(new BorderLayout(12, 12));

        JLabel dbTitle = new JLabel("Database Persistence & Mode Switching");
        dbTitle.setFont(UITheme.FONT_SUBTITLE);
        dbTitle.setForeground(UITheme.TEXT_MAIN);
        dbCard.add(dbTitle, BorderLayout.NORTH);

        JPanel dbBody = new JPanel(new GridLayout(6, 2, 8, 8));
        dbBody.setOpaque(false);

        lblCurrentDbMode = new JLabel();
        lblCurrentDbMode.setFont(UITheme.FONT_BOLD);

        txtMysqlHost = new JTextField("localhost");
        txtMysqlPort = new JTextField("3306");
        txtMysqlDb = new JTextField("student_analytics_db");
        txtMysqlUser = new JTextField("root");
        txtMysqlPass = new JPasswordField("");

        dbBody.add(createPropLabel("Active Database Mode:"));
        dbBody.add(lblCurrentDbMode);
        dbBody.add(createPropLabel("MySQL Server Host:"));
        dbBody.add(txtMysqlHost);
        dbBody.add(createPropLabel("MySQL Port:"));
        dbBody.add(txtMysqlPort);
        dbBody.add(createPropLabel("Database Name:"));
        dbBody.add(txtMysqlDb);
        dbBody.add(createPropLabel("Username:"));
        dbBody.add(txtMysqlUser);
        dbBody.add(createPropLabel("Password:"));
        dbBody.add(txtMysqlPass);

        dbCard.add(dbBody, BorderLayout.CENTER);

        JPanel dbBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        dbBtns.setOpaque(false);

        ModernButton btnUseH2 = new ModernButton("Switch to Embedded H2 Mode (Zero-Config)", ModernButton.ButtonType.PRIMARY);
        btnUseH2.addActionListener(e -> handleSwitchToH2());

        ModernButton btnUseMysql = new ModernButton("Connect to MySQL Server", ModernButton.ButtonType.SECONDARY);
        btnUseMysql.addActionListener(e -> handleSwitchToMysql());

        dbBtns.add(btnUseH2);
        dbBtns.add(btnUseMysql);
        dbCard.add(dbBtns, BorderLayout.SOUTH);

        mainContent.add(dbCard);
        mainContent.add(Box.createVerticalStrut(16));

        // 2. Grading Scale Card
        CardPanel gradeCard = new CardPanel(12);
        gradeCard.setLayout(new BorderLayout(12, 12));

        JLabel gradeTitle = new JLabel("Academic Grading Scale Thresholds (Configurable Project Rules)");
        gradeTitle.setFont(UITheme.FONT_SUBTITLE);
        gradeTitle.setForeground(UITheme.TEXT_MAIN);
        gradeCard.add(gradeTitle, BorderLayout.NORTH);

        JPanel gradeBody = new JPanel(new GridLayout(5, 2, 8, 8));
        gradeBody.setOpaque(false);

        txtMinAPlus = new JTextField("90.0");
        txtMinA = new JTextField("80.0");
        txtMinB = new JTextField("70.0");
        txtMinC = new JTextField("60.0");
        txtMinD = new JTextField("50.0");

        gradeBody.add(createPropLabel("Grade A+ Minimum Percentage (%):")); gradeBody.add(txtMinAPlus);
        gradeBody.add(createPropLabel("Grade A Minimum Percentage (%):"));  gradeBody.add(txtMinA);
        gradeBody.add(createPropLabel("Grade B Minimum Percentage (%):"));  gradeBody.add(txtMinB);
        gradeBody.add(createPropLabel("Grade C Minimum Percentage (%):"));  gradeBody.add(txtMinC);
        gradeBody.add(createPropLabel("Grade D Minimum (Pass) (%):"));      gradeBody.add(txtMinD);

        gradeCard.add(gradeBody, BorderLayout.CENTER);

        JPanel gradeBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        gradeBtns.setOpaque(false);

        ModernButton btnSaveGrade = new ModernButton("Save Grading Scale", ModernButton.ButtonType.PRIMARY);
        btnSaveGrade.addActionListener(e -> handleSaveGradingScale());

        ModernButton btnResetGrade = new ModernButton("Reset Defaults", ModernButton.ButtonType.SECONDARY);
        btnResetGrade.addActionListener(e -> {
            analyticsService.setGradingScale(new GradingScale());
            loadCurrentSettings();
            JOptionPane.showMessageDialog(this, "Grading scale reset to default values.", "Reset", JOptionPane.INFORMATION_MESSAGE);
            if (onConfigChangedCallback != null) onConfigChangedCallback.run();
        });

        gradeBtns.add(btnSaveGrade);
        gradeBtns.add(btnResetGrade);
        gradeCard.add(gradeBtns, BorderLayout.SOUTH);

        mainContent.add(gradeCard);
        mainContent.add(Box.createVerticalStrut(16));

        // 3. Demo Data Management Card
        CardPanel demoCard = new CardPanel(12);
        demoCard.setLayout(new BorderLayout(12, 12));

        JLabel demoTitle = new JLabel("Sample Data Management");
        demoTitle.setFont(UITheme.FONT_SUBTITLE);
        demoTitle.setForeground(UITheme.TEXT_MAIN);
        demoCard.add(demoTitle, BorderLayout.NORTH);

        JLabel demoDesc = new JLabel("<html>Populate or refresh 18 realistic sample student records across Sections A, B, and C with comprehensive subject scores for evaluation and testing.</html>");
        demoDesc.setFont(UITheme.FONT_REGULAR);
        demoDesc.setForeground(UITheme.TEXT_MUTED);
        demoCard.add(demoDesc, BorderLayout.CENTER);

        JPanel demoBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        demoBtns.setOpaque(false);

        ModernButton btnSeed = new ModernButton("Seed / Reset Sample Academic Data", ModernButton.ButtonType.SUCCESS);
        btnSeed.addActionListener(e -> handleSeedDemoData());

        demoBtns.add(btnSeed);
        demoCard.add(demoBtns, BorderLayout.SOUTH);

        mainContent.add(demoCard);

        JScrollPane scroll = new JScrollPane(mainContent);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    private JLabel createPropLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_MAIN);
        return l;
    }

    public void loadCurrentSettings() {
        DatabaseConfig.DatabaseMode mode = DatabaseManager.getInstance().getConfig().getCurrentMode();
        lblCurrentDbMode.setText(mode.getDisplayName());
        lblCurrentDbMode.setForeground(mode == DatabaseConfig.DatabaseMode.H2 ? UITheme.PRIMARY_BLUE : UITheme.SUCCESS_GREEN);

        GradingScale scale = analyticsService.getGradingScale();
        txtMinAPlus.setText(String.valueOf(scale.getMinAPlus()));
        txtMinA.setText(String.valueOf(scale.getMinA()));
        txtMinB.setText(String.valueOf(scale.getMinB()));
        txtMinC.setText(String.valueOf(scale.getMinC()));
        txtMinD.setText(String.valueOf(scale.getMinD()));
    }

    private void handleSwitchToH2() {
        boolean ok = DatabaseManager.getInstance().switchMode(DatabaseConfig.DatabaseMode.H2);
        if (ok) {
            loadCurrentSettings();
            JOptionPane.showMessageDialog(this,
                    "Switched to Embedded H2 Demo Database successfully!\nZero external configuration required.",
                    "Database Mode Changed", JOptionPane.INFORMATION_MESSAGE);
            if (onConfigChangedCallback != null) onConfigChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Could not initialize H2 database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSwitchToMysql() {
        try {
            String host = txtMysqlHost.getText().trim();
            int port = Integer.parseInt(txtMysqlPort.getText().trim());
            String db = txtMysqlDb.getText().trim();
            String user = txtMysqlUser.getText().trim();
            String pass = new String(txtMysqlPass.getPassword());

            DatabaseManager.getInstance().getConfig().setMySqlConfig(host, port, db, user, pass);
            boolean ok = DatabaseManager.getInstance().switchMode(DatabaseConfig.DatabaseMode.MYSQL);

            if (ok) {
                loadCurrentSettings();
                JOptionPane.showMessageDialog(this,
                        "Connected to MySQL Server (" + host + ":" + port + "/" + db + ") successfully!",
                        "MySQL Connected", JOptionPane.INFORMATION_MESSAGE);
                if (onConfigChangedCallback != null) onConfigChangedCallback.run();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Could not connect to MySQL Server.\nPlease verify credentials, server status, or use Embedded H2 mode.",
                        "Connection Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Port must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSaveGradingScale() {
        try {
            double aPlus = Double.parseDouble(txtMinAPlus.getText().trim());
            double a = Double.parseDouble(txtMinA.getText().trim());
            double b = Double.parseDouble(txtMinB.getText().trim());
            double c = Double.parseDouble(txtMinC.getText().trim());
            double d = Double.parseDouble(txtMinD.getText().trim());

            GradingScale scale = new GradingScale(aPlus, a, b, c, d);
            analyticsService.setGradingScale(scale);

            JOptionPane.showMessageDialog(this, "Grading scale updated successfully!\nAll student grades and GPA values have been recalculated.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            if (onConfigChangedCallback != null) onConfigChangedCallback.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error in scale configuration:\n" + ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSeedDemoData() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Seed realistic academic sample records into the active database?",
                "Confirm Seed Data", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            sampleDataGenerator.seedDemoData();
            JOptionPane.showMessageDialog(this, "Sample student and marks data seeded successfully!", "Seeded", JOptionPane.INFORMATION_MESSAGE);
            if (onConfigChangedCallback != null) onConfigChangedCallback.run();
        }
    }
}
