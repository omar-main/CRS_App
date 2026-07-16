package crs.gui;

import crs.model.Role;
import crs.model.Student;
import crs.model.User;
import crs.service.EmailService;
import crs.service.StudentService;
import crs.service.UserService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * User Management Panel with inline table editing, status pills, and modern
 * search/filter controls.
 * Matches Frost Light theme design system.
 */
public class UserManagementPanel extends JPanel {

    private UserService userService;
    private StudentService studentService;
    private Role currentRole;

    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> roleFilterCombo;
    private JLabel rowCountLabel;
    private JButton deleteUserButton;

    // All users (unfiltered)
    private List<User> allUsers = new ArrayList<>();

    // Column indices
    private static final int COL_USER_ID = 0;
    private static final int COL_USERNAME = 1;
    private static final int COL_NAME = 2;
    private static final int COL_EMAIL = 3;
    private static final int COL_ROLE = 4;
    private static final int COL_STATUS = 5;

    public UserManagementPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(0, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        initComponents();
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
        refreshTable();
    }

    public void setStudentService(StudentService studentService) {
        this.studentService = studentService;
    }

    public void setCurrentRole(Role role) {
        this.currentRole = role;
    }

    private boolean canManageUsers() {
        return currentRole != null && currentRole.canManageUsers();
    }

    private void initComponents() {
        // ==================== HEADER SECTION ====================
        JPanel headerSection = new JPanel();
        headerSection.setLayout(new BoxLayout(headerSection, BoxLayout.Y_AXIS));
        headerSection.setOpaque(false);
        headerSection.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Title (centered)
        JLabel title = new JLabel("User Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIStyle.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle (centered)
        JLabel subtitle = new JLabel(
                "Manage all users in one place. Control access, assign roles, and monitor activity across your platform.");
        subtitle.setFont(UIStyle.FONT_BODY);
        subtitle.setForeground(UIStyle.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerSection.add(Box.createVerticalStrut(UIStyle.SPACE_SM));
        headerSection.add(title);
        headerSection.add(Box.createVerticalStrut(UIStyle.SPACE_XS));
        headerSection.add(subtitle);
        headerSection.add(Box.createVerticalStrut(UIStyle.SPACE_LG));

        // ==================== CONTROLS ROW ====================
        JPanel controlsRow = new JPanel(new BorderLayout(UIStyle.SPACE_MD, 0));
        controlsRow.setOpaque(false);

        // Left side: Search + Filter
        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, UIStyle.SPACE_SM, 0));
        leftControls.setOpaque(false);

        // Search field with icon
        searchField = new JTextField(20);
        searchField.setFont(UIStyle.FONT_BODY);
        searchField.setBackground(UIStyle.BG_SURFACE);
        searchField.setForeground(UIStyle.TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        searchField.putClientProperty("JTextField.placeholderText", "Search");

        // Add search listener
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

        // Role filter dropdown
        roleFilterCombo = new JComboBox<>(
                new String[] { "All Roles", "Student", "Academic Officer", "Course Administrator", "Admin" });
        roleFilterCombo.setFont(UIStyle.FONT_BODY);
        roleFilterCombo.setBackground(UIStyle.BG_SURFACE);
        roleFilterCombo.setForeground(UIStyle.TEXT_PRIMARY);
        roleFilterCombo.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER, 1));
        roleFilterCombo.setPreferredSize(new Dimension(160, 40));
        roleFilterCombo.addActionListener(e -> filterTable());

        leftControls.add(searchField);
        leftControls.add(roleFilterCombo);

