package com.synkup.campus.model;

import com.synkup.campus.model.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    private String id;
    
    private String userId; // Reference to User (recipient)
    
    private String campusId; // Reference to Campus (optional)
    
    private NotificationType type;
    
    private String title;
    
    private String message;
    
    private String userPhotoUrl; // Profile picture of user who triggered notification
    
    private String relatedEntityId; // ID of related entity (post, course, etc.)
    
    private boolean isRead;
    
    @CreatedDate
    private LocalDateTime createdAt;
}

