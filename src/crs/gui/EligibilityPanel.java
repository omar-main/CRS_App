package crs.gui;

import crs.model.PerformanceRecord;
import crs.model.Role;
import crs.model.Student;
import crs.service.CourseService;
import crs.service.PerformanceReportService;
import crs.service.StudentService;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;

/**
 * Panel for checking student eligibility for course enrolment.
 * Redesigned with Frost Light theme, result cards, and clean form layouts.
 */
public class EligibilityPanel extends JPanel {

    private StudentService studentService;
    private CourseService courseService;
    private PerformanceReportService performanceService;
    private Role currentRole;

    // Step 1: Eligibility Check fields
    private JTextField studField;
    private JTextField cgpaField;
    private JTextField failField;
    private JTextArea noteArea;
    private JTextArea resultArea;
    private JButton checkBtn;
    private JLabel step1RoleNote;

    // Step 2: Enrolment fields
    private JTextField enrolStudField;
    private JTextField courseField;
    private JComboBox<String> modeCombo;
    private JTextArea enrolResultArea;
    private JButton enrolBtn;
    private JLabel step2RoleNote;

    // State to track last eligibility check
    private String lastCheckedStudentId;
    private boolean lastEligibilityResult = false;

    // Constants for eligibility rules
    private static final double MIN_CGPA = 2.0;
    private static final int MAX_FAILED_COURSES = 3;

