package com.synkup.campus.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Utility for extracting and validating request headers.
 * Includes security validation to prevent header manipulation attacks.
 */
public class RequestUtil {

    public static String getUserIdFromHeader() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest();
        String userId = request.getHeader("X-User-Id");
        if (userId == null || userId.isEmpty()) {
            throw new IllegalStateException("User ID not found in request headers. Please ensure authentication is done via SYNKUP_CAMPUS_AUTH service.");
        }
        
        // Security: Validate user ID format to prevent header manipulation
        if (!SecurityUtil.isValidUserId(userId)) {
            throw new IllegalStateException("Invalid user ID format. Please ensure authentication is done via SYNKUP_CAMPUS_AUTH service.");
        }
        
        return SecurityUtil.sanitizeInput(userId);
    }
}

