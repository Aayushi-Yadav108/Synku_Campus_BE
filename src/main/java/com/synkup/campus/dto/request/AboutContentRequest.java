package com.synkup.campus.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AboutContentRequest {
    @NotBlank(message = "Content is required")
    private String content;
}

