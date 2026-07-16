package crs.gui;

import crs.model.User;
import crs.service.EmailService;
import crs.service.UserService;

import javax.swing.*;
import java.awt.*;

/**
 * Login panel for user authentication.
 * Redesigned with Frost Light theme styling.
 */
public class LoginPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton forgotPasswordButton;
    private JLabel statusLabel;
    private UserService userService;
    private LoginListener loginListener;

    public interface LoginListener {
        void onLoginSuccess();
    }

    public LoginPanel() {
        this.userService = new UserService();
        initComponents();
    }

    private void initComponents() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new GridBagLayout());

        // Main login card - centered with max width
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(UIStyle.BG_SURFACE);
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1),
                BorderFactory.createEmptyBorder(UIStyle.SPACE_XL, UIStyle.SPACE_XL, UIStyle.SPACE_XL,
                        UIStyle.SPACE_XL)));
        loginCard.setMaximumSize(new Dimension(420, 500));
        loginCard.setPreferredSize(new Dimension(400, 450));

        // ==================== TITLE ====================
        JLabel title = new JLabel("Course Recovery System");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Please login to continue");
        subtitle.setFont(UIStyle.FONT_BODY);
        subtitle.setForeground(UIStyle.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginCard.add(title);
        loginCard.add(Box.createVerticalStrut(UIStyle.SPACE_XS));
        loginCard.add(subtitle);
        loginCard.add(Box.createVerticalStrut(UIStyle.SPACE_XL));

        // ==================== FORM ====================
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.setMaximumSize(new Dimension(350, 200));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(UIStyle.SPACE_SM, 0, UIStyle.SPACE_SM, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username label
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(UIStyle.FONT_LABEL);
        usernameLabel.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameLabel, gbc);

        // Username field
        usernameField = new JTextField(25);
        UIStyle.styleTextField(usernameField);
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        formPanel.add(usernameField, gbc);

        // Password label
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(UIStyle.FONT_LABEL);
        passwordLabel.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(UIStyle.SPACE_MD, 0, UIStyle.SPACE_SM, 0);
        formPanel.add(passwordLabel, gbc);

        // Password field
        passwordField = new JPasswordField(25);
        UIStyle.styleTextField(passwordField);
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(UIStyle.SPACE_SM, 0, UIStyle.SPACE_SM, 0);
        formPanel.add(passwordField, gbc);

        loginCard.add(formPanel);
        loginCard.add(Box.createVerticalStrut(UIStyle.SPACE_LG));

        // ==================== BUTTONS ====================
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Login button (primary)
        loginButton = UIStyle.createPrimaryButton("Login");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(200, 40));
        loginButton.setPreferredSize(new Dimension(200, 40));
        loginButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                performLogin();
            }
        });

        // Forgot Password button (link style)
        forgotPasswordButton = new JButton("Forgot Password?");
        forgotPasswordButton.setFont(UIStyle.FONT_BODY);
        forgotPasswordButton.setForeground(UIStyle.PRIMARY);
        forgotPasswordButton.setBackground(null);
        forgotPasswordButton.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, 0, UIStyle.SPACE_SM, 0));
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.setFocusPainted(false);
        forgotPasswordButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotPasswordButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showForgotPasswordDialog();
            }
        });

        buttonPanel.add(loginButton);
        buttonPanel.add(Box.createVerticalStrut(UIStyle.SPACE_MD));
        buttonPanel.add(forgotPasswordButton);

        loginCard.add(buttonPanel);
        loginCard.add(Box.createVerticalStrut(UIStyle.SPACE_MD));

        // ==================== STATUS LABEL ====================
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UIStyle.FONT_BODY);
        statusLabel.setForeground(UIStyle.ERROR);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        loginCard.add(statusLabel);
        loginCard.add(Box.createVerticalStrut(UIStyle.SPACE_MD));

        // ==================== FOOTER HINT ====================
        JLabel hintLabel = new JLabel("Default credentials: admin / admin123");
        hintLabel.setFont(UIStyle.FONT_CAPTION);
        hintLabel.setForeground(UIStyle.TEXT_MUTED);
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginCard.add(hintLabel);

        // Add card to center of panel
        add(loginCard);

        // Enter key triggers login
        passwordField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                performLogin();
            }
        });
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Please enter both username and password", true);
            return;
        }

        if (userService.authenticate(username, password)) {
            showStatus("Login successful! Redirecting...", false);
            // Use Timer for delay instead of Thread.sleep
            javax.swing.Timer timer = new javax.swing.Timer(500, new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (loginListener != null) {
                        loginListener.onLoginSuccess();
                    }
                }
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            showStatus("Invalid username or password", true);
            passwordField.setText("");
        }
    }

    private void showForgotPasswordDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Password Recovery", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(UIStyle.BG_SURFACE);

        // Content panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_LG, UIStyle.SPACE_LG, UIStyle.SPACE_LG,
                UIStyle.SPACE_LG));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(UIStyle.SPACE_SM, 0, UIStyle.SPACE_SM, UIStyle.SPACE_MD);
        gbc.anchor = GridBagConstraints.WEST;

        // Title
        JLabel titleLabel = new JLabel("Recover Your Password");
        titleLabel.setFont(UIStyle.FONT_SECTION);
        titleLabel.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, UIStyle.SPACE_MD, 0);
        contentPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(UIStyle.SPACE_SM, 0, UIStyle.SPACE_SM, UIStyle.SPACE_MD);

        // Username
        JLabel label1 = new JLabel("Username:");
        UIStyle.styleLabel(label1, true);
        gbc.gridx = 0;
        gbc.gridy = 1;
        contentPanel.add(label1, gbc);

        JTextField usernameField = new JTextField(20);
        UIStyle.styleTextField(usernameField);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        contentPanel.add(usernameField, gbc);

        // Email
        JLabel label2 = new JLabel("Email:");
        UIStyle.styleLabel(label2, true);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        contentPanel.add(label2, gbc);

        JTextField emailField = new JTextField(20);
        UIStyle.styleTextField(emailField);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        contentPanel.add(emailField, gbc);

        // Status label
        JLabel dialogStatusLabel = new JLabel(" ");
        dialogStatusLabel.setFont(UIStyle.FONT_BODY_SMALL);
        dialogStatusLabel.setForeground(UIStyle.TEXT_SECONDARY);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(UIStyle.SPACE_MD, 0, UIStyle.SPACE_SM, 0);
        contentPanel.add(dialogStatusLabel, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, UIStyle.SPACE_SM, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, UIStyle.SPACE_LG, UIStyle.SPACE_LG, UIStyle.SPACE_LG));

        JButton cancelButton = UIStyle.createSecondaryButton("Cancel");
        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dialog.dispose();
            }
        });

        JButton recoverButton = UIStyle.createPrimaryButton("Recover Password");
        recoverButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String uname = usernameField.getText().trim();
                String mail = emailField.getText().trim();

                if (uname.isEmpty() || mail.isEmpty()) {
                    dialogStatusLabel.setText("Please fill all fields");
                    dialogStatusLabel.setForeground(UIStyle.ERROR);
                    return;
                }

                String tempPassword = userService.recoverPassword(uname, mail);
                if (tempPassword != null) {
                    // Send email notification
                    User user = userService.findUserByUsername(uname);
                    EmailService.getInstance().sendPasswordRecoveryEmail(user, tempPassword);

                    dialogStatusLabel.setText("Password recovery email sent!");
                    dialogStatusLabel.setForeground(UIStyle.SUCCESS);
                    JOptionPane.showMessageDialog(dialog,
                            "A temporary password has been sent to your email address.\n" +
                                    "Please check your inbox and login with the temporary password.",
                            "Password Recovery",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    dialogStatusLabel.setText("Invalid username or email");
                    dialogStatusLabel.setForeground(UIStyle.ERROR);
                }
            }
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(recoverButton);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setForeground(isError ? UIStyle.ERROR : UIStyle.SUCCESS);
    }

    public void setLoginListener(LoginListener listener) {
        this.loginListener = listener;
    }

    public UserService getUserService() {
        return userService;
    }
}
