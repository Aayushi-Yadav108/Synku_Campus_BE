package com.synkup.campus.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarouselItemResponse {
    private String id;
    private String name;
    private String description;
    private String imageUrl;
    private String type; // "CAMPUS", "COMPANY", "INSTITUTION"
}

