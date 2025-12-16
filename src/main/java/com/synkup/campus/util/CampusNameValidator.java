package com.synkup.campus.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class CampusNameValidator {

    // Check for suspicious patterns
    private static final Pattern SUSPICIOUS_PATTERN = Pattern.compile("[<>\"'&]");

    public ValidationResult validate(String campusName) {
        if (campusName == null || campusName.trim().isEmpty()) {
            return ValidationResult.invalid("Campus Name is required. Please enter a valid campus name.");
        }

        if (campusName.length() < 2) {
            return ValidationResult.invalid("Campus Name must be at least 2 characters long.");
        }

        if (campusName.length() > 100) {
            return ValidationResult.invalid("Campus Name must not exceed 100 characters.");
        }

        // Check for special characters
        if (SUSPICIOUS_PATTERN.matcher(campusName).find()) {
            return ValidationResult.invalid("Campus Name contains invalid special characters. Please use only letters, numbers, spaces, hyphens, and apostrophes.");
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

