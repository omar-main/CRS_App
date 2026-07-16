package crs.service;

import crs.model.Student;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Service class for student data operations
 * Loads students from CSV file
 */
public class StudentService {
    private static final String STUDENT_CSV_FILE = "student_information (1).csv";
    private Map<String, Student> students;

    public StudentService() {
        this.students = new HashMap<>();
        loadStudents();
    }

    /**
     * Load students from CSV file
     */
    private void loadStudents() {
        Path path = Paths.get(STUDENT_CSV_FILE);
        if (!Files.exists(path)) {
            System.err.println("Student CSV file not found: " + STUDENT_CSV_FILE);
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                // Handle CSV parsing (accounting for commas in values)
                String[] parts = parseCSVLine(line);
                if (parts.length >= 6) {
                    Student student = new Student();
                    student.setStudentId(parts[0].trim());
                    student.setFirstName(parts[1].trim());
                    student.setLastName(parts[2].trim());
                    student.setMajor(parts[3].trim());
                    student.setYear(parts[4].trim());
                    student.setEmail(parts[5].trim());
                    
                    students.put(student.getStudentId(), student);
                }
            }
            System.out.println("Loaded " + students.size() + " students from CSV");
        } catch (IOException e) {
            System.err.println("Error loading students: " + e.getMessage());
        }
    }

    /**
     * Simple CSV line parser (handles basic comma-separated values)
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
     * Get student by ID
     */
    public Student getStudentById(String studentId) {
        return students.get(studentId);
    }

    /**
     * Get all students
     */
    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    /**
     * Search students by name
     */
    public List<Student> searchStudentsByName(String searchTerm) {
        List<Student> results = new ArrayList<>();
        String lowerSearch = searchTerm.toLowerCase();
        for (Student student : students.values()) {
            if (student.getFirstName().toLowerCase().contains(lowerSearch) ||
                student.getLastName().toLowerCase().contains(lowerSearch) ||
                student.getFullName().toLowerCase().contains(lowerSearch)) {
                results.add(student);
            }
        }
        return results;
    }

    /**
     * Check if student exists
     */
    public boolean studentExists(String studentId) {
        return students.containsKey(studentId);
    }

    /**
     * Get total number of students
     */
    public int getTotalStudents() {
        return students.size();
    }
}

