package crs.gui;

import crs.model.Role;
import crs.model.User;
import crs.service.CourseService;
import crs.service.PerformanceReportService;
import crs.service.RecoveryPlanService;
import crs.service.StudentService;
import crs.service.UserService;

import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private LoginPanel loginPanel;
    private UserService userService;
    private StudentService studentService;
    private CourseService courseService;
    private PerformanceReportService performanceReportService;
    private RecoveryPlanService recoveryPlanService;
    private JLabel roleInfo;
    private JButton logoutButton;
    private java.util.List<JButton> navButtons = new java.util.ArrayList<>();
    private String currentCard = CARD_DASHBOARD;

    public static final String CARD_LOGIN = "LOGIN";
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_USER_MANAGEMENT = "USER_MANAGEMENT";
    public static final String CARD_COURSE_RECOVERY = "COURSE_RECOVERY";
    public static final String CARD_ELIGIBILITY = "ELIGIBILITY";
    public static final String CARD_PERFORMANCE = "PERFORMANCE";
    public static final String CARD_EMAIL = "EMAIL";
    public static final String CARD_PERFORMANCE_ADMIN = "PERFORMANCE_ADMIN";
    // Student-specific panels
    public static final String CARD_MY_PERFORMANCE = "MY_PERFORMANCE";
    public static final String CARD_MY_RECOVERY = "MY_RECOVERY";

    public MainFrame() {
        setTitle("Course Recovery System (CRS)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(UIStyle.BG_MAIN);

        initLogin();
    }

    private void initLogin() {
        cardLayout = new CardLayout(0, 0);
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyle.BG_MAIN);

        loginPanel = new LoginPanel();
        loginPanel.setLoginListener(new LoginPanel.LoginListener() {
            public void onLoginSuccess() {
                userService = loginPanel.getUserService();
                // Initialize CSV data services
                studentService = new StudentService();
                courseService = new CourseService();
                performanceReportService = new PerformanceReportService();
                recoveryPlanService = new RecoveryPlanService();
                showMainApplication();
            }
        });

        contentPanel.add(loginPanel, CARD_LOGIN);
        add(contentPanel, BorderLayout.CENTER);
        showCard(CARD_LOGIN);
    }

    private void showMainApplication() {
        remove(contentPanel);

        initHeader();
        initSidebar();
        initContent();

        showCard(CARD_DASHBOARD);
        updateUserInfo();

        revalidate();
        repaint();
    }

    private void initHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BorderLayout());
        header.setBackground(UIStyle.NAV_BG);
        header.setPreferredSize(new Dimension(0, 64));

        JLabel title = new JLabel("  Course Recovery System");
        title.setForeground(UIStyle.TEXT_ON_PRIMARY);
        title.setFont(UIStyle.FONT_TITLE);

        roleInfo = new JLabel();
        roleInfo.setForeground(new Color(203, 213, 225));
        roleInfo.setFont(UIStyle.FONT_BODY);
        roleInfo.setHorizontalAlignment(SwingConstants.RIGHT);

        // REFINED: Smaller, rounded logout button
        logoutButton = new JButton("Logout");
        logoutButton.setFont(UIStyle.FONT_BODY_SMALL);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(239, 68, 68));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (JOptionPane.showConfirmDialog(MainFrame.this, "Are you sure you want to logout?",
                        "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    logout();
                }
            }
        });

        // REFINED: 16px gap between label and button, 24px right padding
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 24));
        rightPanel.add(roleInfo);
        rightPanel.add(logoutButton);

        header.add(title, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void updateUserInfo() {
        if (userService != null && userService.getCurrentUser() != null) {
            User currentUser = userService.getCurrentUser();
            roleInfo.setText(String.format("%s • %s", currentUser.getName(),
                    currentUser.getRole().getDisplayName()));
        }
    }

    private void logout() {
        if (userService != null) {
            userService.logout();
        }

        // Remove all components from the frame's content pane
        Container contentPane = getContentPane();
        contentPane.removeAll();

        // Reset the layout
        contentPane.setLayout(new BorderLayout());
        contentPane.setBackground(UIStyle.BG_MAIN);

        // Reset variables (but keep userService for potential reuse)
        cardLayout = null;
        contentPanel = null;
        loginPanel = null;
        studentService = null;
        courseService = null;
        performanceReportService = null;
        recoveryPlanService = null;
        roleInfo = null;
        logoutButton = null;

        // Reinitialize login
        initLogin();

        // Refresh the frame
        revalidate();
        repaint();
    }

    private void initSidebar() {
        navButtons.clear();

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UIStyle.NAVY);

        // REFINED: Reduced sidebar header height by ~25%
        JLabel appLabel = new JLabel("  Navigation");
        appLabel.setForeground(UIStyle.TEXT_SECONDARY);
        appLabel.setFont(UIStyle.FONT_SECTION);
        appLabel.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, UIStyle.SPACE_MD, UIStyle.SPACE_XS, 0)); // Reduced
                                                                                                                      // vertical
                                                                                                                      // padding
        appLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(appLabel);
        sidebar.add(Box.createVerticalStrut(UIStyle.SPACE_XS)); // Reduced strut

        // Get current user's role for permission checks
        Role currentRole = null;
        if (userService != null && userService.getCurrentUser() != null) {
            currentRole = userService.getCurrentUser().getRole();
        }

        // Dashboard - Always visible
        sidebar.add(makeNavButton("Dashboard", CARD_DASHBOARD));

        if (currentRole != null) {
            if (!currentRole.isStudent()) {
                // Staff navigation
                if (currentRole.canAccess("USER_MANAGEMENT")) {
                    sidebar.add(makeNavButton("User Management", CARD_USER_MANAGEMENT));
                }
                if (currentRole.canAccess("COURSE_RECOVERY")) {
                    sidebar.add(makeNavButton("Recovery Plans", CARD_COURSE_RECOVERY));
                }
                if (currentRole.canAccess("ELIGIBILITY")) {
                    sidebar.add(makeNavButton("Eligibility", CARD_ELIGIBILITY));
                }
                if (currentRole.canAccess("PERFORMANCE")) {
                    sidebar.add(makeNavButton("Reports", CARD_PERFORMANCE));
                }
                if (currentRole.canAccess("PERFORMANCE_ADMIN")) {
                    sidebar.add(makeNavButton("Manage Records", CARD_PERFORMANCE_ADMIN));
                }
                if (currentRole.canAccess("EMAIL")) {
                    sidebar.add(makeNavButton("Email", CARD_EMAIL));
                }
            } else {
                // Student navigation
                sidebar.add(makeNavButton("My Performance", CARD_MY_PERFORMANCE));
                sidebar.add(makeNavButton("My Recovery", CARD_MY_RECOVERY));
            }
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("  v1.0 • CRS");
        footer.setForeground(UIStyle.TEXT_MUTED);
        footer.setFont(UIStyle.FONT_CAPTION);
        footer.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, UIStyle.SPACE_MD, UIStyle.SPACE_MD, 0));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(footer);

        add(sidebar, BorderLayout.WEST);

        // Set initial active state
        updateActiveNavButton(CARD_DASHBOARD);
    }

    private JButton makeNavButton(String text, String cardName) {
        JButton btn = UIStyle.createNavButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.putClientProperty("cardName", cardName);
        navButtons.add(btn);

        btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (userService != null && userService.getCurrentUser() != null) {
                    if (userService.getCurrentUser().getRole().canAccess(cardName)) {
                        showCard(cardName);
                        updateActiveNavButton(cardName);
                    } else {
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "You do not have permission to access this section.",
                                "Access Denied", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    showCard(cardName);
                    updateActiveNavButton(cardName);
                }
            }
        });
        return btn;
    }

    private void updateActiveNavButton(String activeCard) {
        currentCard = activeCard;
        for (JButton btn : navButtons) {
            String cardName = (String) btn.getClientProperty("cardName");
            UIStyle.setNavButtonActive(btn, activeCard.equals(cardName));
        }
    }

    private void initContent() {
        if (contentPanel == null) {
            cardLayout = new CardLayout(0, 0);
            contentPanel = new JPanel(cardLayout);
            contentPanel.setBackground(UIStyle.BG_MAIN);
        }

        // Get current role
        Role currentRole = null;
        if (userService != null && userService.getCurrentUser() != null) {
            currentRole = userService.getCurrentUser().getRole();
        }

        // Create panels with service references
        DashboardPanel dashboardPanel = new DashboardPanel();
        if (studentService != null && courseService != null) {
            dashboardPanel.setServices(studentService, courseService);
        }
        // Set navigation callbacks for Quick Actions buttons (only for non-students)
        if (currentRole != null && !currentRole.isStudent()) {
            dashboardPanel.setNavigationCallbacks(
                    () -> showCard(CARD_USER_MANAGEMENT),
                    () -> showCard(CARD_COURSE_RECOVERY),
                    () -> showCard(CARD_ELIGIBILITY),
                    () -> showCard(CARD_PERFORMANCE));
        }

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);

        // === STAFF/ADMIN PANELS ===
        if (currentRole != null && !currentRole.isStudent()) {
            UserManagementPanel userPanel = new UserManagementPanel();
            if (userService != null) {
                userPanel.setUserService(userService);
            }
            if (studentService != null) {
                userPanel.setStudentService(studentService);
            }
            // Pass role for permission checks within panel
            userPanel.setCurrentRole(currentRole);
            contentPanel.add(userPanel, CARD_USER_MANAGEMENT);

            CourseRecoveryPanel recoveryPanel = new CourseRecoveryPanel();
            if (studentService != null && courseService != null && recoveryPlanService != null) {
                recoveryPanel.setServices(studentService, courseService, recoveryPlanService);
            }
            contentPanel.add(recoveryPanel, CARD_COURSE_RECOVERY);

            EligibilityPanel eligibilityPanel = new EligibilityPanel();
            if (studentService != null && courseService != null && performanceReportService != null) {
                eligibilityPanel.setServices(studentService, courseService, performanceReportService);
            }
            // Pass role for permission checks within panel
            eligibilityPanel.setCurrentRole(currentRole);
            contentPanel.add(eligibilityPanel, CARD_ELIGIBILITY);

            PerformanceReportPanel performancePanel = new PerformanceReportPanel();
            if (studentService != null && performanceReportService != null) {
                performancePanel.setServices(studentService, performanceReportService);
            }
            contentPanel.add(performancePanel, CARD_PERFORMANCE);

            EmailNotificationPanel emailPanel = new EmailNotificationPanel();
            if (userService != null) {
                emailPanel.setUserService(userService);
            }
            contentPanel.add(emailPanel, CARD_EMAIL);

            // Performance Admin panel
            boolean allowPerformanceAdmin = currentRole.canAccess("PERFORMANCE_ADMIN");
            if (allowPerformanceAdmin) {
                PerformanceReportManagementPanel performanceAdminPanel = new PerformanceReportManagementPanel();
                if (studentService != null && performanceReportService != null) {
                    performanceAdminPanel.setServices(studentService, performanceReportService);
                }
                contentPanel.add(performanceAdminPanel, CARD_PERFORMANCE_ADMIN);
            }
        }

        // === STUDENT-SPECIFIC PANELS ===
        if (currentRole != null && currentRole.isStudent()) {
            StudentPerformancePanel myPerformancePanel = new StudentPerformancePanel();
            if (userService != null && studentService != null && performanceReportService != null) {
                myPerformancePanel.setServices(userService, studentService, performanceReportService);
            }
            contentPanel.add(myPerformancePanel, CARD_MY_PERFORMANCE);

            StudentRecoveryPanel myRecoveryPanel = new StudentRecoveryPanel();
            if (userService != null && recoveryPlanService != null) {
                myRecoveryPanel.setServices(userService, recoveryPlanService);
            }
            contentPanel.add(myRecoveryPanel, CARD_MY_RECOVERY);
        }

        add(contentPanel, BorderLayout.CENTER);

        showCard(CARD_DASHBOARD);
    }

    private void showCard(String name) {
        if (cardLayout != null && contentPanel != null) {
            cardLayout.show(contentPanel, name);
        }
    }

    public UserService getUserService() {
        return userService;
    }

    public StudentService getStudentService() {
        return studentService;
    }

    public CourseService getCourseService() {
        return courseService;
    }
}
