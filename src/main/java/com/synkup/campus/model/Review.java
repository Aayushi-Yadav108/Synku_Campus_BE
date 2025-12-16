package com.synkup.campus.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {
    @Id
    private String id;
    
    private String campusId; // Reference to Campus
    
    private String userId; // Reference to User (reviewer)
    
    private String userName; // Cached user name
    
    private String userPhotoUrl; // Cached user photo
    
    private String title;
    
    private String content;
    
    private Integer rating; // 1-5
    
    private boolean isApproved;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

