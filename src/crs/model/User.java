package crs.model;

import java.util.Date;

/**
 * User model class representing system users (Academic Officer, Course
 * Administrator, Student).
 * Extends AbstractUser for shared user functionality.
 */
public class User extends AbstractUser {
    private String userId;
    private String username;
    private String password; // Hashed password
    private String name;
    // email is inherited from AbstractUser
    private Role role;
    private boolean active;
    private Date createdAt;
    private Date lastModified;

    public User() {
        this.active = true;
        this.createdAt = new Date();
        this.lastModified = new Date();
    }

    public User(String userId, String username, String password, String name, String email, Role role) {
        this();
        this.userId = userId;
        this.username = username;
        this.password = password; // Should be hashed
        this.name = name;
        this.email = email; // from AbstractUser
        this.role = role;
    }

    // Implementation of abstract methods from AbstractUser
    @Override
    public String getId() {
        return userId;
    }

    @Override
    public String getDisplayName() {
        return name;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
        this.lastModified = new Date();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.lastModified = new Date();
    }

    // Override setEmail to update lastModified
    @Override
    public void setEmail(String email) {
        super.setEmail(email);
        this.lastModified = new Date();
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
        this.lastModified = new Date();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        this.lastModified = new Date();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getLastModified() {
        return lastModified;
    }

    public void setLastModified(Date lastModified) {
        this.lastModified = lastModified;
    }

    @Override
    public String toString() {
        return String.format("User{userId='%s', username='%s', name='%s', email='%s', role=%s, active=%s}",
                userId, username, name, email, role, active);
    }
}
