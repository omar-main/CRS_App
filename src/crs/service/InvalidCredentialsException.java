package crs.service;

/**
 * Custom exception thrown when user authentication fails.
 * Used in UserService.authenticate() for invalid username/password.
 */
public class InvalidCredentialsException extends Exception {

    public InvalidCredentialsException() {
        super("Invalid username or password.");
    }

    public InvalidCredentialsException(String message) {
        super(message);
    }

    public InvalidCredentialsException(String username, String reason) {
        super("Authentication failed for user '" + username + "': " + reason);
    }
}
