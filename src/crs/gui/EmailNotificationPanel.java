package crs.gui;

import crs.service.EmailService;
import crs.service.UserService;

import javax.swing.*;
import java.awt.*;

public class EmailNotificationPanel extends JPanel {

    private UserService userService;
    private JTextField toField;
    private JTextField subjectField;
    private JTextArea bodyArea;
    private JLabel statusLabel;
    private EmailService emailService;

    public EmailNotificationPanel() {
        setBackground(UIStyle.BG_BASE);
        setLayout(new BorderLayout(UIStyle.SPACE_MD, UIStyle.SPACE_MD));
        setBorder(UIStyle.createPanelPadding());

        this.emailService = EmailService.getInstance();
        initComponents();
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    private JLabel smtpStatusLabel;
    private JPanel notesPanel;
    private boolean notesVisible = false;

    private void initComponents() {
        // ==================== HEADER ====================
        JLabel title = UIStyle.createSectionTitle("Email Notifications");
        JLabel subtitle = UIStyle.createSectionSubtitle(
                "Send email notifications for course recovery, performance reports, and user management.");

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        // ==================== MAIN SCROLLABLE CONTENT ====================
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // ========== CARD A: SMTP STATUS ==========
        JPanel smtpCard = UIStyle.createCardContainer();
        smtpCard.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));
        smtpCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel smtpTitle = new JLabel("SMTP Configuration");
        smtpTitle.setFont(UIStyle.FONT_SECTION);
        smtpTitle.setForeground(UIStyle.TEXT_PRIMARY);

        smtpStatusLabel = new JLabel(getSmtpStatusText());
        smtpStatusLabel.setFont(UIStyle.FONT_BODY_SMALL);
        smtpStatusLabel.setForeground(UIStyle.TEXT_SECONDARY);

