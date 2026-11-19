package com.studentanalytics.ui;

import com.studentanalytics.exception.InvalidMarksException;
import com.studentanalytics.model.Mark;
import com.studentanalytics.model.Student;
import com.studentanalytics.model.Subject;
import com.studentanalytics.service.MarksService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.service.SubjectService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.ModernTable;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Vector;

/**
 * Management panel for entering, updating, viewing marks and inspecting
 * the multi-dimensional student-subject marks matrix.
 */
public class MarksManagementPanel extends JPanel {

    private final StudentService studentService;
    private final SubjectService subjectService;
    private final MarksService marksService;
    private final Runnable onDataChangedCallback;

    // Selection controls
    private JComboBox<StudentComboItem> cmbStudents;
    private JComboBox<SubjectComboItem> cmbSubjects;
    private JTextField txtScore;
    private JCheckBox chkAbsent;
    private JTextField txtRemarks;
    private JLabel lblMaxMarksIndicator;

    // Table Matrix View
    private ModernTable marksMatrixTable;
    private DefaultTableModel matrixTableModel;

    private static class StudentComboItem {
        final Student student;
        StudentComboItem(Student s) { this.student = s; }
        @Override public String toString() { return student.getRollNumber() + " - " + student.getName() + " (" + student.getSection() + ")"; }
    }

    private static class SubjectComboItem {
        final Subject subject;
        SubjectComboItem(Subject s) { this.subject = s; }
        @Override public String toString() { return subject.getCode() + " - " + subject.getName() + " (Max: " + subject.getMaxMarks() + ")"; }
    }

