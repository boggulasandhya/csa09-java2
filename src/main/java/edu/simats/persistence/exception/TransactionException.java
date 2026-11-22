package edu.simats.persistence.exception;

/**
 * Thrown when an ACID transaction encounters a fatal error and triggers rollback.
 */
public class TransactionException extends PersistenceException {
    public TransactionException(String message) {
        super(message);
    }

    public TransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
