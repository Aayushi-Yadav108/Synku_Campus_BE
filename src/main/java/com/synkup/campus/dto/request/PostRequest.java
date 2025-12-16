package com.synkup.campus.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class PostRequest {
    @Size(max = 5000, message = "Post content must not exceed 5000 characters")
    private String content;

    private List<MultipartFile> images;
}

