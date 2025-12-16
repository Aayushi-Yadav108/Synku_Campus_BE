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

@Document(collection = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    @Id
    private String id;
    
    private String userId; // Reference to User
    
    private String campusId; // Reference to Campus
    
    private String courseId; // Reference to Course
    
    private String studentName;
    
    private String photoUrl;
    
    private String batch; // e.g., "2024", "2023-2024"
    
    private String rollNumber;
    
    private String email;
    
    private String phone;
    
    private boolean isPlaced;
    
    private String placementCompanyId; // Reference to Company
    
    private LocalDateTime placementDate;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

