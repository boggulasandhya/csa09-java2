package edu.simats.persistence.exception;

/**
 * Base unchecked exception for data persistence operations.
 */
public class PersistenceException extends RuntimeException {
    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
