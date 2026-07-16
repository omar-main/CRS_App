package crs.gui;

import crs.model.RecoveryPlan;
import crs.model.User;
import crs.service.RecoveryPlanService;
import crs.service.UserService;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Student-specific panel for viewing their own recovery plans.
 * Students can only see their own plans, not other students'.
 */
public class StudentRecoveryPanel extends JPanel {

    private UserService userService;
    private RecoveryPlanService recoveryPlanService;

    private JTable plansTable;
    private DefaultTableModel tableModel;
    private JTextArea detailsArea;

    public StudentRecoveryPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        initComponents();
    }

    private void initComponents() {
        // Header
        JLabel title = UIStyle.createSectionTitle("My Recovery Plans");
        JLabel subtitle = UIStyle.createSectionSubtitle(
                "View your course recovery plans and progress.");

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        // Plans table
        String[] columns = { "Plan ID", "Course ID", "Attempt", "Status", "Created" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only for students
            }
        };
        plansTable = new JTable(tableModel);
        UIStyle.styleTable(plansTable);
        JScrollPane tableScroll = new JScrollPane(plansTable);
        UIStyle.styleScrollPane(tableScroll);
        tableScroll.setPreferredSize(new Dimension(0, 200));

        // Details area
        detailsArea = new JTextArea(10, 50);
        detailsArea.setEditable(false);
        UIStyle.styleTextArea(detailsArea);
        detailsArea.setText("Select a recovery plan from the table above to view details.\n\n" +
                "If you have no recovery plans, this means you have not been enrolled " +
                "in any course recovery program.");
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        UIStyle.styleScrollPane(detailsScroll);

        // Table selection listener
        plansTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showPlanDetails();
            }
        });

        // Refresh button
        JButton refreshBtn = UIStyle.createPrimaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadRecoveryPlans());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshBtn);

        // Layout
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(tableScroll, BorderLayout.NORTH);
        centerPanel.add(detailsScroll, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Set services and load plans.
     */
    public void setServices(UserService userService, RecoveryPlanService recoveryPlanService) {
        this.userService = userService;
        this.recoveryPlanService = recoveryPlanService;
        loadRecoveryPlans();
    }

    /**
     * Load recovery plans for the current student.
     */
    private void loadRecoveryPlans() {
        if (userService == null || userService.getCurrentUser() == null) {
            detailsArea.setText("Error: No user logged in.");
            return;
        }

        User currentUser = userService.getCurrentUser();
        String studentId = currentUser.getUserId();

        // Clear existing data
        tableModel.setRowCount(0);

        if (recoveryPlanService == null) {
            detailsArea.setText("Recovery Plan service not available.");
            return;
        }

        // Get only this student's plans
        List<RecoveryPlan> allPlans = recoveryPlanService.getAllPlans();
        List<RecoveryPlan> myPlans = allPlans.stream()
                .filter(p -> p.getStudentId().equalsIgnoreCase(studentId))
                .toList();

        if (myPlans.isEmpty()) {
            detailsArea.setText("You have no recovery plans.\n\n" +
                    "This means you are not currently enrolled in any course recovery program.\n\n" +
                    "If you believe you should have a recovery plan, please contact your Academic Officer.");
            return;
        }

        // Populate table
        for (RecoveryPlan plan : myPlans) {
            tableModel.addRow(new Object[] {
                    plan.getPlanId(),
                    plan.getCourseId(),
                    "Attempt " + plan.getAttemptNumber(),
                    plan.getStatus().getDisplayName(),
                    plan.getCreatedAt()
            });
        }

        detailsArea.setText("Select a plan from the table to view its details.");
    }

    /**
     * Show details for the selected plan.
     */
    private void showPlanDetails() {
        int row = plansTable.getSelectedRow();
        if (row < 0 || recoveryPlanService == null) {
            return;
        }

        String planId = (String) tableModel.getValueAt(row, 0);
        RecoveryPlan plan = recoveryPlanService.getPlanById(planId);

        if (plan == null) {
            detailsArea.setText("Could not load plan details.");
            return;
        }

        StringBuilder details = new StringBuilder();
        details.append("=== Recovery Plan Details ===\n\n");
        details.append("Plan ID: ").append(plan.getPlanId()).append("\n");
        details.append("Course: ").append(plan.getCourseId()).append("\n");
        details.append("Failed Component: ").append(plan.getFailedComponent()).append("\n");
        details.append("Attempt: ").append(plan.getAttemptNumber())
                .append(" - ").append(plan.getAttemptDescription()).append("\n");
        details.append("Status: ").append(plan.getStatus().getDisplayName()).append("\n\n");

        details.append("=== Action Plan ===\n");
        details.append(plan.getActionPlan() != null ? plan.getActionPlan() : "No action plan specified.");
        details.append("\n\n");

        details.append("=== Milestones ===\n");
        details.append(plan.getMilestones() != null ? plan.getMilestones() : "No milestones specified.");
        details.append("\n\n");

        details.append("Created: ").append(plan.getCreatedAt()).append("\n");
        details.append("Last Updated: ").append(plan.getUpdatedAt()).append("\n");

        detailsArea.setText(details.toString());
    }
}
