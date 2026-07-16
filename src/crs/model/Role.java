package crs.model;

/**
 * Enum for user roles in the system.
 * Each role has different permissions.
 */
public enum Role {
    STUDENT("Student"),
    ACADEMIC_OFFICER("Academic Officer"),
    COURSE_ADMINISTRATOR("Course Administrator"),
    ADMIN("Administrator");

    private String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Convert string to Role.
     */
    public static Role fromString(String roleStr) {
        if (roleStr == null)
            return null;

        roleStr = roleStr.trim();
        for (Role role : Role.values()) {
            if (role.name().equalsIgnoreCase(roleStr) ||
                    role.getDisplayName().equalsIgnoreCase(roleStr)) {
                return role;
            }
        }
        return null;
    }

    /**
     * Check if role can access a panel.
     */
    public boolean canAccess(String panelName) {
        if (this == ADMIN) {
            return true;
        }

        if (this == COURSE_ADMINISTRATOR) {
            return panelName.equals("DASHBOARD") ||
                    panelName.equals("USER_MANAGEMENT") ||
                    panelName.equals("ELIGIBILITY") ||
                    panelName.equals("PERFORMANCE") ||
                    panelName.equals("PERFORMANCE_ADMIN") ||
                    panelName.equals("EMAIL");
        }

        if (this == ACADEMIC_OFFICER) {
            return panelName.equals("DASHBOARD") ||
                    panelName.equals("USER_MANAGEMENT") ||
                    panelName.equals("COURSE_RECOVERY") ||
                    panelName.equals("ELIGIBILITY") ||
                    panelName.equals("PERFORMANCE") ||
                    panelName.equals("PERFORMANCE_ADMIN") ||
                    panelName.equals("EMAIL");
        }

        if (this == STUDENT) {
            return panelName.equals("DASHBOARD") ||
                    panelName.equals("MY_PERFORMANCE") ||
                    panelName.equals("MY_RECOVERY") ||
                    panelName.equals("STUDENT_DASHBOARD");
        }

        return false;
    }

    /**
     * Check if role can manage users.
     */
    public boolean canManageUsers() {
        return this == ADMIN;
    }

    /**
     * Check if role can view users.
     */
    public boolean canViewUsers() {
        return this == ADMIN || this == COURSE_ADMINISTRATOR || this == ACADEMIC_OFFICER;
    }

    /**
     * Check if role can enrol students.
     */
    public boolean canEnrolStudents() {
        return this == ADMIN || this == COURSE_ADMINISTRATOR;
    }

    /**
     * Check if role can manage recovery plans.
     */
    public boolean canManageAllRecoveryPlans() {
        return this == ADMIN || this == ACADEMIC_OFFICER;
    }

    /**
     * Check if role can view performance reports.
     */
    public boolean canViewPerformanceReports() {
        return this == ADMIN || this == COURSE_ADMINISTRATOR || this == ACADEMIC_OFFICER;
    }

    /**
     * Check if role can manage performance reports.
     */
    public boolean canManagePerformanceReports() {
        return this == ADMIN || this == COURSE_ADMINISTRATOR || this == ACADEMIC_OFFICER;
    }

    /**
     * Check if this is a student role.
     */
    public boolean isStudent() {
        return this == STUDENT;
    }

    /**
     * Check if this is an admin role.
     */
    public boolean isAdmin() {
        return this == ADMIN;
    }
}
