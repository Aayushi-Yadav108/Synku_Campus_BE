package com.synkup.campus.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CompanyRequest {
    @NotBlank(message = "Company Name is required")
    @Size(min = 2, max = 100, message = "Company name must be between 2 and 100 characters")
    private String companyName;

    private MultipartFile logo; // Optional - PNG, JPEG, or SVG format
}

