package com.synkup.campus.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private long totalStudents;
    private long totalPlacedStudents;
    private long totalCompanies;
    private long totalFaculty;
    private long totalCourses;
    private long totalPosts;
    private long unreadNotifications;
    private List<String> availableBatches;
}

