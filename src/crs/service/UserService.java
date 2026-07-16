package crs.service;

import crs.model.LoginAction;
import crs.model.LoginLog;
import crs.model.Role;
import crs.model.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for user management operations
 * Handles CRUD operations, authentication, and password management
 */
public class UserService {
    private static final String USERS_CSV_FILE = "users.csv";
    private static final String LOGIN_LOG_FILE = "login_logs.dat"; // Binary format
    private Map<String, User> users;
    private List<LoginLog> loginLogs;
    private User currentUser;

    public UserService() {
        this.users = new HashMap<>();
        this.loginLogs = new ArrayList<>();
        loadUsers();
        loadLoginLogs();

        // Create default admin user if no users exist
        if (users.isEmpty()) {
            createDefaultAdmin();
        }
    }

    /**
     * Create default admin user
     */
    private void createDefaultAdmin() {
        User admin = new User("ADMIN001", "admin", hashPassword("admin123"),
                "System Administrator", "admin@university.edu", Role.ADMIN);
        users.put(admin.getUserId(), admin);
        saveUsers();
    }

    /**
     * Load users from CSV file
     */
    private void loadUsers() {
        Path path = Paths.get(USERS_CSV_FILE);
        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    User user = new User();
                    user.setUserId(parts[0].trim());
                    user.setUsername(parts[1].trim());
                    user.setPassword(parts[2].trim()); // Already hashed
                    user.setName(parts[3].trim());
                    user.setEmail(parts[4].trim());
                    user.setRole(Role.fromString(parts[5].trim()));
                    user.setActive(Boolean.parseBoolean(parts[6].trim()));

                    if (parts.length > 7) {
                        try {
                            user.setCreatedAt(new Date(Long.parseLong(parts[7].trim())));
                        } catch (NumberFormatException e) {
                            // Use current date if parsing fails
                        }
                    }

                    users.put(user.getUserId(), user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    /**
     * Save users to CSV file
     */
    private void saveUsers() {
        Path path = Paths.get(USERS_CSV_FILE);
        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            bw.write("UserId,Username,Password,Name,Email,Role,Active,CreatedAt\n");
            for (User user : users.values()) {
                bw.write(String.format("%s,%s,%s,%s,%s,%s,%s,%d\n",
                        user.getUserId(),
                        user.getUsername(),
                        user.getPassword(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole().name(),
                        user.isActive(),
                        user.getCreatedAt().getTime()));
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    /**
     * Load login logs from binary file
     */
    @SuppressWarnings("unchecked")
    private void loadLoginLogs() {
        Path path = Paths.get(LOGIN_LOG_FILE);
        if (!Files.exists(path)) {
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(LOGIN_LOG_FILE))) {
            loginLogs = (List<LoginLog>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading login logs: " + e.getMessage());
            loginLogs = new ArrayList<>();
        }
    }

    /**
     * Save login logs to binary file
     */
    private void saveLoginLogs() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(LOGIN_LOG_FILE))) {
            oos.writeObject(loginLogs);
        } catch (IOException e) {
            System.err.println("Error saving login logs: " + e.getMessage());
        }
    }

    /**
     * Hash password using MD5 (simple implementation - in production use BCrypt)
     */
    public String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Authenticate user
     */
    public boolean authenticate(String username, String password) {
        User user = findUserByUsername(username);
        if (user != null && user.isActive()) {
            String hashedPassword = hashPassword(password);
            if (user.getPassword().equals(hashedPassword)) {
                this.currentUser = user;
                logLogin(user, LoginAction.LOGIN, true);
                return true;
            } else {
                logLogin(user, LoginAction.LOGIN, false);
            }
        }
        return false;
    }

    /**
     * Find user by username
     */
    public User findUserByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    /**
     * Find user by ID
     */
    public User findUserById(String userId) {
        return users.get(userId);
    }

    /**
     * Delete a user by ID
     */
    public boolean deleteUser(String userId) {
        if (userId == null || userId.isEmpty()) {
            return false;
        }
        User removed = users.remove(userId);
        if (removed != null) {
            saveUsers();
            return true;
        }
        return false;
    }

    /**
     * Log login/logout action
     */
    private void logLogin(User user, LoginAction action, boolean success) {
        if (user != null) {
            LoginLog log = new LoginLog(user.getUserId(), user.getUsername(),
                    action, "localhost", success);
            loginLogs.add(log);

            // Keep only last 1000 logs to prevent file from growing too large
            if (loginLogs.size() > 1000) {
                loginLogs = loginLogs.subList(loginLogs.size() - 1000, loginLogs.size());
            }

            saveLoginLogs();
        }
    }

    /**
     * Logout current user
     */
    public void logout() {
        if (currentUser != null) {
            logLogin(currentUser, LoginAction.LOGOUT, true);
            currentUser = null;
        }
    }

    /**
     * Get current logged-in user
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Add new user
     */
    public boolean addUser(String userId, String username, String password,
            String name, String email, Role role) {
        if (users.containsKey(userId)) {
            return false; // User ID already exists
        }
        if (findUserByUsername(username) != null) {
            return false; // Username already exists
        }

        User user = new User(userId, username, hashPassword(password), name, email, role);
        users.put(userId, user);
        saveUsers();
        return true;
    }

    /**
     * Update user
     */
    public boolean updateUser(String userId, String username, String name, String email, Role role, boolean active) {
        User user = users.get(userId);
        if (user == null) {
            return false;
        }

        // Check if username is being changed and if it conflicts with existing user
        if (!user.getUsername().equalsIgnoreCase(username)) {
            User existingUser = findUserByUsername(username);
            if (existingUser != null && !existingUser.getUserId().equals(userId)) {
                return false; // Username already exists for another user
            }
        }

        user.setUsername(username);
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setActive(active);
        saveUsers();
        return true;
    }

    /**
     * Deactivate user
     */
    public boolean deactivateUser(String userId) {
        User user = users.get(userId);
        if (user == null || user.getUserId().equals(getCurrentUser() != null ? getCurrentUser().getUserId() : "")) {
            return false; // Cannot deactivate self
        }
        user.setActive(false);
        saveUsers();
        return true;
    }

    /**
     * Reset password
     */
    public boolean resetPassword(String userId, String newPassword) {
        User user = users.get(userId);
        if (user == null) {
            return false;
        }
        user.setPassword(hashPassword(newPassword));
        saveUsers();
        return true;
    }

    /**
     * Recover password - generates temporary password
     */
    public String recoverPassword(String username, String email) {
        User user = findUserByUsername(username);
        if (user != null && user.getEmail().equalsIgnoreCase(email) && user.isActive()) {
            // Generate temporary password
            String tempPassword = generateTempPassword();
            user.setPassword(hashPassword(tempPassword));
            saveUsers();
            return tempPassword;
        }
        return null;
    }

    /**
     * Generate temporary password
     */
    private String generateTempPassword() {
        Random random = new Random();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * Get all users
     */
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    /**
     * Get active users
     */
    public List<User> getActiveUsers() {
        return users.values().stream()
                .filter(User::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Check if current user has permission for a role
     */
    public boolean hasPermission(Role requiredRole) {
        if (currentUser == null)
            return false;
        if (currentUser.getRole() == Role.ADMIN)
            return true;
        return currentUser.getRole() == requiredRole;
    }

    /**
     * Get login logs (for admin view)
     */
    public List<LoginLog> getLoginLogs() {
        return new ArrayList<>(loginLogs);
    }
}
