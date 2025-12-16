package com.synkup.campus.util;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class DocumentValidator {

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB
    private static final String[] ALLOWED_TYPES = {
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document", // DOCX
        "image/jpeg",
        "image/jpg",
        "image/png" // Also allow PNG for scanned documents
    };

    public ValidationResult validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ValidationResult.invalid("File is required. Please select a file to upload.");
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null) {
            return ValidationResult.invalid("Invalid file type. Please upload PDF, DOCX, or JPG files only.");
        }

        boolean isValidType = false;
        for (String allowedType : ALLOWED_TYPES) {
            if (contentType.equals(allowedType)) {
                isValidType = true;
                break;
            }
        }

        if (!isValidType) {
            return ValidationResult.invalid(
                "Invalid file format. Please upload PDF, DOCX, JPG, or PNG files only. " +
                "Detected type: " + contentType);
        }

        // Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            return ValidationResult.invalid(
                String.format("File size exceeds 50MB limit. Please choose a smaller file. " +
                    "Current size: %.2f MB", file.getSize() / (1024.0 * 1024.0)));
        }

        // Validate file name
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            return ValidationResult.invalid("File name is required.");
        }

        // Check for potentially dangerous file names
        if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            return ValidationResult.invalid("Invalid file name. Please use a valid file name without special path characters.");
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

