package com.synkup.campus.util;

import java.util.regex.Pattern;

/**
 * Security utility for input sanitization and validation.
 * Prevents NoSQL injection and other security vulnerabilities.
 */
public class SecurityUtil {

    // Pattern to detect MongoDB injection attempts
    private static final Pattern MONGO_INJECTION_PATTERN = Pattern.compile(
        "[$]|\\[|\\]|\\{|\\}|\\$ne|\\$gt|\\$lt|\\$gte|\\$lte|\\$in|\\$nin|\\$regex|\\$where"
    );

    // Pattern to detect path traversal attempts
    private static final Pattern PATH_TRAVERSAL_PATTERN = Pattern.compile("\\.\\.|~|/");

    /**
     * Sanitizes input for MongoDB regex queries to prevent NoSQL injection.
     * Escapes special regex characters that could be used for injection.
     * 
     * @param input User input string
     * @return Sanitized string safe for MongoDB regex queries
     */
    public static String sanitizeForRegex(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        // Check for MongoDB injection patterns
        if (MONGO_INJECTION_PATTERN.matcher(input).find()) {
            throw new IllegalArgumentException("Invalid characters detected in input");
        }

        // Escape special regex characters
        return Pattern.quote(input);
    }

    /**
     * Validates and sanitizes string input to prevent injection attacks.
     * 
     * @param input User input string
     * @return Sanitized string
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }

        // Remove null bytes
        input = input.replace("\0", "");

        // Trim whitespace
        input = input.trim();

        return input;
    }

    /**
     * Validates file path to prevent path traversal attacks.
     * 
     * @param path File path to validate
     * @return true if path is safe, false otherwise
     */
    public static boolean isValidPath(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }

        // Check for path traversal patterns
        return !PATH_TRAVERSAL_PATTERN.matcher(path).find();
    }

    /**
     * Validates user ID format to prevent header manipulation.
     * 
     * @param userId User ID from header
     * @return true if valid format, false otherwise
     */
    public static boolean isValidUserId(String userId) {
        if (userId == null || userId.isEmpty()) {
            return false;
        }

        // User ID should be alphanumeric, UUID, or similar format
        // Adjust pattern based on your user ID format
        return userId.matches("^[a-zA-Z0-9_-]+$") && userId.length() <= 100;
    }
}

