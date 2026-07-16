package crs.gui;

import crs.model.RecoveryPlan;
import crs.model.RecoveryStatus;
import crs.service.CourseService;
import crs.service.RecoveryPlanService;
import crs.service.StudentService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel for managing course recovery plans.
 * Redesigned with Frost Light theme, sectioned form, and table search/filter.
 */
public class CourseRecoveryPanel extends JPanel {

    private StudentService studentService;
    private CourseService courseService;
    private RecoveryPlanService recoveryPlanService;

    // Form fields
    private JTextField studentField;
    private JTextField courseField;
    private JComboBox<String> componentCombo;
    private JTextArea planArea;
    private JTextField milestoneField;
    private JComboBox<String> statusCombo;
    private JLabel attemptLabel;

    // Table
    private JTable planTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilterCombo;
    private JLabel rowCountLabel;

    // All plans (unfiltered)
    private List<RecoveryPlan> allPlans = new ArrayList<>();

    // Currently selected plan ID (for update/remove)
    private String selectedPlanId;

    public CourseRecoveryPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        initComponents();
        refreshTable();
    }

    private void initComponents() {
        // ==================== HEADER ====================
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Course Recovery Plans");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIStyle.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Record and track recovery plans for students who failed or are at risk in specific courses.");
        subtitle.setFont(UIStyle.FONT_BODY);
        subtitle.setForeground(UIStyle.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(Box.createVerticalStrut(UIStyle.SPACE_SM));
        header.add(title);
        header.add(Box.createVerticalStrut(UIStyle.SPACE_XS));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(UIStyle.SPACE_LG));

        // ==================== MAIN CONTENT (Two Columns) ====================
        JPanel main = new JPanel(new GridLayout(1, 2, UIStyle.SPACE_LG, 0));
        main.setOpaque(false);

        // Left: Form Card
        JPanel formCard = createFormCard();

        // Right: Table Card
        JPanel tableCard = createTableCard();

        main.add(formCard);
        main.add(tableCard);

        add(header, BorderLayout.NORTH);
        add(main, BorderLayout.CENTER);
    }

    /**
     * Create the form card with four sections
     */
    private JPanel createFormCard() {
        JPanel card = new JPanel();
        card.setBackground(UIStyle.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, UIStyle.SPACE_MD, UIStyle.SPACE_MD,
                        UIStyle.SPACE_MD)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // ========== SECTION 1: Student Info ==========
        card.add(createSectionHeader("Student Information"));
        card.add(Box.createVerticalStrut(UIStyle.SPACE_SM));

        JPanel studentInfoSection = new JPanel(new GridBagLayout());
        studentInfoSection.setOpaque(false);
        GridBagConstraints gbc = UIStyle.createFormGBC();

        // Student ID
        studentField = new JTextField(15);
        UIStyle.styleTextField(studentField);
        addFormField(studentInfoSection, gbc, 0, "Student ID:", studentField);

        // Course ID
        courseField = new JTextField(15);
        UIStyle.styleTextField(courseField);
        addFormField(studentInfoSection, gbc, 1, "Course ID:", courseField);

        // Attempt (read-only)
        attemptLabel = new JLabel("Will be calculated automatically");
        attemptLabel.setForeground(UIStyle.TEXT_SECONDARY);
        attemptLabel.setFont(UIStyle.FONT_BODY_SMALL.deriveFont(Font.ITALIC));
        addFormField(studentInfoSection, gbc, 2, "Attempt:", attemptLabel);

        card.add(studentInfoSection);
        card.add(Box.createVerticalStrut(UIStyle.SPACE_MD));

        // ========== SECTION 2: Plan Details ==========
        card.add(createSectionHeader("Plan Details"));
        card.add(Box.createVerticalStrut(UIStyle.SPACE_SM));

        JPanel detailsSection = new JPanel(new GridBagLayout());
        detailsSection.setOpaque(false);
        gbc = UIStyle.createFormGBC();

        // Failed Component
        componentCombo = new JComboBox<>(new String[] { "Assignment", "Exam", "Project", "Quiz", "Others" });
        UIStyle.styleComboBox(componentCombo);
        addFormField(detailsSection, gbc, 0, "Failed Component:", componentCombo);

        // Target Timeline
        milestoneField = new JTextField(15);
        UIStyle.styleTextField(milestoneField);
        addFormField(detailsSection, gbc, 1, "Target Timeline:", milestoneField);

        // Status
        statusCombo = new JComboBox<>();
        for (RecoveryStatus status : RecoveryStatus.values()) {
            statusCombo.addItem(status.getDisplayName());
        }
        UIStyle.styleComboBox(statusCombo);
        addFormField(detailsSection, gbc, 2, "Status:", statusCombo);

        card.add(detailsSection);
        card.add(Box.createVerticalStrut(UIStyle.SPACE_MD));

        // ========== SECTION 3: Action Plan ==========
        card.add(createSectionHeader("Action Plan"));
        card.add(Box.createVerticalStrut(UIStyle.SPACE_SM));

        planArea = new JTextArea(5, 20);
        UIStyle.styleTextArea(planArea);
        JScrollPane planScroll = new JScrollPane(planArea);
        UIStyle.styleScrollPane(planScroll);
        planScroll.setPreferredSize(new Dimension(0, 120));
        planScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(planScroll);
        card.add(Box.createVerticalStrut(UIStyle.SPACE_LG));

        // ========== SECTION 4: Buttons ==========
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, UIStyle.SPACE_SM, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addBtn = UIStyle.createPrimaryButton("Add Plan");
        JButton updateBtn = UIStyle.createSecondaryButton("Update");
        JButton removeBtn = UIStyle.createDangerButton("Remove");
        JButton clearBtn = UIStyle.createSecondaryButton("Clear");

        addBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                addPlan();
            }
        });
        updateBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updatePlan();
            }
        });
        removeBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                removePlan();
            }
        });
        clearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clearForm();
            }
        });

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(removeBtn);
        buttonPanel.add(clearBtn);

        card.add(buttonPanel);
        card.add(Box.createVerticalGlue());

        return card;
    }

    /**
     * Create a section header label
     */
    private JLabel createSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIStyle.FONT_SECTION);
        label.setForeground(UIStyle.TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER));
        return label;
    }

    /**
     * Add a form field row
     */
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        UIStyle.styleLabel(label, true);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    /**
     * Create the table card with search and filter
     */
    private JPanel createTableCard() {
        JPanel card = new JPanel();
        card.setBackground(UIStyle.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, UIStyle.SPACE_MD, UIStyle.SPACE_MD,
                        UIStyle.SPACE_MD)));
        card.setLayout(new BorderLayout(0, UIStyle.SPACE_MD));

        // Header with title
        JLabel tableTitle = new JLabel("Existing Recovery Plans");
        tableTitle.setFont(UIStyle.FONT_SECTION);
        tableTitle.setForeground(UIStyle.TEXT_PRIMARY);

        // Controls row: Search + Status Filter
        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, UIStyle.SPACE_SM, 0));
        controlsRow.setOpaque(false);

        searchField = new JTextField(15);
        UIStyle.styleTextField(searchField);
        searchField.putClientProperty("JTextField.placeholderText", "Search...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterTable();
            }
        });

        statusFilterCombo = new JComboBox<>(
                new String[] { "All Status", "Pending", "In Progress", "Completed", "Failed" });
        UIStyle.styleComboBox(statusFilterCombo);
        statusFilterCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                filterTable();
            }
        });

        controlsRow.add(new JLabel("Search:"));
        controlsRow.add(searchField);
        controlsRow.add(Box.createHorizontalStrut(UIStyle.SPACE_MD));
        controlsRow.add(new JLabel("Status:"));
        controlsRow.add(statusFilterCombo);

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout(0, UIStyle.SPACE_SM));
        headerPanel.setOpaque(false);
        headerPanel.add(tableTitle, BorderLayout.NORTH);
        headerPanel.add(controlsRow, BorderLayout.SOUTH);

        // Table
        String[] cols = { "Plan ID", "Student ID", "Course ID", "Component", "Attempt", "Status" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        planTable = new JTable(tableModel);
        UIStyle.styleTable(planTable);
        planTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Table selection listener
        planTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedPlanToForm();
            }
        });

        JScrollPane scroll = new JScrollPane(planTable);
        UIStyle.styleScrollPane(scroll);

        // Footer with row count
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.setOpaque(false);
        rowCountLabel = new JLabel("Plans: 0");
        rowCountLabel.setFont(UIStyle.FONT_BODY_SMALL);
        rowCountLabel.setForeground(UIStyle.TEXT_SECONDARY);
        footer.add(rowCountLabel);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Set services (called from MainFrame)
     */
    public void setServices(StudentService studentService, CourseService courseService,
            RecoveryPlanService recoveryPlanService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.recoveryPlanService = recoveryPlanService;

        System.out.println("CourseRecoveryPanel: Services initialized - " +
                (studentService != null ? studentService.getTotalStudents() + " students" : "no students") +
                ", " + (courseService != null ? courseService.getTotalCourses() + " courses" : "no courses") +
                ", " + (recoveryPlanService != null ? recoveryPlanService.getTotalPlans() + " recovery plans"
                        : "no recovery plans"));

        refreshTable();
    }

    /**
     * Refresh table with all plans
     */
    private void refreshTable() {
        if (recoveryPlanService == null) {
            return;
        }

        allPlans = recoveryPlanService.getAllPlans();
        filterTable();
    }

    /**
     * Filter table based on search and status
     */
    private void filterTable() {
        tableModel.setRowCount(0);

        String searchText = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        String statusFilter = statusFilterCombo != null ? (String) statusFilterCombo.getSelectedItem() : "All Status";

        int count = 0;
        for (RecoveryPlan plan : allPlans) {
            // Status filter
            if (!"All Status".equals(statusFilter)) {
                if (!plan.getStatus().getDisplayName().equals(statusFilter)) {
                    continue;
                }
            }

            // Search filter
            if (!searchText.isEmpty()) {
                String combined = (plan.getPlanId() + " " + plan.getStudentId() + " " +
                        plan.getCourseId() + " " + plan.getFailedComponent()).toLowerCase();
                if (!combined.contains(searchText)) {
                    continue;
                }
            }

            tableModel.addRow(new Object[] {
                    plan.getPlanId(),
                    plan.getStudentId(),
                    plan.getCourseId(),
                    plan.getFailedComponent(),
                    plan.getAttemptNumber(),
                    plan.getStatus().getDisplayName()
            });
            count++;
        }

        // Update row count
        if (rowCountLabel != null) {
            if (count == allPlans.size()) {
                rowCountLabel.setText("Plans: " + count);
            } else {
                rowCountLabel.setText("Showing " + count + " of " + allPlans.size() + " plans");
            }
        }
    }

    /**
     * Add a new recovery plan
     */
    private void addPlan() {
        if (recoveryPlanService == null) {
            JOptionPane.showMessageDialog(this,
                    "Recovery Plan Service not initialized.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate mandatory fields
        String studentId = studentField.getText().trim();
        String courseId = courseField.getText().trim();
        String actionPlan = planArea.getText().trim();
        String failedComponent = (String) componentCombo.getSelectedItem();

        if (studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Student ID is required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            studentField.requestFocus();
            return;
        }
        if (courseId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Course ID is required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            courseField.requestFocus();
            return;
        }
        if (actionPlan.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Action Plan is required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            planArea.requestFocus();
            return;
        }

        // Check if max attempts exceeded
        if (!recoveryPlanService.canAddPlan(studentId, courseId)) {
            JOptionPane.showMessageDialog(this,
                    "Maximum 3 attempts reached for this student and course.\n" +
                            "Cannot create a new recovery plan.",
                    "Maximum Attempts Exceeded", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create and add plan
        RecoveryPlan plan = new RecoveryPlan();
        plan.setStudentId(studentId);
        plan.setCourseId(courseId);
        plan.setFailedComponent(failedComponent);
        plan.setActionPlan(actionPlan);
        plan.setMilestones(milestoneField.getText().trim());
        plan.setStatus(RecoveryStatus.fromString((String) statusCombo.getSelectedItem()));

        RecoveryPlan added = recoveryPlanService.addPlan(plan);
        if (added != null) {
            JOptionPane.showMessageDialog(this,
                    "Recovery plan added successfully!\n" +
                            "Plan ID: " + added.getPlanId() + "\n" +
                            "Attempt: " + added.getAttemptDescription(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to add recovery plan.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Update the selected recovery plan
     */
    private void updatePlan() {
        if (recoveryPlanService == null) {
            JOptionPane.showMessageDialog(this,
                    "Recovery Plan Service not initialized.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedPlanId == null || selectedPlanId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a plan from the table to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate mandatory fields
        String actionPlan = planArea.getText().trim();
        if (actionPlan.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Action Plan is required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            planArea.requestFocus();
            return;
        }

        RecoveryPlan existing = recoveryPlanService.getPlanById(selectedPlanId);
        if (existing == null) {
            JOptionPane.showMessageDialog(this,
                    "Selected plan not found.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Update modifiable fields
        existing.setFailedComponent((String) componentCombo.getSelectedItem());
        existing.setActionPlan(actionPlan);
        existing.setMilestones(milestoneField.getText().trim());
        existing.setStatus(RecoveryStatus.fromString((String) statusCombo.getSelectedItem()));

        if (recoveryPlanService.updatePlan(existing)) {
            JOptionPane.showMessageDialog(this,
                    "Recovery plan updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update recovery plan.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Remove the selected recovery plan
     */
    private void removePlan() {
        if (recoveryPlanService == null) {
            JOptionPane.showMessageDialog(this,
                    "Recovery Plan Service not initialized.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedPlanId == null || selectedPlanId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a plan from the table to remove.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove this recovery plan?\n" +
                        "Plan ID: " + selectedPlanId,
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (recoveryPlanService.removePlan(selectedPlanId)) {
                JOptionPane.showMessageDialog(this,
                        "Recovery plan removed successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to remove recovery plan.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Load the selected table row into the form
     */
    private void loadSelectedPlanToForm() {
        int selectedRow = planTable.getSelectedRow();
        if (selectedRow < 0 || recoveryPlanService == null) {
            return;
        }

        selectedPlanId = (String) tableModel.getValueAt(selectedRow, 0);
        RecoveryPlan plan = recoveryPlanService.getPlanById(selectedPlanId);

        if (plan != null) {
            studentField.setText(plan.getStudentId());
            courseField.setText(plan.getCourseId());
            componentCombo.setSelectedItem(plan.getFailedComponent());
            planArea.setText(plan.getActionPlan());
            milestoneField.setText(plan.getMilestones());
            statusCombo.setSelectedItem(plan.getStatus().getDisplayName());
            attemptLabel.setText(plan.getAttemptDescription());

            // Disable student/course fields when editing (can't change these)
            studentField.setEditable(false);
            courseField.setEditable(false);
        }
    }

    /**
     * Clear the form
     */
    private void clearForm() {
        selectedPlanId = null;
        studentField.setText("");
        courseField.setText("");
        componentCombo.setSelectedIndex(0);
        planArea.setText("");
        milestoneField.setText("");
        statusCombo.setSelectedIndex(0);
        attemptLabel.setText("Will be calculated automatically");

        // Re-enable student/course fields for new entry
        studentField.setEditable(true);
        courseField.setEditable(true);

        planTable.clearSelection();
    }
}
