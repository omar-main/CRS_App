package crs.gui;

import crs.model.AcademicReport;
import crs.model.PerformanceRecord;
import crs.model.Student;
import crs.service.PerformanceReportService;
import crs.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class PerformanceReportPanel extends JPanel {

    private transient StudentService studentService;
    private transient PerformanceReportService performanceService;

    private JTextField studentField;
    private JComboBox<String> semesterCombo;
    private JTextField yearField;
    private DefaultTableModel tableModel;
    private JTable resultTable;
    private JTextArea summaryArea;
    private JLabel statusLabel;
    private JButton exportButton;

    private AcademicReport lastReport;

    public PerformanceReportPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildContentPanel(), BorderLayout.CENTER);
    }

    public void setServices(StudentService studentService,
            PerformanceReportService performanceService) {
        this.studentService = studentService;
        this.performanceService = performanceService;
    }

    private JPanel buildTopPanel() {
        JLabel title = UIStyle.createSectionTitle("Academic Performance Reporting");
        JLabel subtitle = UIStyle.createSectionSubtitle(
                "Generate CGPA summaries by semester and export official PDF reports.");

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(buildControlCard(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildControlCard() {
        JPanel controlCard = UIStyle.createCardContainer();
        GridBagLayout layout = new GridBagLayout();
        controlCard.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        studentField = new JTextField(12);
        yearField = new JTextField(8);
        semesterCombo = new JComboBox<>(new String[] {
                "Semester 1", "Semester 2", "Special Term"
        });
        semesterCombo.setBackground(UIStyle.BG_PANEL);
        semesterCombo.setForeground(UIStyle.TEXT_PRIMARY);
        semesterCombo.setFocusable(false);

        styleInputField(studentField);
        styleInputField(yearField);

        gbc.gridx = 0;
        gbc.gridy = 0;
        controlCard.add(makeLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        controlCard.add(studentField, gbc);

        gbc.gridx = 2;
        controlCard.add(makeLabel("Semester:"), gbc);
        gbc.gridx = 3;
        controlCard.add(semesterCombo, gbc);

        gbc.gridx = 4;
        controlCard.add(makeLabel("Year of Study:"), gbc);
        gbc.gridx = 5;
        controlCard.add(yearField, gbc);

        JButton generateButton = UIStyle.createPrimaryButton("Generate Report");
        exportButton = UIStyle.createSecondaryButton("Export to PDF");
        exportButton.setEnabled(false);

        generateButton.addActionListener(e -> onGenerateReport());
        exportButton.addActionListener(e -> onExportReport());

        gbc.gridx = 1;
        gbc.gridy = 1;
        controlCard.add(generateButton, gbc);

        gbc.gridx = 2;
        controlCard.add(exportButton, gbc);

        statusLabel = new JLabel("Enter the student details and click Generate Report.");
        statusLabel.setForeground(UIStyle.TEXT_SECONDARY);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        controlCard.add(statusLabel, gbc);

        return controlCard;
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        UIStyle.styleLabel(label, true);
        return label;
    }

    private void styleInputField(JTextField field) {
        UIStyle.styleTextField(field);
    }

    private JPanel buildContentPanel() {
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, UIStyle.SPACE_MD));
        contentPanel.setOpaque(false);

        contentPanel.add(buildTableCard());
        contentPanel.add(buildSummaryCard());
        return contentPanel;
    }

    private JPanel buildTableCard() {
        JPanel tableCard = UIStyle.createCardContainer();
        tableCard.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));

        JLabel tableTitle = UIStyle.createSectionTitle("Course Results");
        tableCard.add(tableTitle, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[] { "Course Code", "Course Title", "Credit Hours", "Grade", "Grade Point" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable = new JTable(tableModel);
        UIStyle.styleTable(resultTable);

        JScrollPane scrollPane = new JScrollPane(resultTable);
        UIStyle.styleScrollPane(scrollPane);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        return tableCard;
    }

    private JPanel buildSummaryCard() {
        JPanel summaryCard = UIStyle.createCardContainer();
        summaryCard.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));

        JLabel summaryTitle = UIStyle.createSectionTitle("CGPA & Performance Summary");
        summaryCard.add(summaryTitle, BorderLayout.NORTH);

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        UIStyle.styleTextArea(summaryArea);
        summaryArea.setText(
                "CGPA, cumulative credit hours, and recommendations will be shown here "
                        + "after you generate a report.");

        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        UIStyle.styleScrollPane(summaryScroll);
        summaryCard.add(summaryScroll, BorderLayout.CENTER);
        return summaryCard;
    }

    private void onGenerateReport() {
        if (performanceService == null) {
            JOptionPane.showMessageDialog(this,
                    "Performance service is not available yet.",
                    "Service Unavailable",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String studentId = studentField.getText().trim();
        String semester = (String) semesterCombo.getSelectedItem();
        String year = yearField.getText().trim();

        if (studentId.isEmpty() || year.isEmpty()) {
            statusLabel.setForeground(Color.ORANGE);
            statusLabel.setText("Student ID and Year of Study are required.");
            return;
        }

        Student student = studentService != null ? studentService.getStudentById(studentId) : null;
        AcademicReport report = performanceService.generateReport(student, studentId, semester, year);

        if (report == null) {
            clearReport();
            statusLabel.setForeground(Color.ORANGE);
            statusLabel.setText("No academic records found for the provided details.");
            JOptionPane.showMessageDialog(this,
                    "No records were found for the specified student, semester, and year.",
                    "No Data",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        populateTable(report.getRecords());
        summaryArea.setText(buildSummary(report));
        statusLabel.setForeground(new Color(120, 200, 120));
        statusLabel.setText(
                String.format(Locale.ROOT, "Report ready. CGPA: %.2f | Total Credits: %d",
                        report.getCgpa(),
                        report.getTotalCredits()));

        lastReport = report;
        exportButton.setEnabled(true);
    }

    private void populateTable(List<PerformanceRecord> records) {
        tableModel.setRowCount(0);
        for (PerformanceRecord record : records) {
            tableModel.addRow(new Object[] {
                    record.getCourseCode(),
                    record.getCourseTitle(),
                    record.getCreditHours(),
                    record.getGrade(),
                    String.format(Locale.ROOT, "%.2f", record.getGradePoint())
            });
        }
    }

    private String buildSummary(AcademicReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("Student Name: ").append(report.getDisplayName()).append('\n');
        sb.append("Student ID  : ").append(report.getStudentId()).append('\n');
        sb.append("Program     : ").append(report.getProgram()).append('\n');
        sb.append("Semester    : ").append(report.getSemester())
                .append(" | Year: ").append(report.getYearOfStudy()).append("\n\n");

        sb.append("Cumulative GPA (CGPA): ")
                .append(String.format(Locale.ROOT, "%.2f", report.getCgpa()))
                .append('\n');
        sb.append("Total Credit Hours  : ").append(report.getTotalCredits()).append("\n\n");

        sb.append("Recommendation:\n").append(report.getRecommendation()).append("\n\n");
        sb.append("Improvement Focus:\n");
        boolean hasFocusCourses = false;
        for (PerformanceRecord record : report.getRecords()) {
            if (record.getGradePoint() < 3.0) {
                sb.append("- ").append(record.getCourseTitle())
                        .append(" (").append(record.getGrade()).append(")\n");
                hasFocusCourses = true;
            }
        }
        if (!hasFocusCourses) {
            sb.append("- Keep up the excellent work across all registered courses.");
        }
        return sb.toString();
    }

    private void clearReport() {
        tableModel.setRowCount(0);
        summaryArea.setText(
                "CGPA, cumulative credit hours, and recommendations will be shown here "
                        + "after you generate a report.");
        exportButton.setEnabled(false);
        lastReport = null;
        statusLabel.setForeground(UIStyle.TEXT_SECONDARY);
        statusLabel.setText("Enter the student details and click Generate Report.");
    }

    private void onExportReport() {
        if (lastReport == null) {
            JOptionPane.showMessageDialog(this,
                    "Generate a report before exporting.",
                    "No Report",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (performanceService == null) {
            JOptionPane.showMessageDialog(this,
                    "Performance service is not available.",
                    "Service Unavailable",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Academic Performance Report");
        String safeSemester = lastReport.getSemester().replaceAll("\\s+", "_");
        File defaultFile = new File(String.format(
                Locale.ROOT,
                "Academic_Report_%s_%s.pdf",
                lastReport.getStudentId(),
                safeSemester));
        chooser.setSelectedFile(defaultFile);

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path target = chooser.getSelectedFile().toPath();
            try {
                performanceService.exportToPdf(lastReport, target);
                JOptionPane.showMessageDialog(this,
                        "Report exported to " + target.toAbsolutePath(),
                        "Export Successful",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to export PDF: " + ex.getMessage(),
                        "Export Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
