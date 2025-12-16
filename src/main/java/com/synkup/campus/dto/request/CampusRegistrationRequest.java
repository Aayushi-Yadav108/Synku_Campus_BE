package com.synkup.campus.dto.request;

import com.synkup.campus.model.enums.CampusRank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CampusRegistrationRequest {
    @NotBlank(message = "Campus Name is required. Please enter a valid campus name.")
    @Size(min = 2, max = 100, message = "Campus name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\-']+$", message = "Campus name contains invalid characters")
    private String campusName;

    @NotNull(message = "Campus identification photo is mandatory. Please upload an image.")
    private MultipartFile photo;

    @NotNull(message = "Campus Rank must be selected. Please choose a rank from the dropdown.")
    private CampusRank campusRank;

    @NotBlank(message = "Administrator Name is required. Please provide your full name.")
    @Size(min = 2, max = 100, message = "Admin name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s\\-\\.']+$", message = "Administrator Name should contain only alphabetic characters")
    private String adminName;

    @NotBlank(message = "Valid email address is required for communication.")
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

    @Size(max = 2000, message = "About campus must not exceed 2000 characters")
    private String aboutCampus;

    @Size(max = 500, message = "Campus address must not exceed 500 characters")
    private String campusAddress;
}

