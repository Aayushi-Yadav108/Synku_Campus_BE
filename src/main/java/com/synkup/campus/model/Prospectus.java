package com.synkup.campus.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "prospectuses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prospectus {
    @Id
    private String id;
    
    private String campusId; // Reference to Campus
    
    private String courseId; // Reference to Course
    
    @Builder.Default
    private List<String> fileUrls = new ArrayList<>();
    
    private String version;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

