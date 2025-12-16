package com.synkup.campus.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourseRequest {
    @NotBlank(message = "Course Name is required")
    @Size(min = 2, max = 10, message = "Course name must be between 2 and 10 characters")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Course name must contain only letters and numbers")
    private String courseName;

    @NotBlank(message = "Full Course Title is required")
    @Size(max = 200, message = "Full course title must not exceed 200 characters")
    private String fullCourseTitle;

    @NotNull(message = "Course Duration is required")
    @Min(value = 1, message = "Course duration must be at least 1 year")
    @Max(value = 6, message = "Course duration must not exceed 6 years")
    private Integer duration;

    @NotNull(message = "Total Available Seats is required")
    @Min(value = 1, message = "Available seats must be at least 1")
    @Max(value = 100, message = "Available seats must not exceed 100")
    private Integer totalSeats;

    @Size(max = 1000, message = "Course description must not exceed 1000 characters")
    private String description;
}

