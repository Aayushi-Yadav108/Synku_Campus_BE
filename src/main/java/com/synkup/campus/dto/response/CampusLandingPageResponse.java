package com.synkup.campus.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Comprehensive Campus Landing Page Response
 * Contains all sections for public-facing campus page
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampusLandingPageResponse {
    // Hero Section
    private HeroSection heroSection;
    
    // Campus Insights
    private CampusInsights campusInsights;
    
    // Research Section
    private ResearchSection researchSection;
    
    // Success Stories
    private List<SuccessStoryResponse> successStories;
    
    // Analytics Dashboard
    private AnalyticsDashboard analyticsDashboard;
    
    // Courses Offered
    private List<CourseCardResponse> coursesOffered;
    
    // Placement Insights
    private PlacementInsights placementInsights;
    
    // Faculties
    private List<FacultyCardResponse> faculties;
    
    // Alumni Community
    private List<AlumniCardResponse> alumni;
    
    // Student Testimonials
    private List<TestimonialResponse> testimonials;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeroSection {
        private String campusName;
        private String tagline; // "Shaping the Future Through Education and Innovation"
        private String backgroundImageUrl;
        private String aboutCampus;
        private String campusAddress;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CampusInsights {
        private String campusImageUrl;
        private String description;
        private String campusTagline;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResearchSection {
        private String researchInfo;
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalyticsDashboard {
        private long totalStudents;
        private long totalPlacedStudents;
        private double placementPercentage;
        private long totalCompanies;
        private long totalFaculty;
        private long totalCourses;
        private StudentDemographics studentDemographics;
        private PlacementTrends placementTrends;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentDemographics {
        private long undergraduate;
        private long postgraduate;
        private long mPhil;
        private long phd;
        private long mTech;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlacementTrends {
        private List<YearlyPlacement> yearlyData;
        private List<SectorPlacement> sectorBreakdown;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class YearlyPlacement {
        private String year;
        private long placedCount;
        private long totalStudents;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SectorPlacement {
        private String sector;
        private long count;
        private double percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlacementInsights {
        private double placementPercentage;
        private List<YearlyPlacement> yearlyTrends;
        private List<SectorPlacement> sectorBreakdown;
        private Page<CompanyCardResponse> topCompanies; // Changed to Page for pagination
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CourseCardResponse {
        private String id;
        private String courseName;
        private String fullCourseTitle;
        private Integer totalSeats;
        private Integer availableSeats;
        private Integer duration;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FacultyCardResponse {
        private String id;
        private String fullName;
        private String photoUrl;
        private String designation;
        private String department;
        private String specialization;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlumniCardResponse {
        private String id;
        private String alumniName;
        private String photoUrl;
        private String graduationYear;
        private String courseName;
        private String currentPosition;
        private String currentCompany;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SuccessStoryResponse {
        private String id;
        private String studentName;
        private String photoUrl;
        private String batch;
        private String company;
        private String courseName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyCardResponse {
        private String id;
        private String companyName;
        private String logoUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestimonialResponse {
        private String id;
        private String studentName;
        private String photoUrl;
        private String testimonial;
        private String batch;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RisingStarResponse {
        private String id;
        private String studentName;
        private String photoUrl;
        private String batch;
        private String courseName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContactInfo {
        private String email;
        private String phone;
        private String address;
        private String campusName;
    }
}

