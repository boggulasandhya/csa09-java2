package edu.simats.persistence.util;

import edu.simats.persistence.exception.ValidationException;
import edu.simats.persistence.model.BusPass;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Enterprise validation utility implementing defensive programming principles.
 */
public final class ValidationUtils {

    private static final Pattern PASS_ID_PATTERN = Pattern.compile("^[P][0-9]{4,10}$", Pattern.CASE_INSENSITIVE);
    private static final Pattern REG_NO_PATTERN = Pattern.compile("^[A-Z0-9]{6,20}$", Pattern.CASE_INSENSITIVE);

    private ValidationUtils() {
    }

    /**
     * Validates a BusPass domain entity against business rules.
     */
    public static void validateBusPass(BusPass pass) throws ValidationException {
        if (pass == null) {
            throw new ValidationException("BusPass entity cannot be null");
        }
        if (pass.getPassId() == null || !PASS_ID_PATTERN.matcher(pass.getPassId().trim()).matches()) {
            throw new ValidationException("Invalid pass ID format: " + pass.getPassId() + " (expected e.g. P1001)");
        }
        if (pass.getRegisterNumber() == null || !REG_NO_PATTERN.matcher(pass.getRegisterNumber().trim()).matches()) {
            throw new ValidationException("Invalid register number format: " + pass.getRegisterNumber());
        }
        if (pass.getStudentName() == null || pass.getStudentName().trim().isEmpty()) {
            throw new ValidationException("Student name cannot be empty");
        }
        if (pass.getRouteNumber() <= 0) {
            throw new ValidationException("Route number must be positive: " + pass.getRouteNumber());
        }
        if (pass.getBoardingStop() == null || pass.getBoardingStop().trim().isEmpty()) {
            throw new ValidationException("Boarding stop cannot be empty");
        }
        if (pass.getValidityDate() == null) {
            throw new ValidationException("Validity date is required");
        }
        if (pass.getAmountPaid() < 0.0) {
            throw new ValidationException("Amount paid cannot be negative: " + pass.getAmountPaid());
        }
    }

    /**
     * Validates raw line parts from a delimited text file.
     * Returns true if valid, false if corrupt.
     */
    public static boolean isValidRawRecord(String[] parts) {
        if (parts == null || parts.length != 7) {
            return false;
        }
        try {
            if (parts[0].trim().isEmpty() || parts[1].trim().isEmpty() || parts[2].trim().isEmpty()) {
                return false;
            }
            int route = Integer.parseInt(parts[3].trim());
            if (route <= 0) return false;

            LocalDate.parse(parts[5].trim());
            double amount = Double.parseDouble(parts[6].trim());
            return amount >= 0.0;
        } catch (NumberFormatException | DateTimeParseException e) {
            return false;
        }
    }
}
