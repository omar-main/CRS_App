package crs.model;

import java.io.Serializable;

/**
 * Base class for user entities in the system.
 * Provides shared email field and common methods.
 */
public abstract class AbstractUser implements Serializable {

    protected String email;

    /**
     * Get the unique identifier for this user.
     */
    public abstract String getId();

    /**
     * Get the display name for this user.
     */
    public abstract String getDisplayName();

    /**
     * Get email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Set email address.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Check if email is valid.
     */
    public boolean hasValidEmail() {
        return email != null && !email.trim().isEmpty() && email.contains("@");
    }

    /**
     * Get summary text for display.
     */
    public String getSummary() {
        return getDisplayName() + " (" + getId() + ")";
    }
}
