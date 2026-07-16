package crs.service;

import crs.model.AcademicReport;
import crs.model.PerformanceRecord;
import crs.model.Student;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Handles academic performance data loading, aggregation, and exporting.
 */
public class PerformanceReportService {

    private static final String PERFORMANCE_CSV_FILE = "student_performance_records.csv";
    private static final DecimalFormat GPA_FORMAT = new DecimalFormat("0.00");

    private static final Map<String, Double> GRADE_POINTS = new HashMap<>();

    static {
        GRADE_POINTS.put("A+", 4.00);
        GRADE_POINTS.put("A", 4.00);
        GRADE_POINTS.put("A-", 3.70);
        GRADE_POINTS.put("B+", 3.30);
        GRADE_POINTS.put("B", 3.00);
        GRADE_POINTS.put("B-", 2.70);
        GRADE_POINTS.put("C+", 2.30);
        GRADE_POINTS.put("C", 2.00);
        GRADE_POINTS.put("C-", 1.70);
        GRADE_POINTS.put("D+", 1.30);
        GRADE_POINTS.put("D", 1.00);
        GRADE_POINTS.put("F", 0.00);
    }

    private final List<PerformanceRecord> records = new ArrayList<>();
    private Path csvPath;

    public PerformanceReportService() {
        csvPath = resolveCsvPath();
        loadRecords();
    }

    /**
     * Reload records from CSV file. Useful after external changes to the CSV.
     */
    public void reloadRecords() {
        loadRecords();
        System.out.println("Reloaded " + records.size() + " performance records from CSV.");
    }

    private Path resolveCsvPath() {
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path[] candidates = {
                currentDir.resolve(PERFORMANCE_CSV_FILE),
                currentDir.getParent() != null ? currentDir.getParent().resolve(PERFORMANCE_CSV_FILE) : null,
                Paths.get(PERFORMANCE_CSV_FILE)
        };

        for (Path candidate : candidates) {
            if (candidate != null && Files.exists(candidate)) {
                return candidate;
            }
        }
        // Return the most likely location (project root)
        return currentDir.resolve(PERFORMANCE_CSV_FILE);
    }

