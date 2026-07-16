package crs.service;

import crs.model.User;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Date;
import java.util.Properties;

/**
 * Email service using JavaMail API
 * Handles sending emails for various system notifications
 */
public class EmailService {
    private static EmailService instance;
    private Properties mailProperties;
    private String smtpHost;
    private int smtpPort;
    private String smtpUser;
    private String smtpPassword;
    private boolean configured;

    private EmailService() {
        this.mailProperties = new Properties();
        this.configured = false;
        loadConfiguration();
    }

    public static synchronized EmailService getInstance() {
        if (instance == null) {
            instance = new EmailService();
        }
        return instance;
    }

    /**
     * Load email configuration
     * In production, this should read from a config file
     */
    private void loadConfiguration() {
        // Default Gmail SMTP configuration (for testing)
        // Users should configure their own SMTP settings
        this.smtpHost = System.getProperty("mail.smtp.host", "smtp.gmail.com");
        this.smtpPort = Integer.parseInt(System.getProperty("mail.smtp.port", "587"));
        this.smtpUser = System.getProperty("mail.smtp.user", "");
        this.smtpPassword = System.getProperty("mail.smtp.password", "");

        // Configure mail properties
        mailProperties.put("mail.smtp.host", smtpHost);
        mailProperties.put("mail.smtp.port", String.valueOf(smtpPort));
        mailProperties.put("mail.smtp.auth", "true");
        mailProperties.put("mail.smtp.starttls.enable", "true");
        mailProperties.put("mail.smtp.starttls.required", "true");
        mailProperties.put("mail.smtp.ssl.trust", smtpHost);

        // Check if credentials are configured
        configured = smtpUser != null && !smtpUser.isEmpty() &&
                smtpPassword != null && !smtpPassword.isEmpty();
    }

    /**
     * Configure SMTP settings
     */
    public void configure(String host, int port, String user, String password) {
        configure(host, port, user, password, false);
    }

    /**
     * Configure SMTP settings with SSL option
     */
    public void configure(String host, int port, String user, String password, boolean useSSL) {
        this.smtpHost = host;
        this.smtpPort = port;
        this.smtpUser = user;
        this.smtpPassword = password;

        mailProperties.clear();
        mailProperties.put("mail.smtp.host", host);
        mailProperties.put("mail.smtp.port", String.valueOf(port));
        mailProperties.put("mail.smtp.auth", "true");

        if (useSSL) {
            // SSL configuration (port 465)
            mailProperties.put("mail.smtp.ssl.enable", "true");
            mailProperties.put("mail.smtp.ssl.trust", host);
            mailProperties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            mailProperties.put("mail.smtp.socketFactory.port", String.valueOf(port));
            mailProperties.put("mail.smtp.socketFactory.fallback", "false");
        } else {
            // TLS configuration (port 587) - used by Outlook, Yahoo, etc.
            mailProperties.put("mail.smtp.starttls.enable", "true");
            mailProperties.put("mail.smtp.starttls.required", "false"); // Changed to false for better compatibility
            mailProperties.put("mail.smtp.ssl.trust", "*"); // Trust all hosts
            // Additional Outlook-specific settings
            mailProperties.put("mail.smtp.connectiontimeout", "10000"); // 10 seconds
            mailProperties.put("mail.smtp.timeout", "10000"); // 10 seconds
            mailProperties.put("mail.smtp.writetimeout", "10000"); // 10 seconds
        }

        // Common settings for all providers
        mailProperties.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        mailProperties.put("mail.debug", "false");

        configured = user != null && !user.isEmpty() && password != null && !password.isEmpty();
    }

    /**
     * Get the configured email address.
     */
    public String getConfiguredEmail() {
        return smtpUser;
    }

    /**
     * Send email
     */
    public boolean sendEmail(String to, String subject, String body) {
        if (!configured) {
            System.err.println("Email service not configured. Please configure SMTP settings.");
            lastErrorMessage = "Email service not configured. Please configure SMTP settings.";
            return false;
        }

        System.out.println("=== Starting Email Send ===");
        System.out.println("To: " + to);
        System.out.println("From: " + smtpUser);
        System.out.println("Subject: " + subject);
        System.out.println("SMTP Host: " + smtpHost);
        System.out.println("SMTP Port: " + smtpPort);
        System.out.println("Using SSL: " + mailProperties.getProperty("mail.smtp.ssl.enable", "false"));

        Transport transport = null;
        try {
            Session session = Session.getInstance(mailProperties, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    System.out.println("Authenticating with user: " + smtpUser);
                    return new PasswordAuthentication(smtpUser, smtpPassword);
                }
            });

