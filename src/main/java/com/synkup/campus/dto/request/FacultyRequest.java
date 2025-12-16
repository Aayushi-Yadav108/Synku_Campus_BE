package com.synkup.campus.dto.request;

import com.synkup.campus.model.enums.Designation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Data
public class FacultyRequest {
    @NotBlank(message = "Full Name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s\\-\\.']+$", message = "Full Name should contain only alphabetic characters, spaces, hyphens, apostrophes, and dots")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format. Please use a valid email address (e.g., name@example.com).")
    private String email;

    @NotNull(message = "Date of Birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private MultipartFile photo; // Optional

    @NotNull(message = "Designation is required")
    private Designation designation;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @Size(max = 100, message = "Specialization must not exceed 100 characters")
    private String specialization;

    @Min(value = 0, message = "Years of experience must be non-negative")
    @Max(value = 50, message = "Years of experience must not exceed 50")
    private Integer yearsOfExperience;

    @Size(max = 500, message = "Qualifications must not exceed 500 characters")
    private String qualifications;

    private List<String> certificates; // Can add multiple certificates

    @Pattern(regexp = "^[+]?[(]?[0-9]{1,4}[)]?[-\\s.]?[(]?[0-9]{1,4}[)]?[-\\s.]?[0-9]{1,9}[-\\s.]?[0-9]{1,9}$|^$", 
             message = "Invalid phone number format. Please include country code if needed.")
    private String phoneNumber;
}

