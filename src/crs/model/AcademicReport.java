package crs.model;

import crs.service.IExportable;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Academic report for a student.
 * Implements IExportable for exporting to different formats.
 */
public class AcademicReport implements IExportable {

    private Student student;
    private String fallbackStudentName;
    private String program;
    private String semester;
    private String yearOfStudy;
    private List<PerformanceRecord> records = new ArrayList<PerformanceRecord>();
    private double cgpa;
    private int totalCredits;
    private String recommendation;

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getFallbackStudentName() {
        return fallbackStudentName;
    }

    public void setFallbackStudentName(String fallbackStudentName) {
        this.fallbackStudentName = fallbackStudentName;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public List<PerformanceRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public void setRecords(List<PerformanceRecord> records) {
        this.records = new ArrayList<PerformanceRecord>(records);
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    public int getTotalCredits() {
        return totalCredits;
    }

    public void setTotalCredits(int totalCredits) {
        this.totalCredits = totalCredits;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public String getDisplayName() {
        if (student != null) {
            return student.getFullName();
        }
        if (fallbackStudentName != null) {
            return fallbackStudentName;
        }
        return "Unknown Student";
    }

    public String getStudentId() {
        if (student != null) {
            return student.getStudentId();
        }
        if (!records.isEmpty()) {
            return records.get(0).getStudentId();
        }
        return "";
    }

    // ========== IExportable Methods ==========

    @Override
    public void exportToPdf(String filePath) throws IOException {
        // Write formatted text to file
        BufferedWriter bw = new BufferedWriter(new FileWriter(filePath));
        try {
            bw.write(toFormattedText());
        } finally {
            bw.close();
        }
    }

    @Override
    public void exportToCsv(String filePath) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(filePath));
        try {
            // Header
            bw.write("StudentId,StudentName,Program,Semester,Year,CourseId,CourseName,CreditHours,Grade,GradePoint");
            bw.newLine();

            // Data rows
            for (int i = 0; i < records.size(); i++) {
                PerformanceRecord r = records.get(i);
                bw.write(escapeForCsv(getStudentId()) + "," +
                        escapeForCsv(getDisplayName()) + "," +
                        escapeForCsv(program) + "," +
                        escapeForCsv(semester) + "," +
                        escapeForCsv(yearOfStudy) + "," +
                        escapeForCsv(r.getCourseCode()) + "," +
                        escapeForCsv(r.getCourseTitle()) + "," +
                        r.getCreditHours() + "," +
                        escapeForCsv(r.getGrade()) + "," +
                        String.format("%.2f", r.getGradePoint()));
                bw.newLine();
            }

            // Summary row
            bw.newLine();
            bw.write("TOTAL CREDITS," + totalCredits + ",CGPA," + String.format("%.2f", cgpa));
            bw.newLine();
        } finally {
            bw.close();
        }
    }

    @Override
    public String toFormattedText() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ACADEMIC PERFORMANCE REPORT ===\n\n");
        sb.append("Student: " + getDisplayName() + " (" + getStudentId() + ")\n");
        sb.append("Program: " + (program != null ? program : "N/A") + "\n");
        sb.append("Semester: " + semester + " | Year: " + yearOfStudy + "\n");
        sb.append("\n");

        sb.append("COURSES:\n");
        sb.append(String.format("%-10s %-30s %6s %6s %8s\n",
                "CourseID", "Course Name", "Credit", "Grade", "Points"));
        sb.append("----------------------------------------------------------------\n");

        for (int i = 0; i < records.size(); i++) {
            PerformanceRecord r = records.get(i);
            sb.append(String.format("%-10s %-30s %6d %6s %8.2f\n",
                    r.getCourseCode(),
                    truncate(r.getCourseTitle(), 30),
                    r.getCreditHours(),
                    r.getGrade(),
                    r.getGradePoint()));
        }

        sb.append("----------------------------------------------------------------\n");
        sb.append("TOTAL CREDITS: " + totalCredits + " | CGPA: " + String.format("%.2f", cgpa) + "\n");
        sb.append("\nRECOMMENDATION: " + (recommendation != null ? recommendation : "N/A") + "\n");

        return sb.toString();
    }

    // Helper method for CSV export
    private String escapeForCsv(String value) {
        if (value == null)
            return "";
        String safe = value.replace("\"", "\"\"");
        if (safe.contains(",") || safe.contains("\"") || safe.contains("\n")) {
            return "\"" + safe + "\"";
        }
        return safe;
    }

    private String truncate(String value, int maxLen) {
        if (value == null)
            return "";
        if (value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen - 3) + "...";
    }
}
