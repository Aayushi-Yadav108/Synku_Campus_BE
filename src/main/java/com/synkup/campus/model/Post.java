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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Document(collection = "posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {
    @Id
    private String id;
    
    private String campusId; // Reference to Campus
    
    private String userId; // Reference to User who created the post
    
    private String userName; // Cached user name
    
    private String userPhotoUrl; // Cached user photo
    
    private String content;
    
    @Builder.Default
    private List<String> imageUrls = new ArrayList<>();
    
    @Builder.Default
    private Set<String> likedBy = new HashSet<>(); // User IDs who liked
    
    @Builder.Default
    private Set<String> reportedBy = new HashSet<>(); // User IDs who reported
    
    private boolean isActive;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

