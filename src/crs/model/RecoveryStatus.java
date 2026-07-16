package crs.model;

/**
 * Enum representing the status of a recovery plan
 */
public enum RecoveryStatus {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String displayName;

    RecoveryStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RecoveryStatus fromString(String statusStr) {
        if (statusStr == null) return PENDING;
        
        statusStr = statusStr.trim();
        for (RecoveryStatus status : RecoveryStatus.values()) {
            if (status.name().equalsIgnoreCase(statusStr) || 
                status.getDisplayName().equalsIgnoreCase(statusStr)) {
                return status;
            }
        }
        return PENDING;
    }
}
