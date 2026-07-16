package crs.model;

import java.io.Serializable;

/**
 * RecoveryPlan model class representing a course recovery plan for a student.
 * Tracks failed components, action plans, milestones, and recovery progress.
 */
public class RecoveryPlan implements Serializable {
    private String planId;
    private String studentId;
    private String courseId;
    private String failedComponent; // Assignment, Exam, Project, Quiz, Others
    private int attemptNumber;      // 1, 2, or 3
    private String actionPlan;      // Recovery recommendations
    private String milestones;      // Target timeline/milestones
    private RecoveryStatus status;
    private String createdAt;       // Simple string format: yyyy-MM-dd HH:mm
    private String updatedAt;

    public RecoveryPlan() {
        this.status = RecoveryStatus.PENDING;
        this.attemptNumber = 1;
    }

    public RecoveryPlan(String planId, String studentId, String courseId, 
                       String failedComponent, int attemptNumber, 
                       String actionPlan, String milestones) {
        this();
        this.planId = planId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.failedComponent = failedComponent;
        this.attemptNumber = attemptNumber;
        this.actionPlan = actionPlan;
        this.milestones = milestones;
    }

    // Getters and Setters
    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getFailedComponent() {
        return failedComponent;
    }

    public void setFailedComponent(String failedComponent) {
        this.failedComponent = failedComponent;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(int attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public String getActionPlan() {
        return actionPlan;
    }

    public void setActionPlan(String actionPlan) {
        this.actionPlan = actionPlan;
    }

    public String getMilestones() {
        return milestones;
    }

    public void setMilestones(String milestones) {
        this.milestones = milestones;
    }

    public RecoveryStatus getStatus() {
        return status;
    }

    public void setStatus(RecoveryStatus status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Get display text for attempt type based on attempt number
     */
    public String getAttemptDescription() {
        switch (attemptNumber) {
            case 1:
                return "1st Attempt (Normal)";
            case 2:
                return "2nd Attempt (Resubmit Failed)";
            case 3:
                return "3rd Attempt (Redo All)";
            default:
                return "Attempt " + attemptNumber;
        }
    }

    @Override
    public String toString() {
        return String.format("RecoveryPlan{planId='%s', studentId='%s', courseId='%s', " +
                           "attempt=%d, status=%s}", 
                           planId, studentId, courseId, attemptNumber, status);
    }
}
