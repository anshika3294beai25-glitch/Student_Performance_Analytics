package com.studentanalytics.ui;

import com.studentanalytics.exception.DuplicateRollNumberException;
import com.studentanalytics.model.Student;
import com.studentanalytics.report.CsvExporter;
import com.studentanalytics.report.CsvImporter;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.ModernTable;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Management panel for Student CRUD operations, searching, filtering, and CSV import/export.
 */
public class StudentManagementPanel extends JPanel {

    private final StudentService studentService;
    private final Runnable onDataChangedCallback;

    private ModernTable studentTable;
    private DefaultTableModel tableModel;

    // Form fields
    private JTextField txtStudentId;
    private JTextField txtRollNumber;
    private JTextField txtName;
    private JTextField txtCourse;
    private JComboBox<String> cmbSection;
    private JTextField txtEmail;

    // Search and filter
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterSection;

    public StudentManagementPanel(StudentService studentService, Runnable onDataChangedCallback) {
        this.studentService = studentService;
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

        JLabel title = new JLabel("Student Records Management");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Add, edit, search, delete, and import/export student demographic records.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerButtons.setOpaque(false);

        ModernButton btnImportCsv = new ModernButton("Import CSV", ModernButton.ButtonType.SECONDARY);
        btnImportCsv.addActionListener(e -> handleImportCsv());

        ModernButton btnExportCsv = new ModernButton("Export Students CSV", ModernButton.ButtonType.SECONDARY);
        btnExportCsv.addActionListener(e -> handleExportCsv());

        headerButtons.add(btnImportCsv);
        headerButtons.add(btnExportCsv);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        headerPanel.add(headerButtons, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- Center Area: Left Form + Right Table ---
        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setOpaque(false);

        // Left Form Card
        CardPanel formCard = new CardPanel(12);
        formCard.setPreferredSize(new Dimension(320, 0));
        formCard.setLayout(new BorderLayout(8, 12));

        JLabel formTitle = new JLabel("Student Details");
        formTitle.setFont(UITheme.FONT_SUBTITLE);
        formTitle.setForeground(UITheme.TEXT_MAIN);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(12, 1, 4, 4));
        fieldsPanel.setOpaque(false);

        txtStudentId = new JTextField();
        txtStudentId.setEditable(false);
        txtStudentId.setBackground(new Color(241, 245, 249));

        txtRollNumber = new JTextField();
        txtName = new JTextField();
        txtCourse = new JTextField("B.E. CSE (AI & ML)");
        cmbSection = new JComboBox<>(new String[]{"AIML-A", "AIML-B", "AIML-C", "AIML-D"});
        txtEmail = new JTextField();

        fieldsPanel.add(createFieldLabel("System ID (Auto):"));
        fieldsPanel.add(txtStudentId);
        fieldsPanel.add(createFieldLabel("Roll Number: *"));
        fieldsPanel.add(txtRollNumber);
        fieldsPanel.add(createFieldLabel("Student Full Name: *"));
        fieldsPanel.add(txtName);
        fieldsPanel.add(createFieldLabel("Academic Program / Course:"));
        fieldsPanel.add(txtCourse);
        fieldsPanel.add(createFieldLabel("Section:"));
        fieldsPanel.add(cmbSection);
        fieldsPanel.add(createFieldLabel("University Email:"));
        fieldsPanel.add(txtEmail);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Form Action Buttons
        JPanel formBtnRow = new JPanel(new GridLayout(2, 2, 6, 6));
        formBtnRow.setOpaque(false);

        ModernButton btnSave = new ModernButton("Save / Add", ModernButton.ButtonType.PRIMARY);
        btnSave.addActionListener(e -> handleSaveStudent());

        ModernButton btnUpdate = new ModernButton("Update", ModernButton.ButtonType.SECONDARY);
        btnUpdate.addActionListener(e -> handleUpdateStudent());

        ModernButton btnDelete = new ModernButton("Delete", ModernButton.ButtonType.DANGER);
        btnDelete.addActionListener(e -> handleDeleteStudent());

        ModernButton btnClear = new ModernButton("Clear Form", ModernButton.ButtonType.SECONDARY);
        btnClear.addActionListener(e -> clearForm());

        formBtnRow.add(btnSave);
        formBtnRow.add(btnUpdate);
        formBtnRow.add(btnDelete);
        formBtnRow.add(btnClear);

        formCard.add(formBtnRow, BorderLayout.SOUTH);

        centerPanel.add(formCard, BorderLayout.WEST);

        // Right Table Card
        CardPanel tableCard = new CardPanel(12);
        tableCard.setLayout(new BorderLayout(8, 12));

        // Filter / Search Toolbar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(UITheme.FONT_BOLD);
        txtSearch = new JTextField(14);
        txtSearch.putClientProperty("JTextField.placeholderText", "Roll, name, course...");

        ModernButton btnSearch = new ModernButton("Filter", ModernButton.ButtonType.SECONDARY);
        btnSearch.addActionListener(e -> handleSearch());

        ModernButton btnResetSearch = new ModernButton("Reset", ModernButton.ButtonType.SECONDARY);
        btnResetSearch.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilterSection.setSelectedIndex(0);
            refreshTable();
        });

        JLabel secLbl = new JLabel("Section:");
        secLbl.setFont(UITheme.FONT_BOLD);
        cmbFilterSection = new JComboBox<>(new String[]{"ALL", "AIML-A", "AIML-B", "AIML-C", "AIML-D"});
        cmbFilterSection.addActionListener(e -> handleSectionFilter());

        filterBar.add(searchLbl);
        filterBar.add(txtSearch);
        filterBar.add(btnSearch);
        filterBar.add(btnResetSearch);
        filterBar.add(secLbl);
        filterBar.add(cmbFilterSection);

        tableCard.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Roll Number", "Full Name", "Course", "Section", "Email"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new ModernTable(tableModel);

        // Row selection listener to populate left form
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = studentTable.getSelectedRow();
                if (selectedRow >= 0) {
                    txtStudentId.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    txtRollNumber.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtName.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtCourse.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    cmbSection.setSelectedItem(tableModel.getValueAt(selectedRow, 4).toString());
                    Object emailObj = tableModel.getValueAt(selectedRow, 5);
                    txtEmail.setText(emailObj != null ? emailObj.toString() : "");
                }
            }
        });

        tableCard.add(studentTable.createScrollPane(), BorderLayout.CENTER);
        centerPanel.add(tableCard, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_MAIN);
        return lbl;
    }

    private void handleSaveStudent() {
        try {
            String roll = txtRollNumber.getText();
            String name = txtName.getText();
            String course = txtCourse.getText();
            String section = (String) cmbSection.getSelectedItem();
            String email = txtEmail.getText();

            Student student = new Student(roll, name, course, section, email);
            studentService.addStudent(student);

            JOptionPane.showMessageDialog(this,
                    "Student " + name + " (" + roll + ") registered successfully!",
                    "Student Added", JOptionPane.INFORMATION_MESSAGE);

            clearForm();
            refreshTable();
            notifyDataChanged();
        } catch (DuplicateRollNumberException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Duplicate Roll Number", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Validation Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateStudent() {
        String idStr = txtStudentId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            String roll = txtRollNumber.getText();
            String name = txtName.getText();
            String course = txtCourse.getText();
            String section = (String) cmbSection.getSelectedItem();
            String email = txtEmail.getText();

            Student student = new Student(id, roll, name, course, section, email);
            boolean updated = studentService.updateStudent(student);

            if (updated) {
                JOptionPane.showMessageDialog(this, "Student records updated successfully!", "Update Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
                notifyDataChanged();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DuplicateRollNumberException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Duplicate Roll Number", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteStudent() {
        String idStr = txtStudentId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student " + txtName.getText() + " (" + txtRollNumber.getText() + ")?\nAll associated marks will also be deleted.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(idStr);
            studentService.deleteStudent(id);
            JOptionPane.showMessageDialog(this, "Student record deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
            notifyDataChanged();
        }
    }

    private void handleSearch() {
        String kw = txtSearch.getText().trim();
        List<Student> list = studentService.searchStudents(kw);
        populateTable(list);
    }

    private void handleSectionFilter() {
        String sec = (String) cmbFilterSection.getSelectedItem();
        if ("ALL".equalsIgnoreCase(sec)) {
            refreshTable();
        } else {
            List<Student> list = studentService.getStudentsBySection(sec);
            populateTable(list);
        }
    }

    private void handleImportCsv() {
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                CsvImporter.ImportResult result = CsvImporter.importStudentsFromCsv(file);
                int added = 0;
                int duplicate = 0;
                for (Student s : result.getStudents()) {
                    try {
                        studentService.addStudent(s);
                        added++;
                    } catch (DuplicateRollNumberException ex) {
                        duplicate++;
                    }
                }
                String msg = String.format("CSV Import Finished:\n- Total processed: %d\n- Successfully added: %d\n- Skipped duplicates: %d\n- Parse errors: %d",
                        result.getTotalProcessed(), added, duplicate, result.getErrors().size());
                JOptionPane.showMessageDialog(this, msg, "Import Results", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
                notifyDataChanged();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to read CSV: " + ex.getMessage(), "Import Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Students_Registry.csv"));
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                CsvExporter.exportStudentsToCsv(studentService.getAllStudents(), file);
                JOptionPane.showMessageDialog(this, "Exported students to:\n" + file.getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtStudentId.setText("");
        txtRollNumber.setText("");
        txtName.setText("");
        txtEmail.setText("");
        cmbSection.setSelectedIndex(0);
        studentTable.clearSelection();
    }

    public void refreshTable() {
        populateTable(studentService.getAllStudents());
    }

    private void populateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getRollNumber(),
                    s.getName(),
                    s.getCourse(),
                    s.getSection(),
                    s.getEmail()
            });
        }
    }

    private void notifyDataChanged() {
        if (onDataChangedCallback != null) {
            onDataChangedCallback.run();
        }
    }
}
