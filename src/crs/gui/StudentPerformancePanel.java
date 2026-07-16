package crs.gui;

import crs.model.PerformanceRecord;
import crs.model.Student;
import crs.model.User;
import crs.service.PerformanceReportService;
import crs.service.StudentService;
import crs.service.UserService;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Student-specific panel for viewing their own academic performance.
 * Students can only see their own records, not other students'.
 */
public class StudentPerformancePanel extends JPanel {

    private UserService userService;
    private StudentService studentService;
    private PerformanceReportService performanceService;

    private JLabel studentInfoLabel;
    private JLabel cgpaLabel;
    private JTable recordsTable;
    private DefaultTableModel tableModel;
    private JTextArea summaryArea;

    public StudentPerformancePanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        initComponents();
    }

    private void initComponents() {
        // Header
        JLabel title = UIStyle.createSectionTitle("My Academic Performance");
        JLabel subtitle = UIStyle.createSectionSubtitle(
                "View your course grades, CGPA, and academic standing.");

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        // Student info panel
        JPanel infoPanel = UIStyle.createCardContainer();
        infoPanel.setLayout(new FlowLayout(FlowLayout.LEFT, UIStyle.SPACE_MD, UIStyle.SPACE_SM));

        studentInfoLabel = new JLabel("Loading student information...");
        UIStyle.styleLabel(studentInfoLabel, true);
        studentInfoLabel.setFont(UIStyle.FONT_BODY);

        cgpaLabel = new JLabel("CGPA: --");
        cgpaLabel.setForeground(UIStyle.ACCENT);
        cgpaLabel.setFont(UIStyle.FONT_SECTION);

        infoPanel.add(studentInfoLabel);
        infoPanel.add(Box.createHorizontalStrut(UIStyle.SPACE_LG));
        infoPanel.add(cgpaLabel);

        // Records table
        String[] columns = { "Course Code", "Course Title", "Credit Hours", "Grade", "Grade Points" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only for students
            }
        };
        recordsTable = new JTable(tableModel);
        UIStyle.styleTable(recordsTable);
        JScrollPane tableScroll = new JScrollPane(recordsTable);
        UIStyle.styleScrollPane(tableScroll);

        // Summary area
        summaryArea = new JTextArea(5, 50);
        summaryArea.setEditable(false);
        UIStyle.styleTextArea(summaryArea);
        summaryArea.setText("Your academic summary will appear here once data is loaded.");
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        UIStyle.styleScrollPane(summaryScroll);
        summaryScroll.setPreferredSize(new Dimension(0, 150));

        // Refresh button
        JButton refreshBtn = UIStyle.createPrimaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadStudentData());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshBtn);

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setOpaque(false);
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(infoPanel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(tableScroll, BorderLayout.CENTER);
        centerPanel.add(summaryScroll, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Set services and load student data.
     */
    public void setServices(UserService userService, StudentService studentService,
            PerformanceReportService performanceService) {
        this.userService = userService;
        this.studentService = studentService;
        this.performanceService = performanceService;
        loadStudentData();
    }

    /**
     * Load the current student's performance data.
     */
    private void loadStudentData() {
        if (userService == null || userService.getCurrentUser() == null) {
            summaryArea.setText("Error: No user logged in.");
            return;
        }

        User currentUser = userService.getCurrentUser();
        String userId = currentUser.getUserId();

        // Clear existing data
        tableModel.setRowCount(0);

        // Try to find matching student by userId
        Student student = studentService != null ? studentService.getStudentById(userId) : null;

        if (student != null) {
            studentInfoLabel.setText(String.format("Student: %s (%s) • %s",
                    student.getFullName(), student.getStudentId(),
                    student.getMajor() != null ? student.getMajor() : ""));
        } else {
            studentInfoLabel.setText(String.format("User: %s (%s)",
                    currentUser.getName(), userId));
        }

        // Load performance records for this student
        if (performanceService != null) {
            List<PerformanceRecord> records = performanceService.getRecordsByStudent(userId);

            if (records.isEmpty()) {
                summaryArea.setText("No academic records found for your student ID.\n\n" +
                        "If you believe this is an error, please contact your Academic Officer.");
                cgpaLabel.setText("CGPA: N/A");
                return;
            }

            // Populate table
            for (PerformanceRecord r : records) {
                tableModel.addRow(new Object[] {
                        r.getCourseCode(),
                        r.getCourseTitle(),
                        r.getCreditHours(),
                        r.getGrade(),
                        String.format("%.2f", r.getGradePoint())
                });
            }

            // Calculate CGPA
            double cgpa = performanceService.calculateOverallCgpa(userId);
            int failedCount = performanceService.countFailedCourses(userId);
            int totalCredits = performanceService.getTotalCreditHours(userId);

            cgpaLabel.setText(String.format("CGPA: %.2f", cgpa));

            // Generate summary
            StringBuilder summary = new StringBuilder();
            summary.append("=== Academic Summary ===\n\n");
            summary.append(String.format("Total Courses: %d\n", records.size()));
            summary.append(String.format("Total Credit Hours: %d\n", totalCredits));
            summary.append(String.format("Current CGPA: %.2f\n", cgpa));
            summary.append(String.format("Failed Courses: %d\n\n", failedCount));

            // Academic standing
            if (cgpa >= 3.70) {
                summary.append("Academic Standing: EXCELLENT - Dean's List potential!");
            } else if (cgpa >= 3.00) {
                summary.append("Academic Standing: GOOD - Keep up the great work!");
            } else if (cgpa >= 2.00) {
                summary.append("Academic Standing: SATISFACTORY - Room for improvement.");
            } else {
                summary.append("Academic Standing: AT RISK - Please consult your Academic Officer.");
            }

            summaryArea.setText(summary.toString());
        }
    }
}
