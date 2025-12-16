package com.synkup.campus.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class ProspectusRequest {
    @NotBlank(message = "Campus selection is required. Please select a campus.")
    private String campusId;

    @NotBlank(message = "Course selection is required. Please select a course.")
    private String courseId;

    @NotNull(message = "At least one file must be uploaded. Please select a file.")
    @Size(min = 1, message = "At least one file must be uploaded. Please select a file.")
    private List<MultipartFile> files;
}

