package com.synkup.campus.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class UrlValidator {

    private static final String URL_PATTERN = 
        "^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([/\\w \\.-]*)*/?$";
    
    private static final Pattern pattern = Pattern.compile(URL_PATTERN, Pattern.CASE_INSENSITIVE);

    public ValidationResult validate(String url) {
        if (url == null || url.isEmpty()) {
            return ValidationResult.valid(); // Optional field
        }

        if (!pattern.matcher(url).matches()) {
            return ValidationResult.invalid("Please enter a valid URL starting with http:// or https://");
        }

        return ValidationResult.valid();
    }

    public String normalizeUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return "https://" + url;
        }
        
        return url;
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

