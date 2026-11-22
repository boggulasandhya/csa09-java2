package edu.simats.persistence.exception;

/**
 * Thrown when data fails business logic or schema validation.
 */
public class ValidationException extends PersistenceException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