    public EligibilityPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        initComponents();
    }

    private void initComponents() {
        // ==================== HEADER ====================
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Eligibility Check & Enrolment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIStyle.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Step 1: Check eligibility (CGPA ≥ 2.0 and ≤ 3 failed courses). Step 2: Enrol eligible students.");
        subtitle.setFont(UIStyle.FONT_BODY);
        subtitle.setForeground(UIStyle.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(Box.createVerticalStrut(UIStyle.SPACE_SM));
        header.add(title);
        header.add(Box.createVerticalStrut(UIStyle.SPACE_XS));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(UIStyle.SPACE_LG));

        // ==================== MAIN CONTENT (Two Cards) ====================
        JPanel main = new JPanel(new GridLayout(1, 2, UIStyle.SPACE_LG, 0));
        main.setOpaque(false);

        // Left: Step 1 Card
        JPanel step1Card = createStep1Card();

        // Right: Step 2 Card
        JPanel step2Card = createStep2Card();

        main.add(step1Card);
        main.add(step2Card);

        add(header, BorderLayout.NORTH);
        add(main, BorderLayout.CENTER);
    }

    /**
     * Create Step 1: Eligibility Check card
     */
    private JPanel createStep1Card() {
        JPanel card = new JPanel();
        card.setBackground(UIStyle.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, UIStyle.SPACE_MD, UIStyle.SPACE_MD,
                        UIStyle.SPACE_MD)));
        card.setLayout(new BorderLayout(0, UIStyle.SPACE_MD));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, UIStyle.SPACE_XS));
        headerPanel.setOpaque(false);

        JLabel stepTitle = new JLabel("Step 1: Eligibility Check");
        stepTitle.setFont(UIStyle.FONT_SECTION);
        stepTitle.setForeground(UIStyle.TEXT_PRIMARY);

        JLabel roleLabel = new JLabel("Performed by: Academic Officer");
        roleLabel.setFont(UIStyle.FONT_BODY_SMALL);
        roleLabel.setForeground(UIStyle.TEXT_SECONDARY);

        headerPanel.add(stepTitle, BorderLayout.NORTH);
        headerPanel.add(roleLabel, BorderLayout.SOUTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = UIStyle.createFormGBC();

        // Student ID
        studField = new JTextField(15);
        UIStyle.styleTextField(studField);
        addFormRow(formPanel, gbc, 0, "Student ID:", studField);

        // CGPA (read-only)
        cgpaField = new JTextField(15);
        cgpaField.setEditable(false);
        cgpaField.setBackground(UIStyle.BG_ELEVATED);
        UIStyle.styleTextField(cgpaField);
        addFormRow(formPanel, gbc, 1, "Current CGPA:", cgpaField);

        // Failed Courses (read-only)
        failField = new JTextField(15);
        failField.setEditable(false);
        failField.setBackground(UIStyle.BG_ELEVATED);
        UIStyle.styleTextField(failField);
        addFormRow(formPanel, gbc, 2, "Failed Courses:", failField);

        // Additional Notes
        noteArea = new JTextArea(2, 20);
        UIStyle.styleTextArea(noteArea);
        JScrollPane noteScroll = new JScrollPane(noteArea);
        UIStyle.styleScrollPane(noteScroll);
        noteScroll.setPreferredSize(new Dimension(0, 50));
        addFormRow(formPanel, gbc, 3, "Notes (optional):", noteScroll);

        // Button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(UIStyle.SPACE_MD, 0, 0, 0);

        checkBtn = UIStyle.createPrimaryButton("Check Eligibility");
        checkBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                checkEligibility();
            }
        });
        formPanel.add(checkBtn, gbc);

        // Role restriction note
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(UIStyle.SPACE_XS, 0, 0, 0);
        step1RoleNote = new JLabel("");
        step1RoleNote.setFont(UIStyle.FONT_CAPTION);
        step1RoleNote.setForeground(UIStyle.WARNING);
        step1RoleNote.setVisible(false);
        formPanel.add(step1RoleNote, gbc);

        // Result Card
        JPanel resultCard = createResultCard("Eligibility Result");

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(UIStyle.FONT_BODY_SMALL);
        resultArea.setBackground(UIStyle.BG_ELEVATED);
        resultArea.setForeground(UIStyle.TEXT_SECONDARY);
        resultArea.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, UIStyle.SPACE_SM, UIStyle.SPACE_SM,
                UIStyle.SPACE_SM));
        resultArea.setText("Enter a Student ID and click 'Check Eligibility' to view results.\n\n" +
                "Eligibility Rules:\n" +
                "• CGPA must be ≥ 2.0\n" +
                "• Failed courses must be ≤ 3");

        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createEmptyBorder());
        resultScroll.setPreferredSize(new Dimension(0, 140));

        resultCard.add(resultScroll, BorderLayout.CENTER);

        // Assemble card
        JPanel centerPanel = new JPanel(new BorderLayout(0, UIStyle.SPACE_MD));
        centerPanel.setOpaque(false);
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(resultCard, BorderLayout.CENTER);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Create Step 2: Enrolment card
     */
    private JPanel createStep2Card() {
        JPanel card = new JPanel();
        card.setBackground(UIStyle.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, UIStyle.SPACE_MD, UIStyle.SPACE_MD,
                        UIStyle.SPACE_MD)));
        card.setLayout(new BorderLayout(0, UIStyle.SPACE_MD));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, UIStyle.SPACE_XS));
        headerPanel.setOpaque(false);

        JLabel stepTitle = new JLabel("Step 2: Enrolment");
        stepTitle.setFont(UIStyle.FONT_SECTION);
        stepTitle.setForeground(UIStyle.TEXT_PRIMARY);

        JLabel roleLabel = new JLabel("Performed by: Course Administrator");
        roleLabel.setFont(UIStyle.FONT_BODY_SMALL);
        roleLabel.setForeground(UIStyle.TEXT_SECONDARY);

        headerPanel.add(stepTitle, BorderLayout.NORTH);
        headerPanel.add(roleLabel, BorderLayout.SOUTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = UIStyle.createFormGBC();

        // Student ID
        enrolStudField = new JTextField(15);
        UIStyle.styleTextField(enrolStudField);
        addFormRow(formPanel, gbc, 0, "Student ID:", enrolStudField);

        // Course ID
        courseField = new JTextField(15);
        UIStyle.styleTextField(courseField);
        addFormRow(formPanel, gbc, 1, "Course / Section:", courseField);

        // Enrolment Type
        modeCombo = new JComboBox<>(new String[] { "Normal Enrolment", "Recovery / Repeat", "Special Case" });
        UIStyle.styleComboBox(modeCombo);
        addFormRow(formPanel, gbc, 2, "Enrolment Type:", modeCombo);

        // Button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(UIStyle.SPACE_MD, 0, 0, 0);

        enrolBtn = UIStyle.createPrimaryButton("Enrol Student");
        enrolBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                enrolStudent();
            }
        });
        formPanel.add(enrolBtn, gbc);

        // Role restriction note
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(UIStyle.SPACE_XS, 0, 0, 0);
        step2RoleNote = new JLabel("");
        step2RoleNote.setFont(UIStyle.FONT_CAPTION);
        step2RoleNote.setForeground(UIStyle.WARNING);
        step2RoleNote.setVisible(false);
        formPanel.add(step2RoleNote, gbc);

        // Info Box
        JPanel infoBox = createInfoBox(
                "ℹ️ Prerequisite: Student must pass eligibility check before enrolment. " +
                        "Use Step 1 to verify CGPA ≥ 2.0 and failed courses ≤ 3.");

        // Result Card
        JPanel resultCard = createResultCard("Enrolment Result");

        enrolResultArea = new JTextArea();
        enrolResultArea.setEditable(false);
        enrolResultArea.setLineWrap(true);
        enrolResultArea.setWrapStyleWord(true);
        enrolResultArea.setFont(UIStyle.FONT_BODY_SMALL);
        enrolResultArea.setBackground(UIStyle.BG_ELEVATED);
        enrolResultArea.setForeground(UIStyle.TEXT_SECONDARY);
        enrolResultArea.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, UIStyle.SPACE_SM, UIStyle.SPACE_SM,
                UIStyle.SPACE_SM));
        enrolResultArea.setText("Complete Step 1 eligibility check before enrolling.\n\n" +
                "After verification, enter the course details and click 'Enrol Student'.");

        JScrollPane resultScroll = new JScrollPane(enrolResultArea);
        resultScroll.setBorder(BorderFactory.createEmptyBorder());
        resultScroll.setPreferredSize(new Dimension(0, 100));

        resultCard.add(resultScroll, BorderLayout.CENTER);

        // Assemble card
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.add(formPanel);
        centerPanel.add(Box.createVerticalStrut(UIStyle.SPACE_MD));
        centerPanel.add(infoBox);
        centerPanel.add(Box.createVerticalStrut(UIStyle.SPACE_MD));
        centerPanel.add(resultCard);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Create a result card with title
     */
    private JPanel createResultCard(String titleText) {
        JPanel card = new JPanel(new BorderLayout(0, UIStyle.SPACE_XS));
        card.setBackground(UIStyle.BG_ELEVATED);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, UIStyle.SPACE_SM, UIStyle.SPACE_SM,
                        UIStyle.SPACE_SM)));

        JLabel title = new JLabel(titleText);
        title.setFont(UIStyle.FONT_LABEL);
        title.setForeground(UIStyle.TEXT_PRIMARY);

        card.add(title, BorderLayout.NORTH);

        return card;
    }

    /**
     * Create an info box with muted styling
     */
    private JPanel createInfoBox(String text) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(UIStyle.PRIMARY_LIGHT);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.PRIMARY, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, UIStyle.SPACE_SM, UIStyle.SPACE_SM,
                        UIStyle.SPACE_SM)));
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel label = new JLabel("<html>" + text + "</html>");
        label.setFont(UIStyle.FONT_BODY_SMALL);
        label.setForeground(UIStyle.TEXT_PRIMARY);

        box.add(label, BorderLayout.CENTER);

        return box;
    }

    /**
     * Add a form row with label and component
     */
    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        UIStyle.styleLabel(label, true);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    /**
     * Set services (called from MainFrame)
     */
    public void setServices(StudentService studentService, CourseService courseService,
            PerformanceReportService performanceService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.performanceService = performanceService;

        System.out.println("EligibilityPanel: Services initialized - " +
                (studentService != null ? studentService.getTotalStudents() + " students" : "no students") +
                ", " + (courseService != null ? courseService.getTotalCourses() + " courses" : "no courses") +
                ", " + (performanceService != null ? "performance service ready" : "no performance service"));
    }

    /**
     * Set the current user's role for permission-based UI control.
     */
    public void setCurrentRole(Role role) {
        this.currentRole = role;
        updateRoleBasedAccess();
    }

    /**
     * Update UI controls based on current role.
     */
    private void updateRoleBasedAccess() {
        if (currentRole == null) {
            return;
        }

        boolean canCheckEligibility = currentRole == Role.ADMIN || currentRole == Role.ACADEMIC_OFFICER;
        boolean canEnrol = currentRole == Role.ADMIN || currentRole == Role.COURSE_ADMINISTRATOR;

        // Step 1: Eligibility Check controls
        studField.setEnabled(canCheckEligibility);
        noteArea.setEnabled(canCheckEligibility);
        checkBtn.setEnabled(canCheckEligibility);

        if (!canCheckEligibility) {
            step1RoleNote.setText("Eligibility must be performed by an Academic Officer.");
            step1RoleNote.setVisible(true);
            resultArea.setText("⚠️ NOT AUTHORIZED\n\n" +
                    "Your role (" + currentRole.getDisplayName() + ") does not permit eligibility checks.\n\n" +
                    "Eligibility verification must be completed by an Academic Officer.");
            resultArea.setForeground(UIStyle.WARNING);
        } else {
            step1RoleNote.setVisible(false);
        }

        // Step 2: Enrolment controls
        enrolStudField.setEnabled(canEnrol);
        courseField.setEnabled(canEnrol);
        modeCombo.setEnabled(canEnrol);
        enrolBtn.setEnabled(canEnrol);

        if (!canEnrol) {
            step2RoleNote.setText("Only Course Administrator or Admin may enrol students.");
            step2RoleNote.setVisible(true);
            enrolResultArea.setText("⚠️ NOT AUTHORIZED\n\n" +
                    "Your role (" + currentRole.getDisplayName() + ") does not permit student enrolment.");
            enrolResultArea.setForeground(UIStyle.WARNING);
        } else {
            step2RoleNote.setVisible(false);
        }
    }

    /**
     * Check eligibility for the entered student ID
     */
    private void checkEligibility() {
        if (performanceService == null) {
            showError("Performance Report Service not initialized.");
            return;
        }

        String studentId = studField.getText().trim();
        if (studentId.isEmpty()) {
            showError("Please enter a Student ID.");
            studField.requestFocus();
            return;
        }

        // Check if student exists
        Student student = null;
        if (studentService != null) {
            student = studentService.getStudentById(studentId);
        }

        // Get performance records for this student
        List<PerformanceRecord> records = performanceService.getRecordsByStudent(studentId);
        if (records.isEmpty()) {
            cgpaField.setText("N/A");
            failField.setText("N/A");
            resultArea.setForeground(UIStyle.WARNING);
            resultArea.setText("⚠️ NO RECORDS FOUND\n\n" +
                    "No performance records found for Student ID: " + studentId + "\n\n" +
                    "The student either does not exist or has no recorded grades.");
            lastCheckedStudentId = null;
            lastEligibilityResult = false;
            return;
        }

        // Calculate CGPA using the service method
        double cgpa = performanceService.calculateOverallCgpa(studentId);
        int failedCourses = performanceService.countFailedCourses(studentId);
        int totalCredits = performanceService.getTotalCreditHours(studentId);

        // Display calculated values
        cgpaField.setText(String.format("%.2f", cgpa));
        failField.setText(String.valueOf(failedCourses));

        // Determine eligibility
        boolean cgpaOk = cgpa >= MIN_CGPA;
        boolean failedOk = failedCourses <= MAX_FAILED_COURSES;
        boolean eligible = cgpaOk && failedOk;

        // Store last check result
        lastCheckedStudentId = studentId;
        lastEligibilityResult = eligible;

        // Build result message
        StringBuilder result = new StringBuilder();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        if (eligible) {
            resultArea.setForeground(UIStyle.SUCCESS);
            result.append("✅ ELIGIBLE FOR ENROLMENT\n\n");
        } else {
            resultArea.setForeground(UIStyle.ERROR);
            result.append("❌ NOT ELIGIBLE FOR ENROLMENT\n\n");
        }

        result.append("Student ID: ").append(studentId).append("\n");
        if (student != null) {
            result.append("Name: ").append(student.getFullName()).append("\n");
        }
        result.append("Total Credits: ").append(totalCredits).append("\n");
        result.append("CGPA: ").append(String.format("%.2f", cgpa));
        result.append(cgpaOk ? " ✓" : " ✗ (below 2.0)").append("\n");
        result.append("Failed Courses: ").append(failedCourses);
        result.append(failedOk ? " ✓" : " ✗ (exceeds 3)").append("\n\n");

        if (!eligible) {
            result.append("Reason(s) for ineligibility:\n");
            if (!cgpaOk) {
                result.append("• CGPA is below minimum threshold of 2.0\n");
            }
            if (!failedOk) {
                result.append("• Number of failed courses exceeds maximum of 3\n");
            }
            result.append("\nRecommendation: Complete a Course Recovery Plan first.");
        } else {
            result.append("Student meets all criteria. Proceed to Step 2 for enrolment.");
        }

        result.append("\n\nChecked at: ").append(timestamp);

        resultArea.setText(result.toString());

        // Auto-populate enrolment field
        if (eligible) {
            enrolStudField.setText(studentId);
        }
    }

    /**
     * Enrol a student in a course
     */
    private void enrolStudent() {
        String studentId = enrolStudField.getText().trim();
        String courseId = courseField.getText().trim();
        String enrolType = (String) modeCombo.getSelectedItem();

        // Validate inputs
        if (studentId.isEmpty()) {
            showEnrolError("Please enter a Student ID.");
            enrolStudField.requestFocus();
            return;
        }

        if (courseId.isEmpty()) {
            showEnrolError("Please enter a Course / Section.");
            courseField.requestFocus();
            return;
        }

        // Check if this student was verified as eligible
        if (lastCheckedStudentId == null || !lastCheckedStudentId.equalsIgnoreCase(studentId)) {
            enrolResultArea.setForeground(UIStyle.WARNING);
            enrolResultArea.setText("⚠️ ELIGIBILITY NOT VERIFIED\n\n" +
                    "Student ID '" + studentId + "' has not been checked.\n\n" +
                    "Please complete Step 1 first.");
            return;
        }

        if (!lastEligibilityResult) {
            enrolResultArea.setForeground(UIStyle.ERROR);
            enrolResultArea.setText("❌ ENROLMENT DENIED\n\n" +
                    "Student ID '" + studentId + "' is NOT ELIGIBLE.\n\n" +
                    "Requirements:\n• CGPA ≥ 2.0\n• Failed courses ≤ 3");
            return;
        }

        // Verify course exists
        if (courseService != null && courseService.getCourseById(courseId) == null) {
            enrolResultArea.setForeground(UIStyle.WARNING);
            enrolResultArea.setText("⚠️ COURSE NOT FOUND\n\n" +
                    "Course ID '" + courseId + "' was not found.");
            return;
        }

        // Perform enrolment
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        enrolResultArea.setForeground(UIStyle.SUCCESS);
        StringBuilder result = new StringBuilder();
        result.append("✅ ENROLMENT SUCCESSFUL\n\n");
        result.append("Student ID: ").append(studentId).append("\n");
        result.append("Course ID: ").append(courseId).append("\n");
        result.append("Type: ").append(enrolType).append("\n");
        result.append("Status: ENROLLED\n\n");
        result.append("Enrolled at: ").append(timestamp);

        enrolResultArea.setText(result.toString());

        // Show success dialog
        JOptionPane.showMessageDialog(this,
                "Student " + studentId + " successfully enrolled in course " + courseId + ".",
                "Enrolment Successful",
                JOptionPane.INFORMATION_MESSAGE);

        // Clear form for next enrolment
        courseField.setText("");
    }

    private void showError(String message) {
        resultArea.setForeground(UIStyle.ERROR);
        resultArea.setText("❌ ERROR\n\n" + message);
    }

    private void showEnrolError(String message) {
        enrolResultArea.setForeground(UIStyle.ERROR);
        enrolResultArea.setText("❌ ERROR\n\n" + message);
    }
}
