package crs.service;

import crs.model.RecoveryPlan;
import crs.model.RecoveryStatus;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for recovery plan management operations.
 * Handles CRUD operations and file persistence using CSV format.
 */
public class RecoveryPlanService {
    private static final String RECOVERY_PLANS_CSV_FILE = "recovery_plans.csv";
    private static final String CSV_HEADER = "PlanId,StudentId,CourseId,FailedComponent,AttemptNumber,ActionPlan,Milestones,Status,CreatedAt,UpdatedAt";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_ATTEMPTS = 3;

    private Map<String, RecoveryPlan> plans;

    public RecoveryPlanService() {
        this.plans = new HashMap<>();
        loadPlans();
    }

    /**
     * Load recovery plans from CSV file
     */
    private void loadPlans() {
        Path path = Paths.get(RECOVERY_PLANS_CSV_FILE);
        if (!Files.exists(path)) {
            System.out.println("Recovery plans CSV not found, will create on first save.");
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;

                String[] parts = parseCSVLine(line);
                if (parts.length >= 10) {
                    try {
                        RecoveryPlan plan = new RecoveryPlan();
                        plan.setPlanId(parts[0].trim());
                        plan.setStudentId(parts[1].trim());
                        plan.setCourseId(parts[2].trim());
                        plan.setFailedComponent(parts[3].trim());
                        plan.setAttemptNumber(Integer.parseInt(parts[4].trim()));
                        plan.setActionPlan(parts[5].trim());
                        plan.setMilestones(parts[6].trim());
                        plan.setStatus(RecoveryStatus.fromString(parts[7].trim()));
                        plan.setCreatedAt(parts[8].trim());
                        plan.setUpdatedAt(parts[9].trim());

                        plans.put(plan.getPlanId(), plan);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing recovery plan: " + line);
                    }
                }
            }
            System.out.println("Loaded " + plans.size() + " recovery plans from CSV");
        } catch (IOException e) {
            System.err.println("Error loading recovery plans: " + e.getMessage());
        }
    }

    /**
     * Save recovery plans to CSV file
     */
    private void savePlans() {
        Path path = Paths.get(RECOVERY_PLANS_CSV_FILE);
        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            bw.write(CSV_HEADER);
            bw.newLine();
            for (RecoveryPlan plan : plans.values()) {
                bw.write(String.format("%s,%s,%s,%s,%d,%s,%s,%s,%s,%s",
                        escapeCSV(plan.getPlanId()),
                        escapeCSV(plan.getStudentId()),
                        escapeCSV(plan.getCourseId()),
                        escapeCSV(plan.getFailedComponent()),
                        plan.getAttemptNumber(),
                        escapeCSV(plan.getActionPlan()),
                        escapeCSV(plan.getMilestones()),
                        plan.getStatus().name(),
                        escapeCSV(plan.getCreatedAt()),
                        escapeCSV(plan.getUpdatedAt())));
                bw.newLine();
            }
            System.out.println("Saved " + plans.size() + " recovery plans to CSV");
        } catch (IOException e) {
            System.err.println("Error saving recovery plans: " + e.getMessage());
        }
    }

    /**
     * Simple CSV line parser (handles quoted values)
     */
    private String[] parseCSVLine(String line) {
        List<String> values = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();

        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                values.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        values.add(current.toString());
        return values.toArray(new String[0]);
    }

    /**
     * Escape CSV value (quote if contains comma or quote)
     */
    private String escapeCSV(String value) {
        if (value == null)
            return "";
        String normalized = value.replace("\"", "\"\"");
        if (normalized.contains(",") || normalized.contains("\"") || normalized.contains("\n")) {
            return "\"" + normalized + "\"";
        }
        return normalized;
    }

    /**
     * Generate unique plan ID
     */
    private String generatePlanId() {
        return "RP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Get current timestamp as string
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DATE_FORMAT);
    }

    /**
     * Calculate the attempt number for a student+course combination.
     * Returns the next attempt number (1, 2, or 3).
     * Returns -1 if max attempts (3) already reached.
     */
    public int getAttemptNumber(String studentId, String courseId) {
        if (studentId == null || courseId == null)
            return 1;

        long existingAttempts = plans.values().stream()
                .filter(p -> p.getStudentId().equalsIgnoreCase(studentId.trim()) &&
                        p.getCourseId().equalsIgnoreCase(courseId.trim()))
                .count();

        int nextAttempt = (int) existingAttempts + 1;
        return nextAttempt <= MAX_ATTEMPTS ? nextAttempt : -1;
    }

    /**
     * Check if a new plan can be added for student+course
     */
    public boolean canAddPlan(String studentId, String courseId) {
        return getAttemptNumber(studentId, courseId) != -1;
    }

    /**
     * Add a new recovery plan.
     * Automatically sets planId, attemptNumber, createdAt, and updatedAt.
     * Returns null if max attempts exceeded.
     */
    public RecoveryPlan addPlan(RecoveryPlan plan) {
        if (plan == null)
            return null;

        int attemptNumber = getAttemptNumber(plan.getStudentId(), plan.getCourseId());
        if (attemptNumber == -1) {
            return null; // Max attempts exceeded
        }

        plan.setPlanId(generatePlanId());
        plan.setAttemptNumber(attemptNumber);
        plan.setCreatedAt(getCurrentTimestamp());
        plan.setUpdatedAt(getCurrentTimestamp());

        if (plan.getStatus() == null) {
            plan.setStatus(RecoveryStatus.PENDING);
        }

        plans.put(plan.getPlanId(), plan);
        savePlans();
        return plan;
    }

    /**
     * Update an existing recovery plan.
     * Only updates modifiable fields (not planId, studentId, courseId,
     * attemptNumber, createdAt).
     */
    public boolean updatePlan(RecoveryPlan updatedPlan) {
        if (updatedPlan == null || updatedPlan.getPlanId() == null) {
            return false;
        }

        RecoveryPlan existing = plans.get(updatedPlan.getPlanId());
        if (existing == null) {
            return false;
        }

        // Update only modifiable fields
        existing.setFailedComponent(updatedPlan.getFailedComponent());
        existing.setActionPlan(updatedPlan.getActionPlan());
        existing.setMilestones(updatedPlan.getMilestones());
        existing.setStatus(updatedPlan.getStatus());
        existing.setUpdatedAt(getCurrentTimestamp());

        savePlans();
        return true;
    }

    /**
     * Remove a recovery plan by ID
     */
    public boolean removePlan(String planId) {
        if (planId == null)
            return false;

        RecoveryPlan removed = plans.remove(planId);
        if (removed != null) {
            savePlans();
            return true;
        }
        return false;
    }

    /**
     * Get a plan by ID
     */
    public RecoveryPlan getPlanById(String planId) {
        return plans.get(planId);
    }

    /**
     * Get all plans for a specific student
     */
    public List<RecoveryPlan> getPlansByStudent(String studentId) {
        if (studentId == null)
            return new ArrayList<>();

        return plans.values().stream()
                .filter(p -> p.getStudentId().equalsIgnoreCase(studentId.trim()))
                .sorted(Comparator.comparing(RecoveryPlan::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get all plans for a specific course
     */
    public List<RecoveryPlan> getPlansByCourse(String courseId) {
        if (courseId == null)
            return new ArrayList<>();

        return plans.values().stream()
                .filter(p -> p.getCourseId().equalsIgnoreCase(courseId.trim()))
                .sorted(Comparator.comparing(RecoveryPlan::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get all recovery plans
     */
    public List<RecoveryPlan> getAllPlans() {
        return plans.values().stream()
                .sorted(Comparator.comparing(RecoveryPlan::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get total number of plans
     */
    public int getTotalPlans() {
        return plans.size();
    }

    /**
     * Get plans by status
     */
    public List<RecoveryPlan> getPlansByStatus(RecoveryStatus status) {
        if (status == null)
            return new ArrayList<>();

        return plans.values().stream()
                .filter(p -> p.getStatus() == status)
                .sorted(Comparator.comparing(RecoveryPlan::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }
}
