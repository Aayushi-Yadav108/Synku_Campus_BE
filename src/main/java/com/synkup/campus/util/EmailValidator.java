package com.synkup.campus.util;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class EmailValidator {

    private static final String EMAIL_PATTERN = 
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    
    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);
    
    // Disposable email domains (can be expanded)
    private static final Set<String> DISPOSABLE_DOMAINS = new HashSet<>(Arrays.asList(
        "tempmail.com", "guerrillamail.com", "mailinator.com", "10minutemail.com"
    ));

    public boolean isValid(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }

        if (!pattern.matcher(email).matches()) {
            return false;
        }

        String domain = email.substring(email.indexOf("@") + 1).toLowerCase();
        return !DISPOSABLE_DOMAINS.contains(domain);
    }

    public ValidationResult validate(String email) {
        if (email == null || email.isEmpty()) {
            return ValidationResult.invalid("Email is required");
        }

        if (!pattern.matcher(email).matches()) {
            return ValidationResult.invalid("Invalid email format. Please use a valid email address (e.g., name@example.com)");
        }

        String domain = email.substring(email.indexOf("@") + 1).toLowerCase();
        if (DISPOSABLE_DOMAINS.contains(domain)) {
            return ValidationResult.invalid("Disposable email domains are not allowed");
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