            // Enable debug for troubleshooting - shows SMTP communication details
            session.setDebug(true);
            System.out.println("SMTP Debug mode enabled - check output below for server communication");

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(smtpUser));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            message.setSentDate(new Date());

            // Use Transport to send message
            System.out.println("Connecting to SMTP server...");
            transport = session.getTransport("smtp");
            transport.connect(smtpHost, smtpPort, smtpUser, smtpPassword);
            System.out.println("Connected to SMTP server successfully!");

            System.out.println("Sending message...");
            transport.sendMessage(message, message.getAllRecipients());
            System.out.println("Message sent to SMTP server!");

            System.out.println("=== Email sent successfully to: " + to + " ===");
            lastErrorMessage = "";
            return true;

        } catch (MessagingException e) {
            String errorMsg = getDetailedErrorMessage(e);
            System.err.println("=== Email Send Failed ===");
            System.err.println("Error type: MessagingException");
            System.err.println("Error message: " + errorMsg);
            System.err.println("Exception details:");
            e.printStackTrace();

            // Special handling for Outlook/Office365 authentication errors
            if (errorMsg.contains("basic authentication is disabled") ||
                    errorMsg.contains("5.7.139") ||
                    errorMsg.contains("SmtpClientAuthenticationDisabled")) {
                lastErrorMessage = errorMsg +
                        "\n\n⚠️ CRITICAL: Outlook/Office365 has COMPLETELY disabled basic authentication for your account.\n"
                        +
                        "Even App Passwords may not work because basic auth is disabled at the server level.\n\n" +
                        "QUICKEST SOLUTION - Use a Different Email Provider:\n" +
                        "✅ YAHOO MAIL (RECOMMENDED - Easiest to set up):\n" +
                        "   - SMTP Host: smtp.mail.yahoo.com\n" +
                        "   - Port: 587\n" +
                        "   - Use SSL: UNCHECKED\n" +
                        "   - Use your regular Yahoo password (no App Password needed)\n\n" +
                        "✅ ZOHO MAIL:\n" +
                        "   - SMTP Host: smtp.zoho.com\n" +
                        "   - Port: 587\n" +
                        "   - Use SSL: UNCHECKED\n" +
                        "   - Use your regular Zoho password\n\n" +
                        "OTHER OPTIONS (if you must use Outlook):\n" +
                        "1. For Office365/Work: Contact IT admin to enable \"SMTP AUTH\" in Microsoft 365 Admin Center\n"
                        +
                        "2. For Personal Outlook: Basic auth may be permanently disabled - try contacting Microsoft Support\n"
                        +
                        "3. Consider using OAuth2 (requires code changes - see OUTLOOK_AUTHENTICATION_FIX.md)\n\n" +
                        "💡 TIP: Yahoo Mail and Zoho Mail work immediately with no special setup required!";
            } else if (errorMsg.contains("Too many bad auth attempts") ||
                    errorMsg.contains("AUTH005") ||
                    errorMsg.contains("bad auth")) {
                lastErrorMessage = errorMsg +
                        "\n\n🔒 YAHOO ACCOUNT TEMPORARILY LOCKED:\n" +
                        "Yahoo has temporarily blocked your account due to too many failed login attempts.\n" +
                        "This is a security measure to protect your account.\n\n" +
                        "SOLUTIONS:\n" +
                        "1. ⏰ WAIT 15-30 MINUTES\n" +
                        "   - The lockout is temporary (usually 15-30 minutes)\n" +
                        "   - Do NOT try again immediately - it will extend the lockout\n" +
                        "   - Wait at least 30 minutes before trying again\n\n" +
                        "2. ✅ VERIFY YOUR PASSWORD\n" +
                        "   - Make sure you're using the CORRECT Yahoo password\n" +
                        "   - Try logging into Yahoo Mail web to confirm password works\n" +
                        "   - If password doesn't work on web, reset it first\n\n" +
                        "3. 🔑 GENERATE YAHOO APP PASSWORD (If enabled):\n" +
                        "   - Go to https://login.yahoo.com/account/security\n" +
                        "   - Sign in with your Yahoo account\n" +
                        "   - Enable \"Generate app password\" if available\n" +
                        "   - Generate a new app password and use it in CRS\n\n" +
                        "4. 🔐 ENABLE \"Less secure app access\" (If available):\n" +
                        "   - Some Yahoo accounts may need this enabled\n" +
                        "   - Go to Yahoo Account Security settings\n\n" +
                        "5. ✅ ALTERNATIVE: Use Zoho Mail\n" +
                        "   - If Yahoo continues to have issues, try Zoho Mail\n" +
                        "   - SMTP Host: smtp.zoho.com, Port: 587\n" +
                        "   - Use SSL: UNCHECKED\n\n" +
                        "⏳ IMPORTANT: Wait at least 30 minutes before trying Yahoo again!";
            } else {
                lastErrorMessage = errorMsg;
            }
            return false;
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg == null || errorMsg.isEmpty()) {
                errorMsg = "Unknown error: " + e.getClass().getName();
            }
            System.err.println("=== Email Send Failed ===");
            System.err.println("Error type: " + e.getClass().getName());
            System.err.println("Error message: " + errorMsg);
            System.err.println("Exception details:");
            e.printStackTrace();
            lastErrorMessage = errorMsg;
            return false;
        } finally {
            if (transport != null) {
                try {
                    transport.close();
                } catch (MessagingException e) {
                    // Ignore close errors
                }
            }
        }
    }

    /**
     * Get detailed error message from MessagingException
     */
    private String getDetailedErrorMessage(MessagingException e) {
        StringBuilder error = new StringBuilder(e.getMessage());

        Exception nextException = e.getNextException();
        if (nextException != null) {
            error.append("\nUnderlying error: ").append(nextException.getMessage());
            if (nextException instanceof javax.net.ssl.SSLException) {
                error.append("\nSSL/TLS connection failed. Try disabling SSL or check port settings.");
            }
            if (nextException.getMessage() != null &&
                    nextException.getMessage().contains("535")) {
                error.append("\nAuthentication failed. Please check your email and password.");
            }
            if (nextException.getMessage() != null &&
                    (nextException.getMessage().contains("timeout") ||
                            nextException.getMessage().contains("Connection timed out"))) {
                error.append("\nConnection timeout. Check your internet connection and firewall settings.");
            }
        }

        return error.toString();
    }

    /**
     * Get last error message (for debugging)
     */
    private String lastErrorMessage = "";

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    /**
     * Send account creation notification
     */
    public boolean sendAccountCreationEmail(User user, String temporaryPassword) {
        String subject = "Welcome to Course Recovery System (CRS)";
        String body = String.format(
                "Dear %s,\n\n" +
                        "Your account has been created successfully!\n\n" +
                        "Account Details:\n" +
                        "User ID: %s\n" +
                        "Username: %s\n" +
                        "Role: %s\n" +
                        "Temporary Password: %s\n\n" +
                        "Please login and change your password immediately.\n\n" +
                        "Best regards,\n" +
                        "CRS Administration Team",
                user.getName(), user.getUserId(), user.getUsername(),
                user.getRole().getDisplayName(), temporaryPassword);
        return sendEmail(user.getEmail(), subject, body);
    }

    /**
     * Send password reset notification
     */
    public boolean sendPasswordResetEmail(User user, String newPassword) {
        String subject = "CRS - Password Reset Notification";
        String body = String.format(
                "Dear %s,\n\n" +
                        "Your password has been reset.\n\n" +
                        "Your new temporary password is: %s\n\n" +
                        "Please login and change your password immediately for security reasons.\n\n" +
                        "If you did not request this password reset, please contact the administrator.\n\n" +
                        "Best regards,\n" +
                        "CRS Administration Team",
                user.getName(), newPassword);
        return sendEmail(user.getEmail(), subject, body);
    }

    /**
     * Send password recovery email
     */
    public boolean sendPasswordRecoveryEmail(User user, String temporaryPassword) {
        String subject = "CRS - Password Recovery";
        String body = String.format(
                "Dear %s,\n\n" +
                        "You have requested to recover your password.\n\n" +
                        "Your temporary password is: %s\n\n" +
                        "Please login with this temporary password and change it immediately.\n\n" +
                        "If you did not request this recovery, please contact the administrator immediately.\n\n" +
                        "Best regards,\n" +
                        "CRS Administration Team",
                user.getName(), temporaryPassword);
        return sendEmail(user.getEmail(), subject, body);
    }

    /**
     * Send course recovery plan notification
     */
    public boolean sendRecoveryPlanEmail(String studentEmail, String studentName,
            String courseCode, String actionPlan, String milestones) {
        String subject = "CRS - Course Recovery Plan Notification";
        String body = String.format(
                "Dear %s,\n\n" +
                        "A course recovery plan has been created/updated for you.\n\n" +
                        "Course: %s\n\n" +
                        "Action Plan:\n%s\n\n" +
                        "Milestones:\n%s\n\n" +
                        "Please review and follow the recovery plan to improve your performance.\n\n" +
                        "Best regards,\n" +
                        "CRS Administration Team",
                studentName, courseCode, actionPlan, milestones);
        return sendEmail(studentEmail, subject, body);
    }

    /**
     * Send academic performance report notification
     */
    public boolean sendPerformanceReportEmail(String studentEmail, String studentName,
            String reportDetails) {
        String subject = "CRS - Academic Performance Report";
        String body = String.format(
                "Dear %s,\n\n" +
                        "Your academic performance report is ready.\n\n" +
                        "Report Details:\n%s\n\n" +
                        "Please review your performance and contact your academic advisor if needed.\n\n" +
                        "Best regards,\n" +
                        "CRS Administration Team",
                studentName, reportDetails);
        return sendEmail(studentEmail, subject, body);
    }

    /**
     * Check if email service is configured
     */
    public boolean isConfigured() {
        return configured;
    }

    /**
     * Get SMTP configuration status
     */
    public String getConfigurationStatus() {
        if (configured) {
            return String.format("Configured: %s:%d (User: %s)", smtpHost, smtpPort, smtpUser);
        }
        return "Not configured. Please set up SMTP settings.";
    }
}
