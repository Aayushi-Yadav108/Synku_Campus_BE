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

@Document(collection = "alumni")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alumni {
    @Id
    private String id;
    
    private String campusId; // Reference to Campus
    
    private String studentId; // Reference to Student (if exists)
    
    private String alumniName;
    
    private String photoUrl;
    
    private String graduationYear; // e.g., "2024"
    
    private String courseName; // Course they graduated from
    
    private String currentPosition;
    
    private String currentCompany;
    
    private String achievements; // Brief achievements/description
    
    private String email;
    
    private String linkedInUrl;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

