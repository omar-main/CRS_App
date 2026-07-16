package crs.model;

import java.io.Serializable;
import java.util.Date;

/**
 * LoginLog model class for tracking user login/logout activities
 * Timestamps are stored in binary form (serialized Date objects)
 */
public class LoginLog implements Serializable {
    private String userId;
    private String username;
    private LoginAction action; // LOGIN or LOGOUT
    private Date timestamp; // Stored as binary (Serializable Date)
    private String ipAddress;
    private boolean success;

    public LoginLog() {
        this.timestamp = new Date();
        this.success = true;
    }

    public LoginLog(String userId, String username, LoginAction action) {
        this();
        this.userId = userId;
        this.username = username;
        this.action = action;
    }

    public LoginLog(String userId, String username, LoginAction action, String ipAddress, boolean success) {
        this(userId, username, action);
        this.ipAddress = ipAddress;
        this.success = success;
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

    public LoginAction getAction() {
        return action;
    }

    public void setAction(LoginAction action) {
        this.action = action;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Override
    public String toString() {
        return String.format("LoginLog{userId='%s', username='%s', action=%s, timestamp=%s, success=%s}",
                userId, username, action, timestamp, success);
    }
}


