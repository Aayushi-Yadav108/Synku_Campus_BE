package com.synkup.campus.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class CompanyNameValidator {

    // Allows letters, numbers, spaces, hyphens, apostrophes, dots, and ampersands
    // Common company name patterns: "Apple Inc.", "Johnson & Johnson", "AT&T"
    private static final String NAME_PATTERN = "^[a-zA-Z0-9\\s\\-.'&]{2,100}$";
    private static final Pattern pattern = Pattern.compile(NAME_PATTERN);

    public ValidationResult validate(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            return ValidationResult.invalid("Company Name is required. Please enter a valid company name.");
        }

        String trimmedName = companyName.trim();
        
        if (trimmedName.length() < 2) {
            return ValidationResult.invalid("Company name must be at least 2 characters long.");
        }

        if (trimmedName.length() > 100) {
            return ValidationResult.invalid("Company name must not exceed 100 characters.");
        }

        if (!pattern.matcher(trimmedName).matches()) {
            return ValidationResult.invalid(
                "Company name can only contain letters, numbers, spaces, hyphens, apostrophes, dots, and ampersands. " +
                "Please remove any special characters.");
        }

        return ValidationResult.valid(trimmedName);
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final String normalizedValue;

        private ValidationResult(boolean valid, String message, String normalizedValue) {
            this.valid = valid;
            this.message = message;
            this.normalizedValue = normalizedValue;
        }

        public static ValidationResult valid() {
            return new ValidationResult(true, null, null);
        }

        public static ValidationResult valid(String normalizedValue) {
            return new ValidationResult(true, null, normalizedValue);
        }

        public static ValidationResult invalid(String message) {
            return new ValidationResult(false, message, null);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public String getNormalizedValue() {
            return normalizedValue;
        }
    }
}

