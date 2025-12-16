package com.synkup.campus.model;

import com.synkup.campus.model.enums.Designation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "faculties")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Faculty {
    @Id
    private String id;
    
    private String campusId; // Reference to Campus
    
    @Indexed(unique = true)
    private String email;
    
    private String fullName;
    
    private LocalDate dateOfBirth;
    
    private String photoUrl;
    
    private Designation designation;
    
    private String department;
    
    private String specialization;
    
    private Integer yearsOfExperience;
    
    private String qualifications;
    
    @Builder.Default
    private List<String> certificates = new ArrayList<>();
    
    private String phoneNumber;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