        JButton configButton = UIStyle.createSecondaryButton("Configure SMTP Settings");
        configButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showSMTPConfigDialog();
                smtpStatusLabel.setText(getSmtpStatusText());
            }
        });

        JPanel smtpTop = new JPanel(new BorderLayout());
        smtpTop.setOpaque(false);
        smtpTop.add(smtpTitle, BorderLayout.NORTH);
        smtpTop.add(smtpStatusLabel, BorderLayout.CENTER);

        JPanel smtpBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        smtpBottom.setOpaque(false);
        smtpBottom.add(configButton);

        smtpCard.add(smtpTop, BorderLayout.CENTER);
        smtpCard.add(smtpBottom, BorderLayout.SOUTH);

        // ========== CARD B: QUICK TEMPLATES (2x2 Grid) ==========
        JPanel templatesCard = UIStyle.createCardContainer();
        templatesCard.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));
        templatesCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel templatesTitle = new JLabel("Quick Templates");
        templatesTitle.setFont(UIStyle.FONT_SECTION);
        templatesTitle.setForeground(UIStyle.TEXT_PRIMARY);

        JPanel templatesGrid = new JPanel(new GridLayout(2, 2, UIStyle.SPACE_SM, UIStyle.SPACE_SM));
        templatesGrid.setOpaque(false);

        JButton template1 = UIStyle.createSecondaryButton("Account Creation");
        template1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadAccountCreationTemplate();
            }
        });

        JButton template2 = UIStyle.createSecondaryButton("Password Reset");
        template2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadPasswordResetTemplate();
            }
        });

        JButton template3 = UIStyle.createSecondaryButton("Recovery Plan");
        template3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadRecoveryPlanTemplate();
            }
        });

        JButton template4 = UIStyle.createSecondaryButton("Performance Report");
        template4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadPerformanceReportTemplate();
            }
        });

        templatesGrid.add(template1);
        templatesGrid.add(template2);
        templatesGrid.add(template3);
        templatesGrid.add(template4);

        templatesCard.add(templatesTitle, BorderLayout.NORTH);
        templatesCard.add(templatesGrid, BorderLayout.CENTER);

        // ========== CARD C: EMAIL COMPOSE ==========
        JPanel composeCard = UIStyle.createCardContainer();
        composeCard.setLayout(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_MD));

        JLabel composeTitle = new JLabel("Compose Email");
        composeTitle.setFont(UIStyle.FONT_SECTION);
        composeTitle.setForeground(UIStyle.TEXT_PRIMARY);

        // Form area with GridBagLayout
        JPanel formArea = new JPanel(new GridBagLayout());
        formArea.setOpaque(false);
        GridBagConstraints gbc = UIStyle.createFormGBC();

        // Recipient
        JLabel toLabel = new JLabel("Recipient Email:");
        UIStyle.styleLabel(toLabel, true);
        toField = new JTextField(30);
        UIStyle.styleTextField(toField);
        UIStyle.addFormRow(formArea, gbc, 0, "Recipient Email:", toField);

        // Subject
        subjectField = new JTextField(30);
        UIStyle.styleTextField(subjectField);
        UIStyle.addFormRow(formArea, gbc, 1, "Subject:", subjectField);

        // Message Body
        JLabel bodyLabel = new JLabel("Message Body:");
        UIStyle.styleLabel(bodyLabel, true);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formArea.add(bodyLabel, gbc);

        bodyArea = new JTextArea(10, 40);
        UIStyle.styleTextArea(bodyArea);
        JScrollPane bodyScroll = new JScrollPane(bodyArea);
        UIStyle.styleScrollPane(bodyScroll);
        bodyScroll.setPreferredSize(new Dimension(0, 200));

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formArea.add(bodyScroll, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, UIStyle.SPACE_SM, 0));
        buttonPanel.setOpaque(false);

        JButton sendButton = UIStyle.createPrimaryButton("Send Email");
        sendButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                sendEmail();
            }
        });

        JButton clearButton = UIStyle.createSecondaryButton("Clear");
        clearButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clearForm();
            }
        });

        buttonPanel.add(clearButton);
        buttonPanel.add(sendButton);

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UIStyle.FONT_BODY_SMALL);
        statusLabel.setForeground(UIStyle.TEXT_SECONDARY);

        JPanel composeBottom = new JPanel(new BorderLayout());
        composeBottom.setOpaque(false);
        composeBottom.add(statusLabel, BorderLayout.WEST);
        composeBottom.add(buttonPanel, BorderLayout.EAST);

        composeCard.add(composeTitle, BorderLayout.NORTH);
        composeCard.add(formArea, BorderLayout.CENTER);
        composeCard.add(composeBottom, BorderLayout.SOUTH);

        // ========== COLLAPSIBLE NOTES SECTION ==========
        JPanel notesSection = new JPanel(new BorderLayout(UIStyle.SPACE_SM, UIStyle.SPACE_SM));
        notesSection.setOpaque(false);
        notesSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JButton toggleNotesBtn = new JButton("Show Tips & Notes");
        toggleNotesBtn.setFont(UIStyle.FONT_BODY_SMALL);
        toggleNotesBtn.setForeground(UIStyle.TEXT_SECONDARY);
        toggleNotesBtn.setBackground(UIStyle.BG_BASE);
        toggleNotesBtn.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, 0, UIStyle.SPACE_SM, 0));
        toggleNotesBtn.setFocusPainted(false);
        toggleNotesBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleNotesBtn.setContentAreaFilled(false);
        toggleNotesBtn.setHorizontalAlignment(SwingConstants.LEFT);

        notesPanel = new JPanel(new BorderLayout());
        notesPanel.setOpaque(false);
        notesPanel.setVisible(false);

        JTextArea notesArea = new JTextArea();
        notesArea.setEditable(false);
        notesArea.setBackground(UIStyle.BG_ELEVATED);
        notesArea.setForeground(UIStyle.TEXT_MUTED);
        notesArea.setFont(UIStyle.FONT_CAPTION);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createEmptyBorder(UIStyle.SPACE_SM, UIStyle.SPACE_SM, UIStyle.SPACE_SM,
                UIStyle.SPACE_SM));
        notesArea.setText(
                "Email Service Features:\n" +
                        "• Account creation notifications\n" +
                        "• Password reset/recovery emails\n" +
                        "• Course recovery plan updates\n" +
                        "• Academic performance reports\n\n" +
                        "Note: Configure SMTP settings before sending.\n" +
                        "For Gmail, use an App Password.\n" +
                        "For Outlook, try port 587 with TLS.");

        notesPanel.add(notesArea, BorderLayout.CENTER);

        toggleNotesBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                notesVisible = !notesVisible;
                notesPanel.setVisible(notesVisible);
                toggleNotesBtn.setText(notesVisible ? "Hide Tips & Notes" : "Show Tips & Notes");
                revalidate();
            }
        });

        notesSection.add(toggleNotesBtn, BorderLayout.NORTH);
        notesSection.add(notesPanel, BorderLayout.CENTER);

        // ========== ASSEMBLE MAIN CONTENT ===========
        mainContent.add(smtpCard);
        mainContent.add(Box.createVerticalStrut(UIStyle.SPACE_MD));
        mainContent.add(templatesCard);
        mainContent.add(Box.createVerticalStrut(UIStyle.SPACE_MD));
        mainContent.add(composeCard);
        mainContent.add(Box.createVerticalStrut(UIStyle.SPACE_SM));
        mainContent.add(notesSection);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIStyle.BG_BASE);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private String getSmtpStatusText() {
        if (emailService.isConfigured()) {
            String email = emailService.getConfiguredEmail();
            if (email != null && !email.isEmpty()) {
                return "Connected as: " + email;
            }
            return "SMTP Configured";
        }
        return "Not configured - Click to set up SMTP settings";
    }

    private void sendEmail() {
        String to = toField.getText().trim();
        String subject = subjectField.getText().trim();
        String body = bodyArea.getText().trim();

        if (to.isEmpty() || subject.isEmpty() || body.isEmpty()) {
            showStatus("Please fill all fields", true);
            return;
        }

        if (!emailService.isConfigured()) {
            int result = JOptionPane.showConfirmDialog(this,
                    "Email service is not configured. Would you like to configure it now?",
                    "SMTP Not Configured", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                showSMTPConfigDialog();
            }
            return;
        }

        boolean success = emailService.sendEmail(to, subject, body);
        if (success) {
            showStatus("Email sent successfully!", false);
            clearForm();
        } else {
            String errorMsg = emailService.getLastErrorMessage();
            if (errorMsg == null || errorMsg.isEmpty()) {
                errorMsg = "Failed to send email. Please check your SMTP configuration.";
            }

            // Show detailed error dialog
            String fullErrorMsg = "Failed to send email:\n\n" + errorMsg +
                    "\n\nTroubleshooting:\n" +
                    "1. Verify SMTP settings are correct\n" +
                    "2. Check email and password are correct\n" +
                    "3. Ensure internet connection is active\n" +
                    "4. Check firewall/antivirus settings\n" +
                    "5. For Outlook: Try port 587 with TLS (not SSL)\n" +
                    "6. Verify your email provider allows SMTP access";

            JOptionPane.showMessageDialog(this,
                    fullErrorMsg,
                    "Email Send Error", JOptionPane.ERROR_MESSAGE);

            showStatus("Failed to send email: " + errorMsg, true);
        }
    }

    private void showSMTPConfigDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "SMTP Email Configuration", true);
        dialog.setSize(550, 650);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(UIStyle.BG_PANEL);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(UIStyle.BG_PANEL);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel titleLabel = new JLabel("<html><h3>Configure SMTP Settings</h3></html>");
        titleLabel.setForeground(UIStyle.TEXT_PRIMARY);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIStyle.BG_PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Host
        JLabel hostLabel = new JLabel("SMTP Host:");
        hostLabel.setForeground(UIStyle.TEXT_PRIMARY);
        hostLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(hostLabel, gbc);

        JTextField hostField = new JTextField(25);
        hostField.setText("smtp.gmail.com");
        hostField.setBackground(UIStyle.BG_MAIN);
        hostField.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(hostField, gbc);

        // Port
        JLabel portLabel = new JLabel("Port:");
        portLabel.setForeground(UIStyle.TEXT_PRIMARY);
        portLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(portLabel, gbc);

        JTextField portField = new JTextField(25);
        portField.setText("587");
        portField.setBackground(UIStyle.BG_MAIN);
        portField.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(portField, gbc);

        // Username/Email
        JLabel userLabel = new JLabel("Email Address:");
        userLabel.setForeground(UIStyle.TEXT_PRIMARY);
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(userLabel, gbc);

        JTextField userField = new JTextField(25);
        userField.setBackground(UIStyle.BG_MAIN);
        userField.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(userField, gbc);

        // Email Provider Preset Dropdown
        JLabel providerLabel = new JLabel("Email Provider:");
        providerLabel.setForeground(UIStyle.TEXT_PRIMARY);
        providerLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(providerLabel, gbc);

        // Use SSL checkbox (declared early so it can be accessed in providerCombo
        // listener)
        JCheckBox sslCheckBox = new JCheckBox("Use SSL (Port 465) - NOT for Outlook!");
        sslCheckBox.setBackground(UIStyle.BG_PANEL);
        sslCheckBox.setForeground(UIStyle.TEXT_PRIMARY);
        sslCheckBox.setToolTipText(
                "Outlook uses port 587 with TLS (unchecked). Only use SSL for port 465 with other providers.");

        JComboBox<String> providerCombo = new JComboBox<>(new String[] {
                "Custom", "Outlook/Hotmail", "Yahoo Mail", "Zoho Mail", "ProtonMail", "Mail.com"
        });
        providerCombo.setBackground(UIStyle.BG_MAIN);
        providerCombo.setForeground(UIStyle.TEXT_PRIMARY);
        providerCombo.addActionListener(e -> {
            String provider = (String) providerCombo.getSelectedItem();
            switch (provider) {
                case "Outlook/Hotmail":
                    hostField.setText("smtp-mail.outlook.com");
                    portField.setText("587");
                    sslCheckBox.setSelected(false); // IMPORTANT: Outlook uses TLS (not SSL)
                    break;
                case "Yahoo Mail":
                    hostField.setText("smtp.mail.yahoo.com");
                    portField.setText("587");
                    sslCheckBox.setSelected(false);
                    break;
                case "Zoho Mail":
                    hostField.setText("smtp.zoho.com");
                    portField.setText("587");
                    sslCheckBox.setSelected(false);
                    break;
                case "ProtonMail":
                    hostField.setText("127.0.0.1");
                    portField.setText("1025");
                    break;
                case "Mail.com":
                    hostField.setText("smtp.mail.com");
                    portField.setText("587");
                    break;
                default:
                    // Keep current values
                    break;
            }
        });
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(providerCombo, gbc);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(UIStyle.TEXT_PRIMARY);
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(passLabel, gbc);

        JPasswordField passField = new JPasswordField(25);
        passField.setBackground(UIStyle.BG_MAIN);
        passField.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(passField, gbc);

        // SSL checkbox action listener (sslCheckBox declared earlier)
        sslCheckBox.addActionListener(e -> {
            if (sslCheckBox.isSelected()) {
                portField.setText("465");
                String host = hostField.getText();
                if (host.contains("outlook")) {
                    // Warn user that Outlook doesn't use port 465
                    JOptionPane.showMessageDialog(dialog,
                            "WARNING: Outlook does NOT support port 465 with SSL!\n\n" +
                                    "Outlook must use:\n" +
                                    "- Port: 587\n" +
                                    "- SSL checkbox: UNCHECKED\n\n" +
                                    "Port 465 will timeout. Please use port 587 instead.",
                            "Outlook Configuration Warning", JOptionPane.WARNING_MESSAGE);
                    sslCheckBox.setSelected(false);
                    portField.setText("587");
                }
            } else {
                String host = hostField.getText();
                if (host.contains("outlook")) {
                    portField.setText("587");
                } else if (host.contains("yahoo")) {
                    portField.setText("587");
                } else {
                    portField.setText("587");
                }
            }
        });
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(sslCheckBox, gbc);

        // Status label
        JLabel statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(statusLabel, gbc);

        // Instructions
        JTextArea instructions = new JTextArea();
        instructions.setEditable(false);
        instructions.setBackground(UIStyle.BG_PANEL);
        instructions.setForeground(UIStyle.TEXT_SECONDARY);
        instructions.setFont(new Font("SansSerif", Font.PLAIN, 10));
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        instructions.setText(
                "Email Configuration Instructions:\n\n" +
                        "⚠️ OUTLOOK/HOTMAIL WARNING:\n" +
                        "Microsoft has DISABLED basic authentication for many Outlook accounts.\n" +
                        "Even App Passwords may NOT work if basic auth is disabled on your account.\n\n" +
                        "✅ EASIEST SOLUTION: Use Yahoo Mail or Zoho Mail instead!\n" +
                        "They work immediately with no special setup (see below).\n\n" +
                        "If you must try Outlook:\n" +
                        "1. SMTP Host: smtp-mail.outlook.com\n" +
                        "2. Port: 587 (NOT 465!)\n" +
                        "3. Use SSL: UNCHECKED\n" +
                        "4. Email: Your full Outlook.com email\n" +
                        "5. Password: Your App Password (if basic auth is enabled on your account)\n\n" +
                        "❌ DO NOT use:\n" +
                        "- Port 465 (will timeout)\n" +
                        "- SSL checkbox checked\n\n" +
                        "💡 YAHOO MAIL (Recommended if Outlook doesn't work):\n" +
                        "- SMTP Host: smtp.mail.yahoo.com\n" +
                        "- Port: 587\n" +
                        "- Use SSL: UNCHECKED\n" +
                        "- Password: Your Yahoo password (or App Password if enabled)\n" +
                        "- NOTE: If you get \"Too many bad auth attempts\" error:\n" +
                        "  1. Wait 30 minutes before trying again\n" +
                        "  2. Verify your password is correct (test on Yahoo web)\n" +
                        "  3. Some accounts may need App Password (see Account Security)\n\n" +
                        "💡 ZOHO MAIL:\n" +
                        "- SMTP Host: smtp.zoho.com\n" +
                        "- Port: 587\n" +
                        "- Use SSL: UNCHECKED\n" +
                        "- Use your regular Zoho password\n\n" +
                        "YAHOO MAIL:\n" +
                        "1. Use: smtp.mail.yahoo.com, Port: 587\n" +
                        "2. Enter your Yahoo email address\n" +
                        "3. Use your regular Yahoo account password\n\n" +
                        "ZOHO MAIL:\n" +
                        "1. Use: smtp.zoho.com, Port: 587\n" +
                        "2. Enter your Zoho email address\n" +
                        "3. Use your regular Zoho account password\n\n" +
                        "GMAIL (Requires App Password):\n" +
                        "1. Go to Google Account > Security\n" +
                        "2. Enable 2-Step Verification\n" +
                        "3. Generate App Password\n" +
                        "4. Use: smtp.gmail.com, Port: 587\n\n" +
                        "NOTE: If port 587 doesn't work, try port 465 with SSL enabled.");
        instructions.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        gbc.gridy = 7;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(instructions), gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(UIStyle.BG_PANEL);

        JButton saveButton = UIStyle.createPrimaryButton("Save & Test Configuration");
        saveButton.addActionListener(e -> {
            try {
                String host = hostField.getText().trim();
                String portText = portField.getText().trim();
                String user = userField.getText().trim();
                String password = new String(passField.getPassword()).trim();

                if (host.isEmpty() || user.isEmpty() || password.isEmpty()) {
                    statusLabel.setText("Error: Please fill all required fields");
                    statusLabel.setForeground(Color.RED);
                    return;
                }

                if (portText.isEmpty()) {
                    statusLabel.setText("Error: Port number is required");
                    statusLabel.setForeground(Color.RED);
                    return;
                }

                int port;
                try {
                    port = Integer.parseInt(portText);
                } catch (NumberFormatException ex) {
                    statusLabel.setText("Error: Invalid port number. Please enter a number (e.g., 587)");
                    statusLabel.setForeground(Color.RED);
                    return;
                }

                // Validation: Outlook doesn't support port 465
                if (host.contains("outlook") && port == 465) {
                    statusLabel.setText("Error: Outlook does NOT support port 465!");
                    statusLabel.setForeground(Color.RED);
                    JOptionPane.showMessageDialog(dialog,
                            "Outlook Configuration Error!\n\n" +
                                    "Outlook does NOT support port 465 with SSL.\n\n" +
                                    "You MUST use:\n" +
                                    "- Port: 587\n" +
                                    "- SSL checkbox: UNCHECKED\n\n" +
                                    "Port 465 will always timeout with Outlook.\n" +
                                    "Please change to port 587 and uncheck SSL.",
                            "Outlook Configuration Error", JOptionPane.ERROR_MESSAGE);
                    portField.setText("587");
                    sslCheckBox.setSelected(false);
                    return;
                }

                // Validation: Port 465 requires SSL checked
                if (port == 465 && !sslCheckBox.isSelected()) {
                    statusLabel.setText("Warning: Port 465 typically requires SSL enabled");
                    statusLabel.setForeground(Color.ORANGE);
                }

                // Validation: Port 587 with SSL checked might cause issues
                if (port == 587 && sslCheckBox.isSelected() && host.contains("outlook")) {
                    statusLabel.setText("Warning: Outlook port 587 should NOT use SSL checkbox");
                    statusLabel.setForeground(Color.ORANGE);
                    int result = JOptionPane.showConfirmDialog(dialog,
                            "Warning: You have SSL checked with port 587 for Outlook.\n\n" +
                                    "Outlook uses TLS (STARTTLS) on port 587, not SSL.\n\n" +
                                    "The SSL checkbox should be UNCHECKED for Outlook port 587.\n\n" +
                                    "Do you want to uncheck SSL?",
                            "SSL Warning", JOptionPane.YES_NO_OPTION);
                    if (result == JOptionPane.YES_OPTION) {
                        sslCheckBox.setSelected(false);
                    }
                }

                // Configure email service
                // Configure email service with SSL option
                boolean useSSL = sslCheckBox.isSelected();
                emailService.configure(host, port, user, password, useSSL);

                // Ask if user wants to send a test email
                int testResult = JOptionPane.showConfirmDialog(dialog,
                        "SMTP configuration saved!\n\n" +
                                "Would you like to send a test email to yourself now?",
                        "Test Email", JOptionPane.YES_NO_OPTION);

                if (testResult == JOptionPane.YES_OPTION) {
                    // Send test email in a background thread to avoid blocking UI
                    statusLabel.setText("Sending test email to " + user + "...");
                    statusLabel.setForeground(Color.BLUE);
                    dialog.repaint();

                    // Run email send in background thread
                    new Thread(() -> {
                        try {
                            String testSubject = "CRS Test Email";
                            String testBody = "This is a test email from the Course Recovery System.\n\n" +
                                    "If you received this email, your SMTP configuration is working correctly!";

                            System.out.println("Attempting to send test email to: " + user);
                            boolean success = emailService.sendEmail(user, testSubject, testBody);

                            // Update UI on EDT
                            SwingUtilities.invokeLater(() -> {
                                if (success) {
                                    statusLabel.setText("Test email sent successfully to " + user + "!");
                                    statusLabel.setForeground(Color.GREEN);
                                    JOptionPane.showMessageDialog(dialog,
                                            "Test email sent successfully!\n\n" +
                                                    "Recipient: " + user + "\n\n" +
                                                    "Please check your inbox. If you don't receive it:\n" +
                                                    "1. Check your spam/junk folder\n" +
                                                    "2. Wait a few minutes for delivery\n" +
                                                    "3. Verify the email address is correct\n\n" +
                                                    "Note: Check the console/terminal for SMTP debug output.",
                                            "Test Email Sent", JOptionPane.INFORMATION_MESSAGE);
                                    updateStatusLabel();
                                    dialog.dispose();
                                } else {
                                    String errorMsg = emailService.getLastErrorMessage();
                                    if (errorMsg == null || errorMsg.isEmpty()) {
                                        errorMsg = "Failed to send test email. No error details available.";
                                    }
                                    statusLabel.setText("Failed: "
                                            + (errorMsg.length() > 50 ? errorMsg.substring(0, 50) + "..." : errorMsg));
                                    statusLabel.setForeground(Color.RED);

                                    // Show detailed error dialog
                                    String fullError = "Failed to send test email!\n\n" +
                                            "Error Details:\n" + errorMsg +
                                            "\n\nCommon Issues:\n" +
                                            "1. Authentication failed - check email/password\n" +
                                            "2. Connection timeout - check internet/firewall\n" +
                                            "3. SMTP server rejected - verify host/port settings\n" +
                                            "4. Outlook: Make sure SMTP is enabled in account settings\n\n" +
                                            "IMPORTANT: Check the console/terminal window for detailed SMTP debug information.\n"
                                            +
                                            "The debug output shows the exact communication with the SMTP server.";

                                    System.err.println("Test email failed. Error: " + errorMsg);
                                    JOptionPane.showMessageDialog(dialog,
                                            fullError,
                                            "Test Email Failed", JOptionPane.ERROR_MESSAGE);
                                }
                            });
                        } catch (Exception ex) {
                            // Update UI on EDT
                            SwingUtilities.invokeLater(() -> {
                                String error = ex.getMessage();
                                if (error == null)
                                    error = ex.getClass().getName();
                                statusLabel.setText(
                                        "Error: " + (error.length() > 50 ? error.substring(0, 50) + "..." : error));
                                statusLabel.setForeground(Color.RED);
                                System.err.println("Exception sending test email: " + error);
                                ex.printStackTrace();
                                JOptionPane.showMessageDialog(dialog,
                                        "Error sending test email:\n\n" + error +
                                                "\n\nCheck console/terminal for full stack trace.",
                                        "Error", JOptionPane.ERROR_MESSAGE);
                            });
                        }
                    }).start();
                } else {
                    // Update status in main panel
                    updateStatusLabel();
                    dialog.dispose();
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                statusLabel.setForeground(Color.RED);
            }
        });

        JButton cancelButton = UIStyle.createSecondaryButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void updateStatusLabel() {
        // This will be called to refresh the status in the main panel
        // The status is already updated in the config panel through the label at line
        // 142
        // But we can trigger a refresh if needed
        SwingUtilities.invokeLater(() -> {
            JComponent parent = (JComponent) getParent();
            if (parent != null) {
                parent.revalidate();
                parent.repaint();
            }
        });
    }

    private void loadAccountCreationTemplate() {
        if (userService != null && userService.getCurrentUser() != null) {
            subjectField.setText("Welcome to Course Recovery System (CRS)");
            bodyArea.setText("Dear Student,\n\n" +
                    "Your account has been created successfully!\n\n" +
                    "Account Details:\n" +
                    "User ID: [USER_ID]\n" +
                    "Username: [USERNAME]\n" +
                    "Role: [ROLE]\n" +
                    "Temporary Password: [PASSWORD]\n\n" +
                    "Please login and change your password immediately.\n\n" +
                    "Best regards,\n" +
                    "CRS Administration Team");
        }
    }

    private void loadPasswordResetTemplate() {
        subjectField.setText("CRS - Password Reset Notification");
        bodyArea.setText("Dear [NAME],\n\n" +
                "Your password has been reset.\n\n" +
                "Your new temporary password is: [NEW_PASSWORD]\n\n" +
                "Please login and change your password immediately for security reasons.\n\n" +
                "If you did not request this password reset, please contact the administrator.\n\n" +
                "Best regards,\n" +
                "CRS Administration Team");
    }

    private void loadRecoveryPlanTemplate() {
        subjectField.setText("CRS - Course Recovery Plan Notification");
        bodyArea.setText("Dear [STUDENT_NAME],\n\n" +
                "A course recovery plan has been created/updated for you.\n\n" +
                "Course: [COURSE_CODE]\n\n" +
                "Action Plan:\n" +
                "[ACTION_PLAN_DETAILS]\n\n" +
                "Milestones:\n" +
                "Week 1-2: Review lecture materials\n" +
                "Week 3: Meeting with module lecturer\n" +
                "Week 4: Take recovery exam\n\n" +
                "Please review and follow the recovery plan to improve your performance.\n\n" +
                "Best regards,\n" +
                "CRS Administration Team");
    }

    private void loadPerformanceReportTemplate() {
        subjectField.setText("CRS - Academic Performance Report");
        bodyArea.setText("Dear [STUDENT_NAME],\n\n" +
                "Your academic performance report for [SEMESTER] [YEAR] is ready.\n\n" +
                "Student ID: [STUDENT_ID]\n" +
                "Program: [PROGRAM]\n\n" +
                "Course Performance:\n" +
                "[COURSE_DETAILS]\n\n" +
                "Cumulative GPA (CGPA): [CGPA]\n\n" +
                "Please review your performance and contact your academic advisor if needed.\n\n" +
                "Best regards,\n" +
                "CRS Administration Team");
    }

    private void clearForm() {
        toField.setText("");
        subjectField.setText("");
        bodyArea.setText("");
        showStatus("", false);
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setForeground(isError ? Color.RED : Color.GREEN);
    }
}
