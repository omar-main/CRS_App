package crs.gui;

import crs.service.CourseService;
import crs.service.StudentService;

import java.awt.*;
import javax.swing.*;

/**
 * Dashboard panel showing overview statistics and quick actions.
 * Styled with Frost Light theme.
 */
public class DashboardPanel extends JPanel {

    private StudentService studentService;
    private CourseService courseService;
    private JPanel studentsCard;
    private JPanel coursesCard;
    private JPanel atRiskCard;
    private Runnable onNavigateToUserManagement;
    private Runnable onNavigateToRecovery;
    private Runnable onNavigateToEligibility;
    private Runnable onNavigateToPerformance;

    public DashboardPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_LG, UIStyle.SPACE_LG));
        setBorder(UIStyle.createPanelPadding());

        initComponents();
    }

    private void initComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout(0, UIStyle.SPACE_XS));
        header.setOpaque(false);

        JLabel title = UIStyle.createSectionTitle("Dashboard");
        JLabel subtitle = UIStyle.createSectionSubtitle(
                "Welcome to the Course Recovery System. View key metrics and access quick actions.");

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        // Main content
        JPanel mainContent = new JPanel(new BorderLayout(UIStyle.SPACE_LG, UIStyle.SPACE_LG));
        mainContent.setOpaque(false);

        // Stats row (horizontal)
        JPanel statsRow = new JPanel(new GridLayout(1, 3, UIStyle.SPACE_MD, 0));
        statsRow.setOpaque(false);

        studentsCard = createMetricCard("TOTAL STUDENTS", "—", "Students registered in CRS", UIStyle.PRIMARY);
        coursesCard = createMetricCard("TOTAL COURSES", "—", "Available course offerings", UIStyle.SUCCESS);
        atRiskCard = createMetricCard("AT-RISK", "—", "Students requiring attention", UIStyle.WARNING);

        statsRow.add(studentsCard);
        statsRow.add(coursesCard);
        statsRow.add(atRiskCard);

        // Quick Actions card
        JPanel actionsCard = UIStyle.createCardContainer();
        actionsCard.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_MD));

        JPanel actionsHeader = new JPanel(new BorderLayout(0, UIStyle.SPACE_XS));
        actionsHeader.setOpaque(false);
        actionsHeader.add(UIStyle.createSectionTitle("Quick Actions"), BorderLayout.NORTH);
        actionsHeader.add(UIStyle.createSectionSubtitle("Common tasks and shortcuts"), BorderLayout.SOUTH);

        JPanel buttonsGrid = new JPanel(new GridLayout(1, 4, UIStyle.SPACE_MD, 0));
        buttonsGrid.setOpaque(false);
        buttonsGrid.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, 0, 0, 0));

        JButton addUserBtn = createQuickActionButton("Add User", "Create new student or staff account");
        addUserBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (onNavigateToUserManagement != null)
                    onNavigateToUserManagement.run();
            }
        });

        JButton recoveryBtn = createQuickActionButton("Recovery Plans", "View and manage recovery plans");
        recoveryBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (onNavigateToRecovery != null)
                    onNavigateToRecovery.run();
            }
        });

        JButton eligibilityBtn = createQuickActionButton("Eligibility", "Check student eligibility");
        eligibilityBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (onNavigateToEligibility != null)
                    onNavigateToEligibility.run();
            }
        });

        JButton reportBtn = createQuickActionButton("Reports", "Generate performance reports");
        reportBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (onNavigateToPerformance != null)
                    onNavigateToPerformance.run();
            }
        });

        buttonsGrid.add(addUserBtn);
        buttonsGrid.add(recoveryBtn);
        buttonsGrid.add(eligibilityBtn);
        buttonsGrid.add(reportBtn);

        actionsCard.add(actionsHeader, BorderLayout.NORTH);
        actionsCard.add(buttonsGrid, BorderLayout.CENTER);

        mainContent.add(statsRow, BorderLayout.NORTH);
        mainContent.add(actionsCard, BorderLayout.CENTER);

        // System Notices
        JPanel noticesCard = UIStyle.createCardContainer();
        noticesCard.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));

        JLabel noticesTitle = UIStyle.createSectionTitle("System Notices");

        JTextArea noticesArea = new JTextArea();
        noticesArea.setEditable(false);
        UIStyle.styleTextArea(noticesArea);
        noticesArea.setText(
                "• Academic Officers can manage recovery plans and run eligibility checks.\n" +
                        "• Course Administrators can enrol students and manage performance records.\n" +
                        "• Students can view their own performance and recovery plans.\n" +
                        "• For technical support, contact your system administrator.");

        noticesCard.add(noticesTitle, BorderLayout.NORTH);
        noticesCard.add(noticesArea, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(mainContent, BorderLayout.CENTER);
        add(noticesCard, BorderLayout.SOUTH);
    }

    /**
     * Create a metric card with Frost styling.
     */
    private JPanel createMetricCard(String title, String value, String subtitle, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));
        card.setBackground(UIStyle.BG_SURFACE);
        card.setBorder(UIStyle.createCardBorder());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(UIStyle.TEXT_SECONDARY);
        titleLabel.setFont(UIStyle.FONT_CAPTION);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(accentColor);
        valueLabel.setFont(UIStyle.FONT_CARD_VALUE);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setForeground(UIStyle.TEXT_MUTED);
        subLabel.setFont(UIStyle.FONT_CAPTION);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Create a quick action button with Frost styling.
     */
    private JButton createQuickActionButton(String title, String description) {
        JButton btn = new JButton("<html><center><b>" + title + "</b><br><small style='color:#64748B'>" + description
                + "</small></center></html>");
        btn.setFocusPainted(false);
        btn.setBackground(UIStyle.BG_ELEVATED);
        btn.setForeground(UIStyle.TEXT_PRIMARY);
        btn.setFont(UIStyle.FONT_BODY);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, UIStyle.SPACE_SM, UIStyle.SPACE_MD,
                        UIStyle.SPACE_SM)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 90));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(UIStyle.PRIMARY_LIGHT);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIStyle.PRIMARY, 1),
                        BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, UIStyle.SPACE_SM, UIStyle.SPACE_MD,
                                UIStyle.SPACE_SM)));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(UIStyle.BG_ELEVATED);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                        BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, UIStyle.SPACE_SM, UIStyle.SPACE_MD,
                                UIStyle.SPACE_SM)));
            }
        });

        return btn;
    }

    public void setServices(StudentService studentService, CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
        updateStatistics();
    }

    public void setNavigationCallbacks(Runnable onNavigateToUserManagement,
            Runnable onNavigateToRecovery,
            Runnable onNavigateToEligibility,
            Runnable onNavigateToPerformance) {
        this.onNavigateToUserManagement = onNavigateToUserManagement;
        this.onNavigateToRecovery = onNavigateToRecovery;
        this.onNavigateToEligibility = onNavigateToEligibility;
        this.onNavigateToPerformance = onNavigateToPerformance;
    }

    private void updateStatistics() {
        if (studentService != null && studentsCard != null) {
            int totalStudents = studentService.getTotalStudents();
            updateMetricValue(studentsCard, String.valueOf(totalStudents));
        }
        if (courseService != null && coursesCard != null) {
            int totalCourses = courseService.getTotalCourses();
            updateMetricValue(coursesCard, String.valueOf(totalCourses));
        }
    }

    private void updateMetricValue(JPanel card, String value) {
        Component center = ((BorderLayout) card.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (center instanceof JLabel) {
            ((JLabel) center).setText(value);
        }
    }
}