        // Right side: Add User button + Import
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, UIStyle.SPACE_SM, 0));
        rightControls.setOpaque(false);

        JButton importButton = UIStyle.createSecondaryButton("Import CSV");
        importButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                importStudentsFromCSV();
            }
        });

        deleteUserButton = UIStyle.createSecondaryButton("Delete User");
        deleteUserButton.setEnabled(false); // Disabled until row selected
        deleteUserButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteSelectedUser();
            }
        });

        JButton addUserButton = UIStyle.createPrimaryButton("+ Add User");
        addUserButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showAddUserDialog();
            }
        });

        rightControls.add(importButton);
        rightControls.add(deleteUserButton);
        rightControls.add(addUserButton);

        controlsRow.add(leftControls, BorderLayout.WEST);
        controlsRow.add(rightControls, BorderLayout.EAST);

        headerSection.add(controlsRow);
        headerSection.add(Box.createVerticalStrut(UIStyle.SPACE_MD));

        // ==================== TABLE SECTION ====================
        String[] columns = { "User ID", "Username", "Name", "Email", "Role", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // User ID is NOT editable, others are editable if user has permission
                if (column == COL_USER_ID)
                    return false;
                return canManageUsers();
            }
        };

        userTable = new JTable(tableModel);
        setupTable();

        // Enable/disable delete button based on selection
        userTable.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    boolean hasSelection = userTable.getSelectedRow() != -1;
                    deleteUserButton.setEnabled(hasSelection && canManageUsers());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.getViewport().setBackground(UIStyle.BG_SURFACE);
        scrollPane.setBackground(UIStyle.BG_SURFACE);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER));

        // ==================== FOOTER (PAGINATION UI) ====================
        JPanel footerSection = createPaginationFooter();

        // ==================== LAYOUT ====================
        add(headerSection, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footerSection, BorderLayout.SOUTH);
    }

    private void setupTable() {
        userTable.setFont(UIStyle.FONT_BODY);
        userTable.setBackground(UIStyle.BG_SURFACE);
        userTable.setForeground(UIStyle.TEXT_PRIMARY);
        userTable.setGridColor(UIStyle.BORDER);
        userTable.setRowHeight(44);
        userTable.setShowHorizontalLines(true);
        userTable.setShowVerticalLines(false);
        userTable.setIntercellSpacing(new Dimension(0, 1));
        userTable.setFillsViewportHeight(true);
        userTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        userTable.setSelectionBackground(UIStyle.PRIMARY_LIGHT);
        userTable.setSelectionForeground(UIStyle.TEXT_PRIMARY);

        // Header styling
        JTableHeader header = userTable.getTableHeader();
        header.setBackground(new Color(51, 65, 85)); // Slate-700
        header.setForeground(Color.WHITE);
        header.setFont(UIStyle.FONT_LABEL);
        header.setPreferredSize(new Dimension(header.getWidth(), 44));
        header.setBorder(BorderFactory.createEmptyBorder());

        // Column widths
        userTable.getColumnModel().getColumn(COL_USER_ID).setPreferredWidth(80);
        userTable.getColumnModel().getColumn(COL_USERNAME).setPreferredWidth(130);
        userTable.getColumnModel().getColumn(COL_NAME).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(COL_EMAIL).setPreferredWidth(220);
        userTable.getColumnModel().getColumn(COL_ROLE).setPreferredWidth(140);
        userTable.getColumnModel().getColumn(COL_STATUS).setPreferredWidth(90);

        // Role column: dropdown editor
        JComboBox<String> roleEditor = new JComboBox<>(new String[] {
                "Student", "Academic Officer", "Course Administrator", "Admin"
        });
        roleEditor.setFont(UIStyle.FONT_BODY);
        userTable.getColumnModel().getColumn(COL_ROLE).setCellEditor(new DefaultCellEditor(roleEditor));

        // Status column: dropdown editor + pill renderer
        JComboBox<String> statusEditor = new JComboBox<>(new String[] { "Active", "Inactive" });
        statusEditor.setFont(UIStyle.FONT_BODY);
        userTable.getColumnModel().getColumn(COL_STATUS).setCellEditor(new DefaultCellEditor(statusEditor));
        userTable.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new StatusPillRenderer());

        // Alternating row colors
        userTable.setDefaultRenderer(Object.class, new AlternatingRowRenderer());

        // Cell edit listener - save on edit
        tableModel.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getFirstRow() >= 0) {
                int row = e.getFirstRow();
                int col = e.getColumn();
                if (col >= 0 && col != COL_USER_ID) {
                    saveInlineEdit(row, col);
                }
            }
        });
    }

    /**
     * Status Pill Renderer - green for Active, red for Inactive
     */
    private static class StatusPillRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            JLabel label = new JLabel(value != null ? value.toString() : "");
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setOpaque(true);
            label.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

            String status = value != null ? value.toString() : "";
            if ("Active".equalsIgnoreCase(status)) {
                label.setBackground(new Color(16, 185, 129)); // Emerald
                label.setForeground(Color.WHITE);
            } else {
                label.setBackground(new Color(239, 68, 68)); // Red
                label.setForeground(Color.WHITE);
            }

            // If selected, darken slightly
            if (isSelected) {
                label.setBackground(label.getBackground().darker());
            }

            return label;
        }
    }

    /**
     * Alternating row renderer with proper status pill handling
     */
    private class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            // For Status column, use the pill renderer
            if (column == COL_STATUS) {
                return new StatusPillRenderer().getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
            }

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? UIStyle.BG_SURFACE : UIStyle.TABLE_ROW_ALT);
                c.setForeground(UIStyle.TEXT_PRIMARY);
            } else {
                c.setBackground(UIStyle.PRIMARY_LIGHT);
                c.setForeground(UIStyle.TEXT_PRIMARY);
            }

            setBorder(BorderFactory.createEmptyBorder(0, UIStyle.SPACE_SM, 0, UIStyle.SPACE_SM));
            return c;
        }
    }

    /**
     * Save inline edit to UserService
     */
    private void saveInlineEdit(int row, int column) {
        if (userService == null || !canManageUsers())
            return;

        String userId = (String) tableModel.getValueAt(row, COL_USER_ID);
        User user = userService.findUserById(userId);
        if (user == null)
            return;

        String newValue = String.valueOf(tableModel.getValueAt(row, column));

        switch (column) {
            case COL_USERNAME:
                if (validateNotEmpty(newValue, "Username")) {
                    userService.updateUser(userId, newValue, user.getName(), user.getEmail(), user.getRole(),
                            user.isActive());
                }
                break;
            case COL_NAME:
                if (validateNotEmpty(newValue, "Name")) {
                    userService.updateUser(userId, user.getUsername(), newValue, user.getEmail(), user.getRole(),
                            user.isActive());
                }
                break;
            case COL_EMAIL:
                if (validateEmail(newValue)) {
                    userService.updateUser(userId, user.getUsername(), user.getName(), newValue, user.getRole(),
                            user.isActive());
                }
                break;
            case COL_ROLE:
                Role newRole = mapDisplayNameToRole(newValue);
                userService.updateUser(userId, user.getUsername(), user.getName(), user.getEmail(), newRole,
                        user.isActive());
                break;
            case COL_STATUS:
                boolean active = "Active".equalsIgnoreCase(newValue);
                userService.updateUser(userId, user.getUsername(), user.getName(), user.getEmail(), user.getRole(),
                        active);
                break;
        }
    }

    private Role mapDisplayNameToRole(String displayName) {
        switch (displayName) {
            case "Academic Officer":
                return Role.ACADEMIC_OFFICER;
            case "Course Administrator":
                return Role.COURSE_ADMINISTRATOR;
            case "Admin":
                return Role.ADMIN;
            default:
                return Role.STUDENT;
        }
    }

    private boolean validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, fieldName + " cannot be empty",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean validateEmail(String email) {
        if (email == null || !email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    /**
     * Create simple row summary footer (no pagination)
     */
    private JPanel createPaginationFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_MD, 0, 0, 0));

        rowCountLabel = new JLabel("Rows: 0");
        rowCountLabel.setFont(UIStyle.FONT_BODY_SMALL);
        rowCountLabel.setForeground(UIStyle.TEXT_SECONDARY);

        footer.add(rowCountLabel);

        return footer;
    }

    /**
     * Refresh table with all users
     */
    private void refreshTable() {
        if (userService == null)
            return;

        allUsers = userService.getAllUsers();
        filterTable();
    }

    /**
     * Filter table based on search text and role filter
     */
    private void filterTable() {
        tableModel.setRowCount(0);

        String searchText = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        String roleFilter = roleFilterCombo != null ? (String) roleFilterCombo.getSelectedItem() : "All Roles";

        int count = 0;
        for (User user : allUsers) {
            // Role filter
            if (!"All Roles".equals(roleFilter)) {
                String userRole = user.getRole().getDisplayName();
                if (!userRole.equals(roleFilter))
                    continue;
            }

            // Search filter
            if (!searchText.isEmpty()) {
                String combined = (user.getUserId() + " " + user.getUsername() + " " +
                        user.getName() + " " + user.getEmail()).toLowerCase();
                if (!combined.contains(searchText))
                    continue;
            }

            tableModel.addRow(new Object[] {
                    user.getUserId(),
                    user.getUsername(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole().getDisplayName(),
                    user.isActive() ? "Active" : "Inactive"
            });
            count++;
        }

        // Update footer count
        updateRowCount(count, allUsers.size());
    }

    private void updateRowCount(int visible, int total) {
        if (rowCountLabel != null) {
            if (visible == total) {
                rowCountLabel.setText("Rows: " + visible + " users");
            } else {
                rowCountLabel.setText("Showing " + visible + " of " + total + " users");
            }
        }
    }

    /**
     * Show Add User dialog
     */
    private void showAddUserDialog() {
        if (!canManageUsers()) {
            JOptionPane.showMessageDialog(this,
                    "You do not have permission to add users.",
                    "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New User", true);
        dialog.setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        dialog.getContentPane().setBackground(UIStyle.BG_SURFACE);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_LG, UIStyle.SPACE_LG, UIStyle.SPACE_LG,
                UIStyle.SPACE_LG));
        GridBagConstraints gbc = UIStyle.createFormGBC();

        JTextField idField = new JTextField(20);
        JTextField usernameField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JComboBox<String> roleCombo = new JComboBox<>(
                new String[] { "STUDENT", "ACADEMIC_OFFICER", "COURSE_ADMINISTRATOR", "ADMIN" });

        UIStyle.styleTextField(idField);
        UIStyle.styleTextField(usernameField);
        UIStyle.styleTextField(nameField);
        UIStyle.styleTextField(emailField);
        UIStyle.styleTextField(passwordField);
        UIStyle.styleComboBox(roleCombo);

        UIStyle.addFormRow(formPanel, gbc, 0, "User ID:", idField);
        UIStyle.addFormRow(formPanel, gbc, 1, "Username:", usernameField);
        UIStyle.addFormRow(formPanel, gbc, 2, "Name:", nameField);
        UIStyle.addFormRow(formPanel, gbc, 3, "Email:", emailField);
        UIStyle.addFormRow(formPanel, gbc, 4, "Password:", passwordField);
        UIStyle.addFormRow(formPanel, gbc, 5, "Role:", roleCombo);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, UIStyle.SPACE_SM, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, UIStyle.SPACE_LG, UIStyle.SPACE_LG, UIStyle.SPACE_LG));

        JButton cancelBtn = UIStyle.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton addBtn = UIStyle.createPrimaryButton("Add User");
        addBtn.addActionListener(e -> {
            String userId = idField.getText().trim();
            String username = usernameField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            Role role = Role.fromString((String) roleCombo.getSelectedItem());

            if (userId.isEmpty() || username.isEmpty() || name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required", "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success = userService.addUser(userId, username, password, name, email, role);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "User added successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to add user. ID or username may exist.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(addBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * Import students from CSV
     */
    private void importStudentsFromCSV() {
        if (studentService == null || userService == null) {
            JOptionPane.showMessageDialog(this, "Services not initialized", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students found in CSV", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirmed = JOptionPane.showConfirmDialog(this,
                String.format("Import %d students from CSV?\nExisting accounts will be skipped.", students.size()),
                "Import Students", JOptionPane.YES_NO_OPTION);

        if (confirmed != JOptionPane.YES_OPTION)
            return;

        int imported = 0, skipped = 0;
        for (Student student : students) {
            if (userService.findUserById(student.getStudentId()) != null) {
                skipped++;
                continue;
            }

            String tempPassword = generateTempPassword();
            boolean success = userService.addUser(
                    student.getStudentId(),
                    student.getStudentId().toLowerCase(),
                    tempPassword,
                    student.getFirstName() + " " + student.getLastName(),
                    student.getEmail(),
                    Role.STUDENT);

            if (success) {
                imported++;
                User newUser = userService.findUserById(student.getStudentId());
                if (newUser != null) {
                    EmailService.getInstance().sendAccountCreationEmail(newUser, tempPassword);
                }
            }
        }

        refreshTable();
        JOptionPane.showMessageDialog(this,
                String.format("Imported: %d\nSkipped: %d", imported, skipped),
                "Import Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private String generateTempPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * Delete the selected user after confirmation.
     */
    private void deleteSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a user to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get user ID from selected row
        String userId = (String) tableModel.getValueAt(selectedRow, COL_USER_ID);

        // Confirmation dialog
        int confirmed = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this user?\nThis action cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmed != JOptionPane.YES_OPTION) {
            return;
        }

        // Perform delete
        if (userService != null) {
            boolean success = userService.deleteUser(userId);
            if (success) {
                refreshTable();
                JOptionPane.showMessageDialog(this,
                        "User deleted successfully.",
                        "Delete Complete", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete user. The user may not exist.",
                        "Delete Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
