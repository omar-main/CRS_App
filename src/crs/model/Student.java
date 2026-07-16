package crs.model;

/**
 * Student model class.
 * Extends AbstractUser for shared user functionality.
 */
public class Student extends AbstractUser {
    private String studentId;
    private String firstName;
    private String lastName;
    private String major;
    private String year;
    // email is inherited from AbstractUser

    public Student() {
    }

    public Student(String studentId, String firstName, String lastName,
            String major, String year, String email) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.major = major;
        this.year = year;
        this.email = email; // from AbstractUser
    }

    // Implementation of abstract methods from AbstractUser
    @Override
    public String getId() {
        return studentId;
    }

    @Override
    public String getDisplayName() {
        return getFullName();
    }

    // Getters and Setters
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }
}
