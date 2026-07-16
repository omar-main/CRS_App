package crs.service;

/**
 * Custom exception thrown when attempting to add a duplicate user.
 * Used in UserService.addUser() when username or userId already exists.
 */
public class DuplicateUserException extends Exception {

    private final String duplicateField;
    private final String duplicateValue;

    public DuplicateUserException(String message) {
        super(message);
        this.duplicateField = null;
        this.duplicateValue = null;
    }

    public DuplicateUserException(String field, String value) {
        super("A user with " + field + " '" + value + "' already exists.");
        this.duplicateField = field;
        this.duplicateValue = value;
    }

    public String getDuplicateField() {
        return duplicateField;
    }

    public String getDuplicateValue() {
        return duplicateValue;
    }
}