    private void loadRecords() {
        records.clear();
        if (!Files.exists(csvPath)) {
            System.err.println("Performance CSV file not found: " + csvPath.toAbsolutePath());
            System.err.println("Will create new file on first save.");
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = parseCsvLine(line);
                if (parts.length < 10) {
                    continue;
                }
                try {
                    PerformanceRecord record = new PerformanceRecord();
                    int offset = parts.length == 11 ? 1 : 0;
                    if (offset == 1) {
                        record.setRecordId(parts[0].trim());
                    } else {
                        record.setRecordId(generateRecordId());
                    }
                    record.setStudentId(parts[0 + offset].trim());
                    record.setStudentName(parts[1 + offset].trim());
                    record.setProgram(parts[2 + offset].trim());
                    record.setYearOfStudy(parts[3 + offset].trim());
                    record.setSemester(parts[4 + offset].trim());
                    record.setCourseCode(parts[5 + offset].trim());
                    record.setCourseTitle(parts[6 + offset].trim());
                    record.setCreditHours(Integer.parseInt(parts[7 + offset].trim()));
                    record.setGrade(parts[8 + offset].trim().toUpperCase(Locale.ROOT));

                    double gradePoint;
                    if (parts.length > 9 + offset && !parts[9 + offset].trim().isEmpty()) {
                        gradePoint = Double.parseDouble(parts[9 + offset].trim());
                    } else {
                        gradePoint = GRADE_POINTS.getOrDefault(record.getGrade(), 0.0);
                    }
                    record.setGradePoint(gradePoint);
                    records.add(record);
                } catch (NumberFormatException ex) {
                    System.err.println("Skipping performance record due to parse error: " + line);
                }
            }
            System.out.println("Loaded " + records.size() + " performance records.");
        } catch (IOException e) {
            System.err.println("Error loading performance data: " + e.getMessage());
        }
    }

    private String[] parseCsvLine(String line) {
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

    private String generateRecordId() {
        return "PR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    public double resolveGradePoint(String grade) {
        if (grade == null) {
            return 0.0;
        }
        return GRADE_POINTS.getOrDefault(grade.toUpperCase(Locale.ROOT), 0.0);
    }

    public List<PerformanceRecord> getAllRecords() {
        return new ArrayList<>(records);
    }

    public List<PerformanceRecord> getRecordsByStudent(String studentId) {
        return records.stream()
                .filter(r -> r.getStudentId().equalsIgnoreCase(studentId))
                .collect(Collectors.toList());
    }

    public AcademicReport generateReport(Student student,
            String studentId,
            String semester,
            String yearOfStudy) {
        if (studentId == null || semester == null || yearOfStudy == null) {
            return null;
        }

        String studentIdTrimmed = studentId.trim();
        String semesterTrimmed = semester.trim();
        String yearTrimmed = yearOfStudy.trim();

        System.out.println("Generating report for: StudentID=" + studentIdTrimmed
                + ", Semester=" + semesterTrimmed + ", Year=" + yearTrimmed);
        System.out.println("Total records in memory: " + records.size());

        List<PerformanceRecord> filtered = records.stream()
                .filter(r -> {
                    boolean matches = r.getStudentId().equalsIgnoreCase(studentIdTrimmed)
                            && r.getSemester().equalsIgnoreCase(semesterTrimmed)
                            && r.getYearOfStudy().equalsIgnoreCase(yearTrimmed);
                    if (r.getStudentId().equalsIgnoreCase(studentIdTrimmed)) {
                        System.out.println("  Record " + r.getRecordId() + ": StudentID=" + r.getStudentId()
                                + ", Semester=" + r.getSemester() + ", Year=" + r.getYearOfStudy() + " -> " + matches);
                    }
                    return matches;
                })
                .collect(Collectors.toList());

        System.out.println("Filtered records: " + filtered.size());

        if (filtered.isEmpty()) {
            return null;
        }

        PerformanceRecord first = filtered.get(0);

        AcademicReport report = new AcademicReport();
        report.setStudent(student);
        report.setFallbackStudentName(first.getStudentName());
        String program = student != null && student.getMajor() != null && !student.getMajor().isEmpty()
                ? student.getMajor()
                : first.getProgram();
        report.setProgram(program);
        report.setSemester(first.getSemester());
        report.setYearOfStudy(first.getYearOfStudy());
        report.setRecords(filtered);

        int totalCredits = filtered.stream().mapToInt(PerformanceRecord::getCreditHours).sum();
        double totalPoints = filtered.stream()
                .mapToDouble(r -> r.getGradePoint() * r.getCreditHours())
                .sum();
        double cgpa = totalCredits == 0 ? 0.0 : totalPoints / totalCredits;

        report.setTotalCredits(totalCredits);
        report.setCgpa(cgpa);
        report.setRecommendation(generateRecommendation(cgpa));

        return report;
    }

    public PerformanceRecord addRecord(PerformanceRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("record cannot be null");
        }
        if (record.getRecordId() == null || record.getRecordId().isEmpty()) {
            record.setRecordId(generateRecordId());
        }
        records.add(record);
        saveRecords();
        return record;
    }

    public void updateRecord(PerformanceRecord updated) {
        if (updated == null || updated.getRecordId() == null) {
            throw new IllegalArgumentException("recordId is required");
        }
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getRecordId().equals(updated.getRecordId())) {
                records.set(i, updated);
                saveRecords();
                return;
            }
        }
        throw new IllegalArgumentException("Record not found: " + updated.getRecordId());
    }

    public void deleteRecord(String recordId) {
        if (recordId == null) {
            return;
        }
        boolean removed = records.removeIf(r -> recordId.equals(r.getRecordId()));
        if (removed) {
            saveRecords();
        }
    }

    private void saveRecords() {
        List<String> lines = new ArrayList<>();
        lines.add(
                "RecordID,StudentID,StudentName,Program,YearOfStudy,Semester,CourseCode,CourseTitle,CreditHours,Grade,GradePoint");
        for (PerformanceRecord record : records) {
            lines.add(String.join(",",
                    quote(record.getRecordId()),
                    quote(record.getStudentId()),
                    quote(record.getStudentName()),
                    quote(record.getProgram()),
                    quote(record.getYearOfStudy()),
                    quote(record.getSemester()),
                    quote(record.getCourseCode()),
                    quote(record.getCourseTitle()),
                    String.valueOf(record.getCreditHours()),
                    quote(record.getGrade()),
                    String.format(Locale.ROOT, "%.2f", record.getGradePoint())));
        }
        try {
            // Ensure parent directory exists
            if (csvPath.getParent() != null) {
                Files.createDirectories(csvPath.getParent());
            }
            Files.write(csvPath, lines, StandardCharsets.UTF_8);
            System.out.println("Saved " + records.size() + " performance records to: " + csvPath.toAbsolutePath());
        } catch (IOException e) {
            System.err.println(
                    "Failed to save performance records to " + csvPath.toAbsolutePath() + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to save performance records: " + e.getMessage(), e);
        }
    }

    private String quote(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.replace("\"", "\"\"");
        if (normalized.contains(",") || normalized.contains("\"")) {
            return "\"" + normalized + "\"";
        }
        return normalized;
    }

    private String generateRecommendation(double cgpa) {
        if (cgpa >= 3.70) {
            return "Outstanding performance. Consider advanced electives and mentorship roles.";
        } else if (cgpa >= 3.20) {
            return "Strong performance. Maintain study habits and aim for leadership projects.";
        } else if (cgpa >= 2.50) {
            return "Satisfactory standing. Focus on consistent revision to reach Dean's List.";
        } else if (cgpa >= 2.00) {
            return "Below target. Seek advisor guidance and attend tutoring sessions.";
        } else {
            return "At-risk status. Immediate intervention and recovery plan recommended.";
        }
    }

    /**
     * Calculate overall CGPA for a student across all courses/semesters.
     * Uses the same formula as generateReport: Total Grade Points / Total Credit
     * Hours.
     * 
     * @param studentId The student ID
     * @return The calculated CGPA, or -1 if no records found
     */
    public double calculateOverallCgpa(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return -1;
        }

        List<PerformanceRecord> studentRecords = getRecordsByStudent(studentId);
        if (studentRecords.isEmpty()) {
            return -1;
        }

        int totalCredits = studentRecords.stream()
                .mapToInt(PerformanceRecord::getCreditHours)
                .sum();
        double totalPoints = studentRecords.stream()
                .mapToDouble(r -> r.getGradePoint() * r.getCreditHours())
                .sum();

        return totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
    }

    /**
     * Count the number of failed courses for a student.
     * A course is considered failed if grade is "F" or gradePoint is 0.
     * 
     * @param studentId The student ID
     * @return The number of failed courses
     */
    public int countFailedCourses(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return 0;
        }

        List<PerformanceRecord> studentRecords = getRecordsByStudent(studentId);
        return (int) studentRecords.stream()
                .filter(r -> "F".equalsIgnoreCase(r.getGrade()) || r.getGradePoint() == 0.0)
                .count();
    }

    /**
     * Get total credit hours for a student.
     * 
     * @param studentId The student ID
     * @return Total credit hours
     */
    public int getTotalCreditHours(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return 0;
        }

        List<PerformanceRecord> studentRecords = getRecordsByStudent(studentId);
        return studentRecords.stream()
                .mapToInt(PerformanceRecord::getCreditHours)
                .sum();
    }

    public void exportToPdf(AcademicReport report, Path targetPath) throws IOException {
        if (report == null) {
            throw new IllegalArgumentException("Report cannot be null.");
        }
        if (targetPath == null) {
            throw new IllegalArgumentException("Target path cannot be null.");
        }
        SimplePdfWriter.writeReport(targetPath, report);
    }

    private static String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value == null ? "" : value;
        }
        return value.substring(0, max - 3) + "...";
    }

    private static class SimplePdfWriter {

        private static void writeReport(Path target, AcademicReport report) throws IOException {
            Path parent = target.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            byte[] contentBytes = buildContentStream(report);
            ByteArrayBuffer buffer = new ByteArrayBuffer();
            List<Integer> offsets = new ArrayList<>();
            offsets.add(0); // object 0 placeholder

            buffer.write("%PDF-1.4\n");

            offsets.add(buffer.size());
            buffer.write("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

            offsets.add(buffer.size());
            buffer.write("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

            offsets.add(buffer.size());
            buffer.write("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");

            offsets.add(buffer.size());
            buffer.write("4 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
            buffer.write(contentBytes);
            buffer.write("\nendstream\nendobj\n");

            offsets.add(buffer.size());
            buffer.write("5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

            int xrefStart = buffer.size();
            buffer.write("xref\n0 " + offsets.size() + "\n");
            buffer.write("0000000000 65535 f \n");
            for (int i = 1; i < offsets.size(); i++) {
                buffer.write(String.format(Locale.ROOT, "%010d 00000 n \n", offsets.get(i)));
            }
            buffer.write("trailer\n<< /Size " + offsets.size() + " /Root 1 0 R >>\n");
            buffer.write("startxref\n" + xrefStart + "\n%%EOF");

            Files.write(target, buffer.toByteArray());
        }

        private static byte[] buildContentStream(AcademicReport report) {
            PdfCanvasBuilder builder = new PdfCanvasBuilder();

            builder.text(50, 790, 20, "Academic Performance Report");
            builder.line(50, 784, 545, 784);

            builder.text(50, 760, 12, "Student Name: " + report.getDisplayName());
            builder.text(320, 760, 12, "Student ID: " + report.getStudentId());
            builder.text(50, 742, 12, "Programme: " + report.getProgram());
            builder.text(320, 742, 12, "Semester: " + report.getSemester());
            builder.text(320, 726, 12, "Year of Study: " + report.getYearOfStudy());

            builder.line(50, 718, 545, 718);
            drawCourseTable(builder, report);

            double summaryTop = 718 - (report.getRecords().size() + 1) * 24 - 20;
            if (summaryTop < 250) {
                summaryTop = 250;
            }

            builder.text(50, summaryTop, 12,
                    "Total Credit Hours: " + report.getTotalCredits());
            builder.text(320, summaryTop, 12,
                    "Cumulative GPA: " + GPA_FORMAT.format(report.getCgpa()));
            builder.rect(50, summaryTop - 18, 495, 30);

            double recommendationTop = summaryTop - 40;
            builder.text(50, recommendationTop, 12, "Recommendation");
            builder.rect(50, recommendationTop - 8, 495, 60);
            builder.multiLineText(60, recommendationTop - 16, 11,
                    report.getRecommendation(), 90, 14);

            double focusTop = recommendationTop - 80;
            builder.text(50, focusTop, 12, "Suggested Focus Areas");
            List<String> focus = new ArrayList<>();
            for (PerformanceRecord record : report.getRecords()) {
                if (record.getGradePoint() < 3.0) {
                    focus.add(String.format(Locale.ROOT, "%s (%s)",
                            record.getCourseTitle(), record.getGrade()));
                }
            }
            if (focus.isEmpty()) {
                focus.add("Maintain excellence across all registered courses.");
            }
            builder.multiLineBullets(60, focusTop - 14, 11, focus, 88, 14);

            return builder.toBytes();
        }

        private static void drawCourseTable(PdfCanvasBuilder builder, AcademicReport report) {
            double[] columns = { 50, 125, 360, 420, 480, 545 };
            double headerBottom = 692;

            builder.fillRect(50, headerBottom, 495, 24, 0.9f);
            builder.text(columns[0] + 5, headerBottom + 18, 11, "Course Code");
            builder.text(columns[1] + 5, headerBottom + 18, 11, "Course Title");
            builder.text(columns[2] + 5, headerBottom + 18, 11, "Credits");
            builder.text(columns[3] + 5, headerBottom + 18, 11, "Grade");
            builder.text(columns[4] + 5, headerBottom + 18, 11, "Grade Point");
            builder.rect(50, headerBottom, 495, 24);

            double rowTop = headerBottom - 24;
            int index = 0;
            for (PerformanceRecord record : report.getRecords()) {
                double shade = index % 2 == 0 ? 0.96 : 0.90;
                builder.fillRect(50, rowTop, 495, 24, shade);
                builder.text(columns[0] + 5, rowTop + 16, 11, record.getCourseCode());
                builder.text(columns[1] + 5, rowTop + 16, 11,
                        truncate(record.getCourseTitle(), 36));
                builder.text(columns[2] + 15, rowTop + 16, 11,
                        String.valueOf(record.getCreditHours()));
                builder.text(columns[3] + 15, rowTop + 16, 11,
                        record.getGrade());
                builder.text(columns[4] + 15, rowTop + 16, 11,
                        GPA_FORMAT.format(record.getGradePoint()));
                builder.rect(50, rowTop, 495, 24);
                rowTop -= 24;
                index++;
            }
        }

        private static String escape(String value) {
            if (value == null) {
                return "";
            }
            return value.replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)");
        }

        private static class PdfCanvasBuilder {
            private final StringBuilder sb = new StringBuilder();

            PdfCanvasBuilder() {
                sb.append("0 G\n0 g\n1 w\n");
            }

            void text(double x, double y, int fontSize, String text) {
                sb.append("BT\n");
                sb.append(String.format(Locale.ROOT, "/F1 %d Tf\n", fontSize));
                sb.append(String.format(Locale.ROOT, "1 0 0 1 %.2f %.2f Tm\n", x, y));
                sb.append('(').append(escape(text)).append(") Tj\n");
                sb.append("ET\n");
            }

            void line(double x1, double y1, double x2, double y2) {
                sb.append(String.format(Locale.ROOT, "%.2f %.2f m %.2f %.2f l S\n", x1, y1, x2, y2));
            }

            void rect(double x, double y, double width, double height) {
                sb.append(String.format(Locale.ROOT, "%.2f %.2f %.2f %.2f re S\n", x, y, width, height));
            }

            void fillRect(double x, double y, double width, double height, double gray) {
                sb.append(String.format(Locale.ROOT, "%.2f g\n", gray));
                sb.append(String.format(Locale.ROOT, "%.2f %.2f %.2f %.2f re f\n", x, y, width, height));
                sb.append("0 g\n");
            }

            void multiLineText(double x, double y, int fontSize, String text, int maxChars, double lineSpacing) {
                double currentY = y;
                for (String line : wrapText(text, maxChars)) {
                    text(x, currentY, fontSize, line);
                    currentY -= lineSpacing;
                }
            }

            void multiLineBullets(double x, double y, int fontSize, List<String> entries,
                    int maxChars, double lineSpacing) {
                double currentY = y;
                for (String entry : entries) {
                    List<String> wrapped = wrapText(entry, maxChars);
                    if (!wrapped.isEmpty()) {
                        text(x, currentY, fontSize, "- " + wrapped.get(0));
                        currentY -= lineSpacing;
                        for (int i = 1; i < wrapped.size(); i++) {
                            text(x + 12, currentY, fontSize, wrapped.get(i));
                            currentY -= lineSpacing;
                        }
                    }
                }
            }

            byte[] toBytes() {
                return sb.toString().getBytes(StandardCharsets.US_ASCII);
            }

            private List<String> wrapText(String text, int maxChars) {
                List<String> lines = new ArrayList<>();
                if (text == null || text.isEmpty()) {
                    return lines;
                }
                String[] words = text.split("\\s+");
                StringBuilder current = new StringBuilder();
                for (String word : words) {
                    if (current.length() + word.length() + 1 > maxChars) {
                        lines.add(current.toString().trim());
                        current = new StringBuilder();
                    }
                    current.append(word).append(' ');
                }
                if (current.length() > 0) {
                    lines.add(current.toString().trim());
                }
                return lines;
            }
        }
    }

    private static class ByteArrayBuffer {
        private final List<byte[]> chunks = new ArrayList<>();
        private int size;

        void write(String text) {
            byte[] bytes = text.getBytes(StandardCharsets.US_ASCII);
            chunks.add(bytes);
            size += bytes.length;
        }

        void write(byte[] bytes) {
            chunks.add(bytes);
            size += bytes.length;
        }

        int size() {
            return size;
        }

        byte[] toByteArray() {
            byte[] result = new byte[size];
            int pos = 0;
            for (byte[] chunk : chunks) {
                System.arraycopy(chunk, 0, result, pos, chunk.length);
                pos += chunk.length;
            }
            return result;
        }
    }
}
