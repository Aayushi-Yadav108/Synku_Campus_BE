package com.synkup.campus.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SearchRequest {
    @NotBlank(message = "Search query is required")
    @Size(min = 2, message = "Search query must be at least 2 characters")
    private String query;
}

