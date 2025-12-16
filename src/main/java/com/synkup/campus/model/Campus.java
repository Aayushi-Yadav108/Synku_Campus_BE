package com.synkup.campus.model;

import com.synkup.campus.model.enums.CampusRank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "campuses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Campus {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String campusId;
    
    @Indexed(unique = true)
    private String userId; // Reference to User
    
    private String campusName;
    
    private String photoUrl;
    
    private CampusRank campusRank;
    
    // Admin Information
    private String adminName;
    
    private String adminEmail;
    
    private String adminPhone;
    
    private String adminDepartment;
    
    private String adminDesignation;
    
    // Campus Details
    private String campusWebsiteUrl;
    
    private String otherWebsiteUrl;
    
    private String aboutCampus;
    
    private String campusAddress;
    
    private String campusTagline;
    
    private String researchInfo;
    
    // Visibility Settings
    private boolean isPublic;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

