package com.synkup.campus.util;

import org.springframework.stereotype.Component;

@Component
public class PhoneValidator {

    public ValidationResult validate(String phone) {
        if (phone == null || phone.isEmpty()) {
            return ValidationResult.valid(); // Optional field
        }

        // Remove common separators for validation
        String cleanedPhone = phone.replaceAll("[\\s\\-\\(\\)\\.]", "");
        
        // Check if contains only digits and optional +
        if (!cleanedPhone.matches("^[+]?[0-9]+$")) {
            return ValidationResult.invalid("Phone number should contain only numeric characters and optional country code");
        }

        // Check minimum length (at least 10 digits)
        String digitsOnly = cleanedPhone.replace("+", "");
        if (digitsOnly.length() < 10) {
            return ValidationResult.invalid("Phone number is too short. Please include country code if needed");
        }

        if (digitsOnly.length() > 15) {
            return ValidationResult.invalid("Phone number is too long");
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

