package com.synkup.campus.dto.response;

import com.synkup.campus.model.enums.Designation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Detailed Faculty Profile Response DTO
 * Optimized for frontend display with formatted fields
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacultyProfileResponse {
    private String id;
    
    private String fullName;
    
    private String photoUrl;
    
    private Designation designation;
    
    private String designationDisplay; // Formatted designation text
    
    private String department;
    
    private String specialization;
    
    private String qualifications;
    
    private Integer yearsOfExperience;
    
    private String experienceDisplay; // Formatted like "15 years of teaching experience"
    
    private List<String> certificates;
    
    private String email;
    
    private String phoneNumber;
    
    private LocalDate dateOfBirth;
    
    private String campusId;
    
    private String createdAt;
    
    private String updatedAt;
}

