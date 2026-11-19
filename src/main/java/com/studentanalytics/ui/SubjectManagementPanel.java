package com.studentanalytics.ui;

import com.studentanalytics.model.Subject;
import com.studentanalytics.service.SubjectService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.ModernTable;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Management panel for Academic Subjects CRUD operations.
 */
public class SubjectManagementPanel extends JPanel {

    private final SubjectService subjectService;
    private final Runnable onDataChangedCallback;

    private ModernTable subjectTable;
    private DefaultTableModel tableModel;

    // Form fields
    private JTextField txtSubjectId;
    private JTextField txtCode;
    private JTextField txtName;
    private JTextField txtMaxMarks;
    private JTextField txtPassingMarks;
    private JSpinner spCredits;

    public SubjectManagementPanel(SubjectService subjectService, Runnable onDataChangedCallback) {
        this.subjectService = subjectService;
        this.onDataChangedCallback = onDataChangedCallback;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        refreshTable();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Academic Subjects Configuration");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Create, configure, and manage curriculum subjects, maximum marks, and credit weights.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center Layout: Form on Left + Table on Right ---
        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setOpaque(false);

        // Form Card
        CardPanel formCard = new CardPanel(12);
        formCard.setPreferredSize(new Dimension(320, 0));
        formCard.setLayout(new BorderLayout(8, 12));

        JLabel formTitle = new JLabel("Subject Details");
        formTitle.setFont(UITheme.FONT_SUBTITLE);
        formTitle.setForeground(UITheme.TEXT_MAIN);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(12, 1, 4, 4));
        fieldsPanel.setOpaque(false);

        txtSubjectId = new JTextField();
        txtSubjectId.setEditable(false);
        txtSubjectId.setBackground(new Color(241, 245, 249));

        txtCode = new JTextField();
        txtName = new JTextField();
        txtMaxMarks = new JTextField("100.0");
        txtPassingMarks = new JTextField("40.0");
        spCredits = new JSpinner(new SpinnerNumberModel(4, 1, 10, 1));

        fieldsPanel.add(createFieldLabel("Subject ID (Auto):"));
        fieldsPanel.add(txtSubjectId);
        fieldsPanel.add(createFieldLabel("Course Code (e.g. 25CSE0202): *"));
        fieldsPanel.add(txtCode);
        fieldsPanel.add(createFieldLabel("Subject Title: *"));
        fieldsPanel.add(txtName);
        fieldsPanel.add(createFieldLabel("Maximum Allowed Marks: *"));
        fieldsPanel.add(txtMaxMarks);
        fieldsPanel.add(createFieldLabel("Passing Marks Threshold: *"));
        fieldsPanel.add(txtPassingMarks);
        fieldsPanel.add(createFieldLabel("Credits Weight:"));
        fieldsPanel.add(spCredits);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel formBtnRow = new JPanel(new GridLayout(2, 2, 6, 6));
        formBtnRow.setOpaque(false);

        ModernButton btnSave = new ModernButton("Add Subject", ModernButton.ButtonType.PRIMARY);
        btnSave.addActionListener(e -> handleAddSubject());

        ModernButton btnUpdate = new ModernButton("Update", ModernButton.ButtonType.SECONDARY);
        btnUpdate.addActionListener(e -> handleUpdateSubject());

        ModernButton btnDelete = new ModernButton("Delete", ModernButton.ButtonType.DANGER);
        btnDelete.addActionListener(e -> handleDeleteSubject());

        ModernButton btnClear = new ModernButton("Clear", ModernButton.ButtonType.SECONDARY);
        btnClear.addActionListener(e -> clearForm());

        formBtnRow.add(btnSave);
        formBtnRow.add(btnUpdate);
        formBtnRow.add(btnDelete);
        formBtnRow.add(btnClear);

        formCard.add(formBtnRow, BorderLayout.SOUTH);
        centerPanel.add(formCard, BorderLayout.WEST);

        // Table Card
        CardPanel tableCard = new CardPanel(12);
        tableCard.setLayout(new BorderLayout(8, 12));

        String[] cols = {"ID", "Code", "Subject Title", "Max Marks", "Passing Marks", "Credits"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        subjectTable = new ModernTable(tableModel);

        subjectTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = subjectTable.getSelectedRow();
                if (selectedRow >= 0) {
                    txtSubjectId.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    txtCode.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtName.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtMaxMarks.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    txtPassingMarks.setText(tableModel.getValueAt(selectedRow, 4).toString());
                    spCredits.setValue(Integer.parseInt(tableModel.getValueAt(selectedRow, 5).toString()));
                }
            }
        });

        tableCard.add(subjectTable.createScrollPane(), BorderLayout.CENTER);
        centerPanel.add(tableCard, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_MAIN);
        return lbl;
    }

    private void handleAddSubject() {
        try {
            String code = txtCode.getText();
            String name = txtName.getText();
            double maxMarks = Double.parseDouble(txtMaxMarks.getText().trim());
            double passingMarks = Double.parseDouble(txtPassingMarks.getText().trim());
            int credits = (Integer) spCredits.getValue();

            Subject s = new Subject(code, name, maxMarks, passingMarks, credits);
            subjectService.addSubject(s);

            JOptionPane.showMessageDialog(this, "Subject " + code + " created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
            notifyDataChanged();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Marks must be numeric numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateSubject() {
        String idStr = txtSubjectId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a subject to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            String code = txtCode.getText();
            String name = txtName.getText();
            double maxMarks = Double.parseDouble(txtMaxMarks.getText().trim());
            double passingMarks = Double.parseDouble(txtPassingMarks.getText().trim());
            int credits = (Integer) spCredits.getValue();

            Subject s = new Subject(id, code, name, maxMarks, passingMarks, credits);
            subjectService.updateSubject(s);

            JOptionPane.showMessageDialog(this, "Subject updated successfully!", "Updated", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
            notifyDataChanged();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Update Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteSubject() {
        String idStr = txtSubjectId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a subject to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete subject " + txtCode.getText() + "?\nAll recorded marks for this subject will be permanently removed.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            subjectService.deleteSubject(Integer.parseInt(idStr));
            JOptionPane.showMessageDialog(this, "Subject deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
            notifyDataChanged();
        }
    }

    private void clearForm() {
        txtSubjectId.setText("");
        txtCode.setText("");
        txtName.setText("");
        txtMaxMarks.setText("100.0");
        txtPassingMarks.setText("40.0");
        spCredits.setValue(4);
        subjectTable.clearSelection();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Subject> list = subjectService.getAllSubjects();
        for (Subject s : list) {
            tableModel.addRow(new Object[]{
                    s.getSubjectId(),
                    s.getCode(),
                    s.getName(),
                    s.getMaxMarks(),
                    s.getPassingMarks(),
                    s.getCredits()
            });
        }
    }

    private void notifyDataChanged() {
        if (onDataChangedCallback != null) {
            onDataChangedCallback.run();
        }
    }
}
