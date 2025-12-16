package com.synkup.campus.dto.response;

import com.synkup.campus.model.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Notification Response DTO optimized for frontend display
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private String id;
    
    private String userId;
    
    private String campusId;
    
    private NotificationType type;
    
    private String title;
    
    private String message;
    
    private String userPhotoUrl; // Profile picture of user who triggered notification
    
    private String userName; // Name of user who triggered notification (for display)
    
    private String relatedEntityId; // ID of related entity (post, course, etc.)
    
    private boolean isRead;
    
    private LocalDateTime createdAt;
    
    private String timeAgo; // Formatted time ago (e.g., "4h", "2d", "1w")
    
    private String category; // "new" or "today" or "older"
}

