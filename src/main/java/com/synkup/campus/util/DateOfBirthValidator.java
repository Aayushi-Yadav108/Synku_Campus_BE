package com.synkup.campus.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;

@Component
public class DateOfBirthValidator {

    private static final int MIN_AGE = 18; // Minimum age for faculty
    private static final int MAX_AGE = 80; // Maximum reasonable age

    public ValidationResult validate(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            return ValidationResult.invalid("Date of Birth is required");
        }

        LocalDate today = LocalDate.now();
        
        // Check if date is in the future
        if (dateOfBirth.isAfter(today)) {
            return ValidationResult.invalid("Date of birth must be in the past");
        }

        // Calculate age
        Period period = Period.between(dateOfBirth, today);
        int age = period.getYears();

        // Check minimum age
        if (age < MIN_AGE) {
            return ValidationResult.invalid(
                String.format("Faculty member must be at least %d years old. Please enter a valid date of birth.", MIN_AGE));
        }

        // Check maximum age
        if (age > MAX_AGE) {
            return ValidationResult.invalid(
                String.format("Date of birth seems unrealistic. Please verify the date (maximum age: %d years).", MAX_AGE));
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