    public MarksManagementPanel(StudentService studentService, SubjectService subjectService, MarksService marksService, Runnable onDataChangedCallback) {
        this.studentService = studentService;
        this.subjectService = subjectService;
        this.marksService = marksService;
        this.onDataChangedCallback = onDataChangedCallback;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        refreshDropdowns();
        refreshMatrixTable();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Academic Marks Entry & Score Matrix");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Enter, validate, and update subject marks; manage absenteeism and missing scores.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center Content: Top Entry Form Card + Bottom Matrix Card ---
        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setOpaque(false);

        // Entry Form Card
        CardPanel entryCard = new CardPanel(12);
        entryCard.setLayout(new BorderLayout(10, 10));

        JLabel entryTitle = new JLabel("Record / Update Mark");
        entryTitle.setFont(UITheme.FONT_SUBTITLE);
        entryTitle.setForeground(UITheme.TEXT_MAIN);
        entryCard.add(entryTitle, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridLayout(2, 4, 12, 8));
        formGrid.setOpaque(false);

        cmbStudents = new JComboBox<>();
        cmbSubjects = new JComboBox<>();
        cmbSubjects.addActionListener(e -> updateMaxMarksLabel());

        txtScore = new JTextField();
        chkAbsent = new JCheckBox("Student Absent");
        chkAbsent.setFont(UITheme.FONT_BOLD);
        chkAbsent.setForeground(UITheme.DANGER_RED);
        chkAbsent.addActionListener(e -> {
            txtScore.setEnabled(!chkAbsent.isSelected());
            if (chkAbsent.isSelected()) {
                txtScore.setText("");
            }
        });

        txtRemarks = new JTextField();
        lblMaxMarksIndicator = new JLabel("Max: 100.0");
        lblMaxMarksIndicator.setFont(UITheme.FONT_SMALL);
        lblMaxMarksIndicator.setForeground(UITheme.TEXT_MUTED);

        formGrid.add(createLabeledPanel("Select Student:", cmbStudents));
        formGrid.add(createLabeledPanel("Select Subject:", cmbSubjects));
        formGrid.add(createLabeledPanel("Score Obtained:", txtScore));
        formGrid.add(createLabeledPanel("Attendance:", chkAbsent));
        formGrid.add(createLabeledPanel("Remarks / Notes:", txtRemarks));
        formGrid.add(createLabeledPanel("Max Marks Constraint:", lblMaxMarksIndicator));

        entryCard.add(formGrid, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnRow.setOpaque(false);

        ModernButton btnLoadMark = new ModernButton("Load Existing Mark", ModernButton.ButtonType.SECONDARY);
        btnLoadMark.addActionListener(e -> handleLoadExistingMark());

        ModernButton btnSaveMark = new ModernButton("Save Mark Record", ModernButton.ButtonType.PRIMARY);
        btnSaveMark.addActionListener(e -> handleSaveMark());

        ModernButton btnDeleteMark = new ModernButton("Delete Mark", ModernButton.ButtonType.DANGER);
        btnDeleteMark.addActionListener(e -> handleDeleteMark());

        btnRow.add(btnLoadMark);
        btnRow.add(btnSaveMark);
        btnRow.add(btnDeleteMark);

        entryCard.add(btnRow, BorderLayout.SOUTH);
        centerPanel.add(entryCard, BorderLayout.NORTH);

        // Matrix View Card
        CardPanel matrixCard = new CardPanel(12);
        matrixCard.setLayout(new BorderLayout(8, 8));

        JPanel matrixHeader = new JPanel(new BorderLayout());
        matrixHeader.setOpaque(false);
        JLabel matrixTitle = new JLabel("Multi-Dimensional Class Marks Matrix (All Subjects)");
        matrixTitle.setFont(UITheme.FONT_SUBTITLE);
        matrixTitle.setForeground(UITheme.TEXT_MAIN);

        ModernButton btnRefreshMatrix = new ModernButton("Refresh Matrix", ModernButton.ButtonType.SECONDARY);
        btnRefreshMatrix.addActionListener(e -> refreshMatrixTable());

        matrixHeader.add(matrixTitle, BorderLayout.WEST);
        matrixHeader.add(btnRefreshMatrix, BorderLayout.EAST);
        matrixCard.add(matrixHeader, BorderLayout.NORTH);

        matrixTableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        marksMatrixTable = new ModernTable(matrixTableModel);
        matrixCard.add(marksMatrixTable.createScrollPane(), BorderLayout.CENTER);

        centerPanel.add(matrixCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createLabeledPanel(String labelText, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(2, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(labelText);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_MAIN);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void updateMaxMarksLabel() {
        SubjectComboItem subItem = (SubjectComboItem) cmbSubjects.getSelectedItem();
        if (subItem != null) {
            lblMaxMarksIndicator.setText(String.format("Max: %.1f | Passing: %.1f",
                    subItem.subject.getMaxMarks(), subItem.subject.getPassingMarks()));
        }
    }

    private void handleLoadExistingMark() {
        StudentComboItem stuItem = (StudentComboItem) cmbStudents.getSelectedItem();
        SubjectComboItem subItem = (SubjectComboItem) cmbSubjects.getSelectedItem();
        if (stuItem == null || subItem == null) return;

        var opt = marksService.getMark(stuItem.student.getStudentId(), subItem.subject.getSubjectId());
        if (opt.isPresent()) {
            Mark m = opt.get();
            if (m.isAbsent()) {
                chkAbsent.setSelected(true);
                txtScore.setText("");
                txtScore.setEnabled(false);
            } else {
                chkAbsent.setSelected(false);
                txtScore.setEnabled(true);
                txtScore.setText(m.getScore() != null ? String.valueOf(m.getScore()) : "");
            }
            txtRemarks.setText(m.getRemarks());
        } else {
            chkAbsent.setSelected(false);
            txtScore.setEnabled(true);
            txtScore.setText("");
            txtRemarks.setText("");
            JOptionPane.showMessageDialog(this, "No mark entered yet for this student & subject.", "Pending Record", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleSaveMark() {
        StudentComboItem stuItem = (StudentComboItem) cmbStudents.getSelectedItem();
        SubjectComboItem subItem = (SubjectComboItem) cmbSubjects.getSelectedItem();

        if (stuItem == null || subItem == null) {
            JOptionPane.showMessageDialog(this, "Please select both a student and a subject.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean isAbsent = chkAbsent.isSelected();
            Double score = null;
            if (!isAbsent) {
                String scoreStr = txtScore.getText().trim();
                if (scoreStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid numeric score or mark the student as absent.", "Input Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                score = Double.parseDouble(scoreStr);
            }

            String remarks = txtRemarks.getText().trim();

            marksService.recordMark(stuItem.student.getStudentId(), subItem.subject.getSubjectId(), score, isAbsent, remarks);

            JOptionPane.showMessageDialog(this,
                    "Mark recorded successfully for " + stuItem.student.getName() + " in " + subItem.subject.getCode() + "!",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);

            refreshMatrixTable();
            notifyDataChanged();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Score must be a valid numeric value.", "Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidMarksException ime) {
            JOptionPane.showMessageDialog(this, ime.getMessage(), "Invalid Marks", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteMark() {
        StudentComboItem stuItem = (StudentComboItem) cmbStudents.getSelectedItem();
        SubjectComboItem subItem = (SubjectComboItem) cmbSubjects.getSelectedItem();
        if (stuItem == null || subItem == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete mark for " + stuItem.student.getName() + " in " + subItem.subject.getCode() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            marksService.deleteMark(stuItem.student.getStudentId(), subItem.subject.getSubjectId());
            txtScore.setText("");
            chkAbsent.setSelected(false);
            txtRemarks.setText("");
            refreshMatrixTable();
            notifyDataChanged();
        }
    }

    public void refreshDropdowns() {
        cmbStudents.removeAllItems();
        List<Student> students = studentService.getAllStudents();
        for (Student s : students) {
            cmbStudents.addItem(new StudentComboItem(s));
        }

        cmbSubjects.removeAllItems();
        List<Subject> subjects = subjectService.getAllSubjects();
        for (Subject sub : subjects) {
            cmbSubjects.addItem(new SubjectComboItem(sub));
        }
        updateMaxMarksLabel();
    }

    public void refreshMatrixTable() {
        List<Student> students = studentService.getAllStudents();
        List<Subject> subjects = subjectService.getAllSubjects();
        Map<Integer, Map<Integer, Mark>> matrix = marksService.getAllMarksMatrix();

        // Columns: Roll, Name, Section, [Subject Codes...], Total Marks
        Vector<String> colNames = new Vector<>();
        colNames.add("Roll Number");
        colNames.add("Student Name");
        colNames.add("Section");
        for (Subject sub : subjects) {
            colNames.add(sub.getCode() + " (" + sub.getMaxMarks() + ")");
        }
        colNames.add("Total Score");

        Vector<Vector<Object>> data = new Vector<>();
        for (Student s : students) {
            Vector<Object> row = new Vector<>();
            row.add(s.getRollNumber());
            row.add(s.getName());
            row.add(s.getSection());

            double total = 0.0;
            Map<Integer, Mark> subMarks = matrix.getOrDefault(s.getStudentId(), Map.of());

            for (Subject sub : subjects) {
                Mark m = subMarks.get(sub.getSubjectId());
                if (m != null) {
                    if (m.isAbsent()) {
                        row.add("ABSENT");
                    } else if (m.hasNumericScore()) {
                        row.add(String.format("%.1f", m.getScore()));
                        total += m.getScore();
                    } else {
                        row.add("-");
                    }
                } else {
                    row.add("-");
                }
            }
            row.add(String.format("%.1f", total));
            data.add(row);
        }

        matrixTableModel.setDataVector(data, colNames);
    }

    private void notifyDataChanged() {
        if (onDataChangedCallback != null) {
            onDataChangedCallback.run();
        }
    }
}
