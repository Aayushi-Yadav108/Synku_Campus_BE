package com.synkup.campus.dto.request;

import com.synkup.campus.model.enums.CampusRank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CampusProfileUpdateRequest {
    @NotBlank(message = "Campus Name is required")
    @Size(min = 2, max = 100, message = "Campus name must be between 2 and 100 characters")
    private String campusName;

    private MultipartFile photo; // Optional - only if updating image

    private CampusRank campusRank;

    @NotBlank(message = "Admin Name is required")
    @Size(min = 2, max = 100, message = "Admin name must be between 2 and 100 characters")
    private String adminName;

    @NotBlank(message = "Admin Email is required")
    @Email(message = "Invalid email format. Please use a valid email address (e.g., name@example.com).")
    private String adminEmail;

    @Pattern(regexp = "^[+]?[(]?[0-9]{1,4}[)]?[-\\s.]?[(]?[0-9]{1,4}[)]?[-\\s.]?[0-9]{1,9}[-\\s.]?[0-9]{1,9}$|^$", 
             message = "Invalid phone number format. Please include country code if needed.")
    private String adminPhone;

    private String adminDepartment;

    private String adminDesignation;

    @Pattern(regexp = "^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([/\\w \\.-]*)*/?$|^$", 
             flags = Pattern.Flag.CASE_INSENSITIVE,
             message = "Please enter a valid URL starting with http:// or https://")
    private String campusWebsiteUrl;

    @Pattern(regexp = "^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([/\\w \\.-]*)*/?$|^$", 
             flags = Pattern.Flag.CASE_INSENSITIVE,
             message = "Please enter a valid URL starting with http:// or https://")
    private String otherWebsiteUrl;

    @Size(max = 2000, message = "About campus must not exceed 2000 characters")
    private String aboutCampus;

    @Size(max = 500, message = "Campus address must not exceed 500 characters")
    private String campusAddress;

    @Size(max = 200, message = "Campus tagline must not exceed 200 characters")
    private String campusTagline;

    @Size(max = 2000, message = "Research information must not exceed 2000 characters")
    private String researchInfo;
}

