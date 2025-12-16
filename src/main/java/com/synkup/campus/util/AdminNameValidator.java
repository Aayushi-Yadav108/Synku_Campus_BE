package com.synkup.campus.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class AdminNameValidator {

    // Allows letters, spaces, hyphens, apostrophes, and dots (for titles like Dr., Mr., etc.)
    private static final Pattern VALID_PATTERN = Pattern.compile("^[a-zA-Z\\s\\-\\.']+$");

    public ValidationResult validate(String adminName) {
        if (adminName == null || adminName.trim().isEmpty()) {
            return ValidationResult.invalid("Administrator Name is required. Please provide your full name.");
        }

        if (adminName.length() < 2) {
            return ValidationResult.invalid("Administrator Name must be at least 2 characters long.");
        }

        if (adminName.length() > 100) {
            return ValidationResult.invalid("Administrator Name must not exceed 100 characters.");
        }

        // Check for alphabetic characters only (with allowed punctuation)
        if (!VALID_PATTERN.matcher(adminName).find()) {
            return ValidationResult.invalid("Administrator Name should contain only alphabetic characters, spaces, hyphens, apostrophes, and dots.");
        }

        // Ensure at least one letter exists
        if (!adminName.matches(".*[a-zA-Z].*")) {
            return ValidationResult.invalid("Administrator Name must contain at least one alphabetic character.");
        }

        return ValidationResult.valid();
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public static ValidationResult valid() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult invalid(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }
}

