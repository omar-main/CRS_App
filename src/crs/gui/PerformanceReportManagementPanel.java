package crs.gui;

import crs.model.PerformanceRecord;
import crs.model.Student;
import crs.service.PerformanceReportService;
import crs.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;

/**
 * Administration panel that allows Course Admins and Academic Officers to
 * create, update, and delete performance data for every student.
 */
public class PerformanceReportManagementPanel extends JPanel {

    private transient StudentService studentService;
    private transient PerformanceReportService performanceService;

    private DefaultTableModel tableModel;
    private JTable recordTable;
    private DefaultTableModel studentTableModel;
    private JTable studentTable;

    private JTextField filterStudentField;

    private JTextField recordIdField;
    private JTextField studentIdField;
    private JTextField studentNameField;
    private JTextField programField;
    private JComboBox<String> semesterCombo;
    private JTextField yearField;
    private JTextField courseCodeField;
    private JTextField courseTitleField;
    private JTextField creditHoursField;
    private JTextField gradeField;
    private JTextField gradePointField;

    private JTextField studentSearchField;
    private JLabel statusLabel;

    public PerformanceReportManagementPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        initComponents();
    }

    private void initComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout(0, UIStyle.SPACE_XS));
        header.setOpaque(false);

        JLabel title = UIStyle.createSectionTitle("Create & Maintain Performance Records");
        JLabel subtitle = UIStyle.createSectionSubtitle(
                "Only Course Administrators and Academic Officers can maintain performance data.");

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        // Filter bar
        JPanel filterBar = buildFilterBar();

        // Top section with header and filter
        JPanel topSection = new JPanel(new BorderLayout(0, UIStyle.SPACE_SM));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(filterBar, BorderLayout.SOUTH);

        // Tables section (A + B side by side)
        JPanel tablesSection = new JPanel(new GridLayout(1, 2, UIStyle.SPACE_LG, 0));
        tablesSection.setOpaque(false);
        tablesSection.add(buildStudentDirectoryCard());
        tablesSection.add(buildRecordsCard());

        // Edit form section (C at bottom)
        JPanel formSection = buildEditFormCard();

        // Main content: tables on top, form on bottom
        JPanel centerContent = new JPanel(new BorderLayout(0, UIStyle.SPACE_MD));
        centerContent.setOpaque(false);
        centerContent.add(tablesSection, BorderLayout.CENTER);
        centerContent.add(formSection, BorderLayout.SOUTH);

        add(topSection, BorderLayout.NORTH);
        add(centerContent, BorderLayout.CENTER);
    }

    public void setServices(StudentService studentService,
            PerformanceReportService performanceService) {
        this.studentService = studentService;
        this.performanceService = performanceService;
        refreshStudentTable();
        refreshTable();
    }

    // ==================== SECTION A: Student Directory ====================

    private JPanel buildStudentDirectoryCard() {
        JPanel card = UIStyle.createCardContainer();
        card.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));

        // Header with search
        JPanel headerPanel = new JPanel(new BorderLayout(0, UIStyle.SPACE_SM));
        headerPanel.setOpaque(false);

        JLabel sectionTitle = UIStyle.createSectionTitle("Student Directory");
        headerPanel.add(sectionTitle, BorderLayout.NORTH);

        // Search row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, UIStyle.SPACE_SM, 0));
        searchRow.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");
        UIStyle.styleLabel(searchLabel, true);

        studentSearchField = new JTextField(12);
        UIStyle.styleTextField(studentSearchField);

        JButton searchBtn = UIStyle.createSecondaryButton("Search");
        searchBtn.addActionListener(e -> refreshStudentTable());

        JButton resetBtn = UIStyle.createSecondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            studentSearchField.setText("");
            refreshStudentTable();
        });

        searchRow.add(searchLabel);
        searchRow.add(studentSearchField);
        searchRow.add(searchBtn);
        searchRow.add(resetBtn);
        headerPanel.add(searchRow, BorderLayout.CENTER);

        card.add(headerPanel, BorderLayout.NORTH);

        // Student table
        studentTableModel = new DefaultTableModel(
                new String[] { "Student ID", "Name", "Programme", "Year" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(studentTableModel);
        UIStyle.styleTable(studentTable);
        studentTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onStudentSelected();
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentTable);
        UIStyle.styleScrollPane(scrollPane);
        scrollPane.setPreferredSize(new Dimension(0, 280));

        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    // ==================== SECTION B: Stored Course Results ====================

    private JPanel buildRecordsCard() {
        JPanel card = UIStyle.createCardContainer();
        card.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));

        JLabel sectionTitle = UIStyle.createSectionTitle("Stored Course Results");
        card.add(sectionTitle, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[] { "Record ID", "Student ID", "Name", "Semester", "Year", "Course", "Credits", "Grade",
                        "GP" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recordTable = new JTable(tableModel);
        UIStyle.styleTable(recordTable);
        recordTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        recordTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRecordSelected();
            }
        });

        JScrollPane scrollPane = new JScrollPane(recordTable);
        UIStyle.styleScrollPane(scrollPane);
        scrollPane.setPreferredSize(new Dimension(0, 280));

        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    // ==================== Filter Bar ====================

    private JPanel buildFilterBar() {
        JPanel card = UIStyle.createCardContainer();
        card.setLayout(new FlowLayout(FlowLayout.LEFT, UIStyle.SPACE_SM, UIStyle.SPACE_XS));

        JLabel label = new JLabel("Filter by Student ID:");
        UIStyle.styleLabel(label, true);

        filterStudentField = new JTextField(12);
        UIStyle.styleTextField(filterStudentField);

        JButton filterBtn = UIStyle.createSecondaryButton("Apply Filter");
        filterBtn.addActionListener(e -> refreshTable());

        JButton clearBtn = UIStyle.createSecondaryButton("Show All");
        clearBtn.addActionListener(e -> {
            filterStudentField.setText("");
            refreshTable();
        });

        card.add(label);
        card.add(filterStudentField);
        card.add(filterBtn);
        card.add(clearBtn);

        return card;
    }

    // ==================== SECTION C: Edit Performance Record ====================

    private JPanel buildEditFormCard() {
        JPanel card = UIStyle.createCardContainer();
        card.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_MD));

        // Section header
        JLabel sectionTitle = UIStyle.createSectionTitle("Edit Performance Record");
        card.add(sectionTitle, BorderLayout.NORTH);

        // Form content
        JPanel formContent = new JPanel(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_SM));
        formContent.setOpaque(false);

        // Form fields in a grid
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = UIStyle.createFormGBC();

        // Initialize all fields
        recordIdField = createReadOnlyField();
        studentIdField = new JTextField(12);
        UIStyle.styleTextField(studentIdField);

        studentNameField = new JTextField(18);
        UIStyle.styleTextField(studentNameField);

        programField = new JTextField(18);
        UIStyle.styleTextField(programField);

        semesterCombo = new JComboBox<>(new String[] { "Semester 1", "Semester 2", "Special Term" });
        UIStyle.styleComboBox(semesterCombo);

        yearField = new JTextField(8);
        UIStyle.styleTextField(yearField);

        courseCodeField = new JTextField(10);
        UIStyle.styleTextField(courseCodeField);

        courseTitleField = new JTextField(18);
        UIStyle.styleTextField(courseTitleField);

        creditHoursField = new JTextField(6);
        UIStyle.styleTextField(creditHoursField);

        gradeField = new JTextField(6);
        UIStyle.styleTextField(gradeField);

        gradePointField = new JTextField(8);
        UIStyle.styleTextField(gradePointField);

        // Load Student button
        JButton syncStudentBtn = UIStyle.createSecondaryButton("Load Info");
        syncStudentBtn.addActionListener(e -> populateStudentDetails());

        // Row 0: Record ID, Student ID + Load button
        int row = 0;
        addFormField(fieldsPanel, gbc, row, 0, "Record ID:", recordIdField);
        addFormField(fieldsPanel, gbc, row, 2, "Student ID:", studentIdField);
        gbc.gridx = 4;
        gbc.gridy = row;
        gbc.weightx = 0;
        fieldsPanel.add(syncStudentBtn, gbc);

        // Row 1: Student Name, Programme
        row++;
        addFormField(fieldsPanel, gbc, row, 0, "Student Name:", studentNameField);
        addFormField(fieldsPanel, gbc, row, 2, "Programme:", programField);

        // Row 2: Semester, Year
        row++;
        addFormField(fieldsPanel, gbc, row, 0, "Semester:", semesterCombo);
        addFormField(fieldsPanel, gbc, row, 2, "Year:", yearField);

        // Row 3: Course Code, Course Title
        row++;
        addFormField(fieldsPanel, gbc, row, 0, "Course Code:", courseCodeField);
        addFormField(fieldsPanel, gbc, row, 2, "Course Title:", courseTitleField);

        // Row 4: Credits, Grade, Grade Point
        row++;
        addFormField(fieldsPanel, gbc, row, 0, "Credits:", creditHoursField);
        addFormField(fieldsPanel, gbc, row, 2, "Grade:", gradeField);

        JLabel gpLabel = new JLabel("Grade Point:");
        UIStyle.styleLabel(gpLabel, true);
        gbc.gridx = 4;
        gbc.gridy = row;
        gbc.weightx = 0;
        fieldsPanel.add(gpLabel, gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(gradePointField, gbc);

        formContent.add(fieldsPanel, BorderLayout.CENTER);

        // Buttons row
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, UIStyle.SPACE_SM, 0));
        buttonRow.setOpaque(false);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, 0, 0, 0));

        JButton addBtn = UIStyle.createPrimaryButton("Add Record");
        addBtn.addActionListener(e -> onAddRecord());

        JButton updateBtn = UIStyle.createPrimaryButton("Update");
        updateBtn.addActionListener(e -> onUpdateRecord());

        JButton deleteBtn = UIStyle.createDangerButton("Delete");
        deleteBtn.addActionListener(e -> onDeleteRecord());

        JButton clearBtn = UIStyle.createSecondaryButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());

        statusLabel = new JLabel("Select a record or create a new one.");
        statusLabel.setForeground(UIStyle.TEXT_SECONDARY);
        statusLabel.setFont(UIStyle.FONT_BODY_SMALL);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, UIStyle.SPACE_LG, 0, 0));

        buttonRow.add(addBtn);
        buttonRow.add(updateBtn);
        buttonRow.add(deleteBtn);
        buttonRow.add(clearBtn);
        buttonRow.add(statusLabel);

        formContent.add(buttonRow, BorderLayout.SOUTH);

        card.add(formContent, BorderLayout.CENTER);

        return card;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, int col,
            String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        UIStyle.styleLabel(label, true);

        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(label, gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 0.5;
        panel.add(field, gbc);
    }

    private JTextField createReadOnlyField() {
        JTextField field = new JTextField(12);
        UIStyle.styleTextField(field);
        field.setEditable(false);
        field.setFocusable(false);
        field.setBackground(UIStyle.BG_ELEVATED);
        return field;
    }

    // ==================== Data Operations (UNCHANGED) ====================

    private void refreshTable() {
        if (tableModel == null || performanceService == null) {
            return;
        }
        tableModel.setRowCount(0);
        String filter = filterStudentField != null ? filterStudentField.getText().trim() : "";
        List<PerformanceRecord> records = filter.isEmpty()
                ? performanceService.getAllRecords()
                : performanceService.getRecordsByStudent(filter);
        for (PerformanceRecord record : records) {
            tableModel.addRow(new Object[] {
                    record.getRecordId(),
                    record.getStudentId(),
                    record.getStudentName(),
                    record.getSemester(),
                    record.getYearOfStudy(),
                    record.getCourseTitle(),
                    record.getCreditHours(),
                    record.getGrade(),
                    String.format(Locale.ROOT, "%.2f", record.getGradePoint())
            });
        }
        if (statusLabel != null) {
            statusLabel.setText(records.isEmpty()
                    ? "No records match the current filter."
                    : "Loaded " + records.size() + " record(s).");
            statusLabel.setForeground(records.isEmpty() ? UIStyle.WARNING : UIStyle.SUCCESS);
        }
    }

    private void refreshStudentTable() {
        if (studentTableModel == null || studentService == null) {
            return;
        }
        String term = studentSearchField != null
                ? studentSearchField.getText().trim().toLowerCase(Locale.ROOT)
                : "";
        studentTableModel.setRowCount(0);
        List<Student> students = studentService.getAllStudents();
        for (Student student : students) {
            String fullName = student.getFullName();
            if (!term.isEmpty()) {
                String combined = (student.getStudentId() + " " + fullName).toLowerCase(Locale.ROOT);
                if (!combined.contains(term)) {
                    continue;
                }
            }
            studentTableModel.addRow(new Object[] {
                    student.getStudentId(),
                    fullName,
                    student.getMajor(),
                    student.getYear()
            });
        }
    }

    private void populateStudentDetails() {
        if (studentService == null) {
            statusLabel.setText("Student service not available.");
            statusLabel.setForeground(UIStyle.WARNING);
            return;
        }
        String studentId = studentIdField.getText().trim();
        if (studentId.isEmpty()) {
            statusLabel.setText("Student ID is required to load details.");
            statusLabel.setForeground(UIStyle.WARNING);
            return;
        }
        Student student = studentService.getStudentById(studentId);
        if (student == null) {
            statusLabel.setText("No student found with ID: " + studentId);
            statusLabel.setForeground(UIStyle.WARNING);
            studentNameField.setText("");
            programField.setText("");
            return;
        }
        studentNameField.setText(student.getFullName());
        programField.setText(student.getMajor());
        statusLabel.setText("Student details loaded.");
        statusLabel.setForeground(UIStyle.SUCCESS);
    }

    private void onRecordSelected() {
        int row = recordTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        recordIdField.setText(valueAt(row, 0));
        studentIdField.setText(valueAt(row, 1));
        studentNameField.setText(valueAt(row, 2));
        semesterCombo.setSelectedItem(valueAt(row, 3));
        yearField.setText(valueAt(row, 4));
        courseTitleField.setText(valueAt(row, 5));
        creditHoursField.setText(valueAt(row, 6));
        gradeField.setText(valueAt(row, 7));
        gradePointField.setText(valueAt(row, 8));

        PerformanceRecord record = findRecordById(recordIdField.getText());
        if (record != null) {
            courseCodeField.setText(record.getCourseCode());
            programField.setText(record.getProgram());
        }
    }

    private PerformanceRecord findRecordById(String recordId) {
        if (performanceService == null || recordId == null || recordId.isEmpty()) {
            return null;
        }
        for (PerformanceRecord record : performanceService.getAllRecords()) {
            if (recordId.equals(record.getRecordId())) {
                return record;
            }
        }
        return null;
    }

    private String valueAt(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void onStudentSelected() {
        if (studentTable == null) {
            return;
        }
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String studentId = studentTableModel.getValueAt(row, 0).toString();
        String studentName = studentTableModel.getValueAt(row, 1).toString();
        String programme = studentTableModel.getValueAt(row, 2).toString();
        String year = studentTableModel.getValueAt(row, 3).toString();

        studentIdField.setText(studentId);
        studentNameField.setText(studentName);
        programField.setText(programme);
        yearField.setText(year);

        statusLabel.setText("Loaded student " + studentId + " into the form.");
        statusLabel.setForeground(UIStyle.SUCCESS);
    }

    private void onAddRecord() {
        PerformanceRecord record = buildRecordFromForm(false);
        if (record == null) {
            return;
        }
        try {
            performanceService.addRecord(record);
            refreshTable();
            clearForm();
            statusLabel.setText("Record added successfully.");
            statusLabel.setForeground(UIStyle.SUCCESS);
        } catch (Exception e) {
            statusLabel.setText("Error saving record: " + e.getMessage());
            statusLabel.setForeground(UIStyle.ERROR);
            JOptionPane.showMessageDialog(this,
                    "Failed to save record: " + e.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void onUpdateRecord() {
        PerformanceRecord record = buildRecordFromForm(true);
        if (record == null) {
            return;
        }
        try {
            performanceService.updateRecord(record);
            refreshTable();
            statusLabel.setText("Record updated.");
            statusLabel.setForeground(UIStyle.SUCCESS);
        } catch (Exception e) {
            statusLabel.setText("Error updating record: " + e.getMessage());
            statusLabel.setForeground(UIStyle.ERROR);
            JOptionPane.showMessageDialog(this,
                    "Failed to update record: " + e.getMessage(),
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void onDeleteRecord() {
        String recordId = recordIdField.getText().trim();
        if (recordId.isEmpty()) {
            statusLabel.setText("Select a record before deleting.");
            statusLabel.setForeground(UIStyle.WARNING);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete record " + recordId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                performanceService.deleteRecord(recordId);
                refreshTable();
                clearForm();
                statusLabel.setText("Record deleted.");
                statusLabel.setForeground(UIStyle.ERROR);
            } catch (Exception e) {
                statusLabel.setText("Error deleting record: " + e.getMessage());
                statusLabel.setForeground(UIStyle.ERROR);
                JOptionPane.showMessageDialog(this,
                        "Failed to delete record: " + e.getMessage(),
                        "Delete Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void clearForm() {
        recordIdField.setText("");
        studentIdField.setText("");
        studentNameField.setText("");
        programField.setText("");
        semesterCombo.setSelectedIndex(0);
        yearField.setText("");
        courseCodeField.setText("");
        courseTitleField.setText("");
        creditHoursField.setText("");
        gradeField.setText("");
        gradePointField.setText("");
    }

    private PerformanceRecord buildRecordFromForm(boolean requireId) {
        if (performanceService == null) {
            statusLabel.setText("Performance service is unavailable.");
            statusLabel.setForeground(UIStyle.WARNING);
            return null;
        }
        String studentId = studentIdField.getText().trim();
        String studentName = studentNameField.getText().trim();
        String program = programField.getText().trim();
        String semester = (String) semesterCombo.getSelectedItem();
        String year = yearField.getText().trim();
        String courseCode = courseCodeField.getText().trim();
        String courseTitle = courseTitleField.getText().trim();
        String creditHoursText = creditHoursField.getText().trim();
        String grade = gradeField.getText().trim();
        String gradePointText = gradePointField.getText().trim();

        if (studentId.isEmpty() || semester == null || year.isEmpty()
                || courseCode.isEmpty() || courseTitle.isEmpty()
                || creditHoursText.isEmpty() || grade.isEmpty()) {
            statusLabel.setText("All fields except Record ID must be filled.");
            statusLabel.setForeground(UIStyle.WARNING);
            return null;
        }

        int creditHours;
        try {
            creditHours = Integer.parseInt(creditHoursText);
        } catch (NumberFormatException ex) {
            statusLabel.setText("Credit hours must be a whole number.");
            statusLabel.setForeground(UIStyle.WARNING);
            return null;
        }

        double gradePoint;
        if (gradePointText.isEmpty()) {
            gradePoint = performanceService.resolveGradePoint(grade);
        } else {
            try {
                gradePoint = Double.parseDouble(gradePointText);
            } catch (NumberFormatException ex) {
                statusLabel.setText("Grade point must be numeric.");
                statusLabel.setForeground(UIStyle.WARNING);
                return null;
            }
        }

        PerformanceRecord record = new PerformanceRecord();
        record.setRecordId(recordIdField.getText().trim());
        record.setStudentId(studentId);
        record.setStudentName(studentName.isEmpty() ? "Unknown" : studentName);
        record.setProgram(program.isEmpty() ? "N/A" : program);
        record.setSemester(semester);
        record.setYearOfStudy(year);
        record.setCourseCode(courseCode);
        record.setCourseTitle(courseTitle);
        record.setCreditHours(creditHours);
        record.setGrade(grade.toUpperCase(Locale.ROOT));
        record.setGradePoint(gradePoint);

        if (requireId && (record.getRecordId() == null || record.getRecordId().isEmpty())) {
            statusLabel.setText("Select an existing record before updating.");
            statusLabel.setForeground(UIStyle.WARNING);
            return null;
        }

        return record;
    }
}
