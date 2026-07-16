package crs.service;

import crs.model.Course;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Service class for course data operations
 * Loads courses from CSV file
 */
public class CourseService {
    private static final String COURSE_CSV_FILE = "course_information-APU-LP-0650.csv";
    private Map<String, Course> courses;

    public CourseService() {
        this.courses = new HashMap<>();
        loadCourses();
    }

    /**
     * Load courses from CSV file
     */
    private void loadCourses() {
        Path path = Paths.get(COURSE_CSV_FILE);
        if (!Files.exists(path)) {
            System.err.println("Course CSV file not found: " + COURSE_CSV_FILE);
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                // Handle CSV parsing
                String[] parts = parseCSVLine(line);
                if (parts.length >= 6) {
                    try {
                        Course course = new Course();
                        course.setCourseId(parts[0].trim());
                        course.setCourseName(parts[1].trim());
                        course.setCredits(Integer.parseInt(parts[2].trim()));
                        course.setSemester(parts[3].trim());
                        course.setInstructor(parts[4].trim());
                        course.setCapacity(Integer.parseInt(parts[5].trim()));
                        
                        courses.put(course.getCourseId(), course);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing course data: " + line);
                    }
                }
            }
            System.out.println("Loaded " + courses.size() + " courses from CSV");
        } catch (IOException e) {
            System.err.println("Error loading courses: " + e.getMessage());
        }
    }

    /**
     * Simple CSV line parser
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
     * Get course by ID
     */
    public Course getCourseById(String courseId) {
        return courses.get(courseId);
    }

    /**
     * Get all courses
     */
    public List<Course> getAllCourses() {
        return new ArrayList<>(courses.values());
    }

    /**
     * Search courses by name
     */
    public List<Course> searchCoursesByName(String searchTerm) {
        List<Course> results = new ArrayList<>();
        String lowerSearch = searchTerm.toLowerCase();
        for (Course course : courses.values()) {
            if (course.getCourseName().toLowerCase().contains(lowerSearch) ||
                course.getCourseId().toLowerCase().contains(lowerSearch)) {
                results.add(course);
            }
        }
        return results;
    }

    /**
     * Get courses by semester
     */
    public List<Course> getCoursesBySemester(String semester) {
        List<Course> results = new ArrayList<>();
        for (Course course : courses.values()) {
            if (course.getSemester().equalsIgnoreCase(semester)) {
                results.add(course);
            }
        }
        return results;
    }

    /**
     * Check if course exists
     */
    public boolean courseExists(String courseId) {
        return courses.containsKey(courseId);
    }

    /**
     * Get total number of courses
     */
    public int getTotalCourses() {
        return courses.size();
    }
}

