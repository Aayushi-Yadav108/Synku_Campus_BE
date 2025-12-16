package com.synkup.campus.service;

import com.synkup.campus.dto.response.CampusLandingPageResponse;
import com.synkup.campus.dto.response.CarouselItemResponse;
import com.synkup.campus.dto.response.SearchResultResponse;
import com.synkup.campus.model.*;
import com.synkup.campus.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LandingService {

    private final CampusRepository campusRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final AlumniRepository alumniRepository;
    private final ReviewRepository reviewRepository;

    public List<SearchResultResponse> unifiedSearch(String query) {
        List<SearchResultResponse> results = new ArrayList<>();
        
        // Security: Sanitize search query to prevent NoSQL injection
        String sanitizedQuery = com.synkup.campus.util.SecurityUtil.sanitizeForRegex(query);
        
        // Search campuses
        List<Campus> campuses = campusRepository.findByCampusNameContaining(sanitizedQuery);
        results.addAll(campuses.stream()
                .map(campus -> SearchResultResponse.builder()
                        .id(campus.getId())
                        .name(campus.getCampusName())
                        .description(campus.getAboutCampus() != null ? 
                                campus.getAboutCampus().substring(0, Math.min(200, campus.getAboutCampus().length())) : 
                                "")
                        .imageUrl(campus.getPhotoUrl())
                        .type("CAMPUS")
                        .build())
                .collect(Collectors.toList()));
        
        // Search companies
        List<Company> companies = companyRepository.findByCompanyNameContaining(sanitizedQuery);
        results.addAll(companies.stream()
                .map(company -> SearchResultResponse.builder()
                        .id(company.getId())
                        .name(company.getCompanyName())
                        .description("Company that visited campus")
                        .imageUrl(company.getLogoUrl())
                        .type("COMPANY")
                        .campusId(company.getCampusId())
                        .build())
                .collect(Collectors.toList()));
        
        // Institutions are same as campuses in our system
        // We can filter by rank or other criteria if needed
        
        return results;
    }

    public List<CarouselItemResponse> getCampusCarousel(int limit) {
        List<Campus> campuses = campusRepository.findByIsPublicTrue();
        return campuses.stream()
                .limit(limit)
                .map(campus -> CarouselItemResponse.builder()
                        .id(campus.getId())
                        .name(campus.getCampusName())
                        .description(campus.getAboutCampus() != null ? 
                                campus.getAboutCampus().substring(0, Math.min(200, campus.getAboutCampus().length())) : 
                                "")
                        .imageUrl(campus.getPhotoUrl())
                        .type("CAMPUS")
                        .build())
                .collect(Collectors.toList());
    }

    public List<CarouselItemResponse> getCompanyCarousel(int limit) {
        List<Company> companies = companyRepository.findAll();
        return companies.stream()
                .limit(limit)
                .map(company -> CarouselItemResponse.builder()
                        .id(company.getId())
                        .name(company.getCompanyName())
                        .description("Company that visited campus")
                        .imageUrl(company.getLogoUrl())
                        .type("COMPANY")
                        .build())
                .collect(Collectors.toList());
    }

    public List<CarouselItemResponse> getInstitutionCarousel(int limit) {
        // Institutions are campuses with specific rank or criteria
        // For now, we'll return campuses as institutions
        List<Campus> campuses = campusRepository.findByIsPublicTrue();
        return campuses.stream()
                .limit(limit)
                .map(campus -> CarouselItemResponse.builder()
                        .id(campus.getId())
                        .name(campus.getCampusName())
                        .description(campus.getAboutCampus() != null ? 
                                campus.getAboutCampus().substring(0, Math.min(200, campus.getAboutCampus().length())) : 
                                "")
                        .imageUrl(campus.getPhotoUrl())
                        .type("INSTITUTION")
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Get comprehensive campus landing page data
     */
    public CampusLandingPageResponse getCampusLandingPage(String campusId) {
        Campus campus = campusRepository.findById(campusId)
                .orElseThrow(() -> new IllegalArgumentException("Campus not found"));

        // Hero Section
        CampusLandingPageResponse.HeroSection heroSection = CampusLandingPageResponse.HeroSection.builder()
                .campusName(campus.getCampusName())
                .tagline(campus.getCampusTagline() != null ? campus.getCampusTagline() : 
                        "Shaping the Future Through Education and Innovation")
                .backgroundImageUrl(campus.getPhotoUrl())
                .aboutCampus(campus.getAboutCampus())
                .campusAddress(campus.getCampusAddress())
                .build();

        // Campus Insights
        CampusLandingPageResponse.CampusInsights campusInsights = 
                CampusLandingPageResponse.CampusInsights.builder()
                .campusImageUrl(campus.getPhotoUrl())
                .description(campus.getAboutCampus())
                .campusTagline(campus.getCampusTagline())
                .build();

        // Research Section
        CampusLandingPageResponse.ResearchSection researchSection = 
                CampusLandingPageResponse.ResearchSection.builder()
                .researchInfo(campus.getResearchInfo())
                .description(campus.getResearchInfo())
                .build();

        // Success Stories (Placed Students)
        List<Student> placedStudents = studentRepository.findByCampusIdAndIsPlacedTrue(campusId);
        List<CampusLandingPageResponse.SuccessStoryResponse> successStories = placedStudents.stream()
                .limit(10)
                .map(student -> {
                    String companyName = null;
                    if (student.getPlacementCompanyId() != null) {
                        companyName = companyRepository.findById(student.getPlacementCompanyId())
                                .map(Company::getCompanyName)
                                .orElse(null);
                    }
                    return CampusLandingPageResponse.SuccessStoryResponse.builder()
                            .id(student.getId())
                            .studentName(student.getStudentName())
                            .photoUrl(student.getPhotoUrl())
                            .batch(student.getBatch())
                            .company(companyName)
                            .courseName(getCourseName(student.getCourseId()))
                            .build();
                })
                .collect(Collectors.toList());

        // Analytics Dashboard
        List<Student> allStudents = studentRepository.findByCampusId(campusId);
        long totalStudents = allStudents.size();
        long totalPlaced = placedStudents.size();
        double placementPercentage = totalStudents > 0 ? (totalPlaced * 100.0 / totalStudents) : 0.0;

        // Student Demographics (simplified - can be enhanced with actual course level data)
        CampusLandingPageResponse.StudentDemographics demographics = 
                CampusLandingPageResponse.StudentDemographics.builder()
                .undergraduate(0) // Can be calculated from course types
                .postgraduate(0)
                .mPhil(0)
                .phd(0)
                .mTech(0)
                .build();

        // Placement Trends (last 5 years)
        List<CampusLandingPageResponse.YearlyPlacement> yearlyPlacements = calculateYearlyPlacements(allStudents);

        CampusLandingPageResponse.AnalyticsDashboard analyticsDashboard = 
                CampusLandingPageResponse.AnalyticsDashboard.builder()
                .totalStudents(totalStudents)
                .totalPlacedStudents(totalPlaced)
                .placementPercentage(Math.round(placementPercentage * 100.0) / 100.0)
                .totalCompanies(companyRepository.findByCampusId(campusId).size())
                .totalFaculty(facultyRepository.findByCampusId(campusId).size())
                .totalCourses(courseRepository.findByCampusId(campusId).size())
                .studentDemographics(demographics)
                .placementTrends(CampusLandingPageResponse.PlacementTrends.builder()
                        .yearlyData(yearlyPlacements)
                        .sectorBreakdown(new ArrayList<>()) // Can be enhanced
                        .build())
                .build();

        // Courses Offered
        List<Course> courses = courseRepository.findByCampusId(campusId);
        List<CampusLandingPageResponse.CourseCardResponse> coursesOffered = courses.stream()
                .map(course -> CampusLandingPageResponse.CourseCardResponse.builder()
                        .id(course.getId())
                        .courseName(course.getCourseName())
                        .fullCourseTitle(course.getFullCourseTitle())
                        .totalSeats(course.getTotalSeats())
                        .availableSeats(course.getAvailableSeats())
                        .duration(course.getDuration())
                        .build())
                .collect(Collectors.toList());

        // Placement Insights
        Pageable companyPageable = PageRequest.of(0, 9);
        Page<Company> companies = companyRepository.findByCampusIdOrderByVisitedDateDesc(campusId, companyPageable);
        Page<CampusLandingPageResponse.CompanyCardResponse> topCompanies = companies.map(company -> 
                CampusLandingPageResponse.CompanyCardResponse.builder()
                        .id(company.getId())
                        .companyName(company.getCompanyName())
                        .logoUrl(company.getLogoUrl())
                        .build());

        CampusLandingPageResponse.PlacementInsights placementInsights = 
                CampusLandingPageResponse.PlacementInsights.builder()
                .placementPercentage(Math.round(placementPercentage * 100.0) / 100.0)
                .yearlyTrends(yearlyPlacements)
                .sectorBreakdown(new ArrayList<>()) // Can be enhanced
                .topCompanies(topCompanies)
                .build();

        // Faculties
        List<Faculty> faculties = facultyRepository.findByCampusId(campusId);
        List<CampusLandingPageResponse.FacultyCardResponse> facultyCards = faculties.stream()
                .limit(10)
                .map(faculty -> CampusLandingPageResponse.FacultyCardResponse.builder()
                        .id(faculty.getId())
                        .fullName(faculty.getFullName())
                        .photoUrl(faculty.getPhotoUrl())
                        .designation(faculty.getDesignation() != null ? 
                                faculty.getDesignation().name() : null)
                        .department(faculty.getDepartment())
                        .specialization(faculty.getSpecialization())
                        .build())
                .collect(Collectors.toList());

        // Alumni Community
        List<Alumni> alumni = alumniRepository.findByCampusId(campusId);
        List<CampusLandingPageResponse.AlumniCardResponse> alumniCards = alumni.stream()
                .limit(10)
                .map(alum -> CampusLandingPageResponse.AlumniCardResponse.builder()
                        .id(alum.getId())
                        .alumniName(alum.getAlumniName())
                        .photoUrl(alum.getPhotoUrl())
                        .graduationYear(alum.getGraduationYear())
                        .courseName(alum.getCourseName())
                        .currentPosition(alum.getCurrentPosition())
                        .currentCompany(alum.getCurrentCompany())
                        .build())
                .collect(Collectors.toList());

        // Student Testimonials (from Reviews)
        List<Review> reviews = reviewRepository.findByCampusIdAndIsApprovedTrueOrderByCreatedAtDesc(campusId);
        List<CampusLandingPageResponse.TestimonialResponse> testimonials = reviews.stream()
                .limit(5)
                .map(review -> CampusLandingPageResponse.TestimonialResponse.builder()
                        .id(review.getId())
                        .studentName(review.getUserName())
                        .photoUrl(review.getUserPhotoUrl())
                        .testimonial(review.getContent())
                        .batch(null) // Can be enhanced
                        .build())
                .collect(Collectors.toList());

        return CampusLandingPageResponse.builder()
                .heroSection(heroSection)
                .campusInsights(campusInsights)
                .researchSection(researchSection)
                .successStories(successStories)
                .analyticsDashboard(analyticsDashboard)
                .coursesOffered(coursesOffered)
                .placementInsights(placementInsights)
                .faculties(facultyCards)
                .alumni(alumniCards)
                .testimonials(testimonials)
                .build();
    }

    /**
     * Calculate yearly placement statistics
     */
    private List<CampusLandingPageResponse.YearlyPlacement> calculateYearlyPlacements(List<Student> students) {
        Map<String, List<Student>> byBatch = students.stream()
                .filter(Student::isPlaced)
                .collect(Collectors.groupingBy(Student::getBatch));

        List<CampusLandingPageResponse.YearlyPlacement> yearlyPlacements = new ArrayList<>();
        int currentYear = Year.now().getValue();
        
        for (int i = 0; i < 5; i++) {
            String year = String.valueOf(currentYear - i);
            long placedCount = byBatch.getOrDefault(year, new ArrayList<>()).size();
            long totalInBatch = students.stream()
                    .filter(s -> year.equals(s.getBatch()))
                    .count();
            
            yearlyPlacements.add(CampusLandingPageResponse.YearlyPlacement.builder()
                    .year(year)
                    .placedCount(placedCount)
                    .totalStudents(totalInBatch)
                    .build());
        }
        
        return yearlyPlacements;
    }

    /**
     * Get course name by ID
     */
    private String getCourseName(String courseId) {
        if (courseId == null) {
            return null;
        }
        return courseRepository.findById(courseId)
                .map(Course::getCourseName)
                .orElse(null);
    }

    // Individual section methods for paginated endpoints

    public CampusLandingPageResponse.HeroSection getHeroSection(String campusId) {
        Campus campus = campusRepository.findById(campusId)
                .orElseThrow(() -> new IllegalArgumentException("Campus not found"));
        return CampusLandingPageResponse.HeroSection.builder()
                .campusName(campus.getCampusName())
                .tagline(campus.getCampusTagline() != null ? campus.getCampusTagline() : 
                        "Shaping the Future Through Education and Innovation")
                .backgroundImageUrl(campus.getPhotoUrl())
                .aboutCampus(campus.getAboutCampus())
                .campusAddress(campus.getCampusAddress())
                .build();
    }

    public CampusLandingPageResponse.CampusInsights getCampusInsights(String campusId) {
        Campus campus = campusRepository.findById(campusId)
                .orElseThrow(() -> new IllegalArgumentException("Campus not found"));
        return CampusLandingPageResponse.CampusInsights.builder()
                .campusImageUrl(campus.getPhotoUrl())
                .description(campus.getAboutCampus())
                .campusTagline(campus.getCampusTagline())
                .build();
    }

    public CampusLandingPageResponse.ResearchSection getResearchSection(String campusId) {
        Campus campus = campusRepository.findById(campusId)
                .orElseThrow(() -> new IllegalArgumentException("Campus not found"));
        return CampusLandingPageResponse.ResearchSection.builder()
                .researchInfo(campus.getResearchInfo())
                .description(campus.getResearchInfo())
                .build();
    }

    public Page<CampusLandingPageResponse.RisingStarResponse> getRisingStars(String campusId, Pageable pageable) {
        Page<Student> students = studentRepository.findByCampusIdAndIsPlacedFalse(campusId, pageable);
        List<CampusLandingPageResponse.RisingStarResponse> risingStars = students.getContent().stream()
                .map(student -> CampusLandingPageResponse.RisingStarResponse.builder()
                        .id(student.getId())
                        .studentName(student.getStudentName())
                        .photoUrl(student.getPhotoUrl())
                        .batch(student.getBatch())
                        .courseName(getCourseName(student.getCourseId()))
                        .build())
                .collect(Collectors.toList());
        return new PageImpl<>(risingStars, pageable, students.getTotalElements());
    }

    public Page<CampusLandingPageResponse.SuccessStoryResponse> getSuccessStories(String campusId, Pageable pageable) {
        Page<Student> placedStudents = studentRepository.findByCampusIdAndIsPlacedTrue(campusId, pageable);
        List<CampusLandingPageResponse.SuccessStoryResponse> stories = placedStudents.getContent().stream()
                .map(student -> {
                    String companyName = null;
                    if (student.getPlacementCompanyId() != null) {
                        companyName = companyRepository.findById(student.getPlacementCompanyId())
                                .map(Company::getCompanyName)
                                .orElse(null);
                    }
                    return CampusLandingPageResponse.SuccessStoryResponse.builder()
                            .id(student.getId())
                            .studentName(student.getStudentName())
                            .photoUrl(student.getPhotoUrl())
                            .batch(student.getBatch())
                            .company(companyName)
                            .courseName(getCourseName(student.getCourseId()))
                            .build();
                })
                .collect(Collectors.toList());
        return new PageImpl<>(stories, pageable, placedStudents.getTotalElements());
    }

    public CampusLandingPageResponse.AnalyticsDashboard getAnalyticsDashboard(String campusId) {
        List<Student> allStudents = studentRepository.findByCampusId(campusId);
        List<Student> placedStudents = studentRepository.findByCampusIdAndIsPlacedTrue(campusId);
        long totalStudents = allStudents.size();
        long totalPlaced = placedStudents.size();
        double placementPercentage = totalStudents > 0 ? (totalPlaced * 100.0 / totalStudents) : 0.0;

        CampusLandingPageResponse.StudentDemographics demographics = 
                CampusLandingPageResponse.StudentDemographics.builder()
                .undergraduate(0)
                .postgraduate(0)
                .mPhil(0)
                .phd(0)
                .mTech(0)
                .build();

        List<CampusLandingPageResponse.YearlyPlacement> yearlyPlacements = calculateYearlyPlacements(allStudents);

        return CampusLandingPageResponse.AnalyticsDashboard.builder()
                .totalStudents(totalStudents)
                .totalPlacedStudents(totalPlaced)
                .placementPercentage(Math.round(placementPercentage * 100.0) / 100.0)
                .totalCompanies(companyRepository.findByCampusId(campusId).size())
                .totalFaculty(facultyRepository.findByCampusId(campusId).size())
                .totalCourses(courseRepository.findByCampusId(campusId).size())
                .studentDemographics(demographics)
                .placementTrends(CampusLandingPageResponse.PlacementTrends.builder()
                        .yearlyData(yearlyPlacements)
                        .sectorBreakdown(new ArrayList<>())
                        .build())
                .build();
    }

    public Page<CampusLandingPageResponse.CourseCardResponse> getCourses(String campusId, Pageable pageable) {
        Page<Course> courses = courseRepository.findByCampusId(campusId, pageable);
        List<CampusLandingPageResponse.CourseCardResponse> courseCards = courses.getContent().stream()
                .map(course -> CampusLandingPageResponse.CourseCardResponse.builder()
                        .id(course.getId())
                        .courseName(course.getCourseName())
                        .fullCourseTitle(course.getFullCourseTitle())
                        .totalSeats(course.getTotalSeats())
                        .availableSeats(course.getAvailableSeats())
                        .duration(course.getDuration())
                        .build())
                .collect(Collectors.toList());
        return new PageImpl<>(courseCards, pageable, courses.getTotalElements());
    }

    public CampusLandingPageResponse.PlacementInsights getPlacementInsights(String campusId, Pageable pageable) {
        List<Student> allStudents = studentRepository.findByCampusId(campusId);
        List<Student> placedStudents = studentRepository.findByCampusIdAndIsPlacedTrue(campusId);
        long totalStudents = allStudents.size();
        long totalPlaced = placedStudents.size();
        double placementPercentage = totalStudents > 0 ? (totalPlaced * 100.0 / totalStudents) : 0.0;

        List<CampusLandingPageResponse.YearlyPlacement> yearlyPlacements = calculateYearlyPlacements(allStudents);

        Page<Company> companies = companyRepository.findByCampusIdOrderByVisitedDateDesc(campusId, pageable);
        Page<CampusLandingPageResponse.CompanyCardResponse> companyCards = companies.map(company -> 
                CampusLandingPageResponse.CompanyCardResponse.builder()
                        .id(company.getId())
                        .companyName(company.getCompanyName())
                        .logoUrl(company.getLogoUrl())
                        .build());

        return CampusLandingPageResponse.PlacementInsights.builder()
                .placementPercentage(Math.round(placementPercentage * 100.0) / 100.0)
                .yearlyTrends(yearlyPlacements)
                .sectorBreakdown(new ArrayList<>())
                .topCompanies(companyCards)
                .build();
    }

    public Page<CampusLandingPageResponse.FacultyCardResponse> getFaculties(String campusId, Pageable pageable) {
        Page<Faculty> faculties = facultyRepository.findByCampusId(campusId, pageable);
        List<CampusLandingPageResponse.FacultyCardResponse> facultyCards = faculties.getContent().stream()
                .map(faculty -> CampusLandingPageResponse.FacultyCardResponse.builder()
                        .id(faculty.getId())
                        .fullName(faculty.getFullName())
                        .photoUrl(faculty.getPhotoUrl())
                        .designation(faculty.getDesignation() != null ? 
                                faculty.getDesignation().name() : null)
                        .department(faculty.getDepartment())
                        .specialization(faculty.getSpecialization())
                        .build())
                .collect(Collectors.toList());
        return new PageImpl<>(facultyCards, pageable, faculties.getTotalElements());
    }

    public Page<CampusLandingPageResponse.AlumniCardResponse> getAlumni(String campusId, Pageable pageable) {
        Page<Alumni> alumni = alumniRepository.findByCampusIdOrderByGraduationYearDesc(campusId, pageable);
        List<CampusLandingPageResponse.AlumniCardResponse> alumniCards = alumni.getContent().stream()
                .map(alum -> CampusLandingPageResponse.AlumniCardResponse.builder()
                        .id(alum.getId())
                        .alumniName(alum.getAlumniName())
                        .photoUrl(alum.getPhotoUrl())
                        .graduationYear(alum.getGraduationYear())
                        .courseName(alum.getCourseName())
                        .currentPosition(alum.getCurrentPosition())
                        .currentCompany(alum.getCurrentCompany())
                        .build())
                .collect(Collectors.toList());
        return new PageImpl<>(alumniCards, pageable, alumni.getTotalElements());
    }

    public Page<CampusLandingPageResponse.TestimonialResponse> getTestimonials(String campusId, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByCampusIdAndIsApprovedTrueOrderByCreatedAtDesc(campusId, pageable);
        List<CampusLandingPageResponse.TestimonialResponse> testimonials = reviews.getContent().stream()
                .map(review -> CampusLandingPageResponse.TestimonialResponse.builder()
                        .id(review.getId())
                        .studentName(review.getUserName())
                        .photoUrl(review.getUserPhotoUrl())
                        .testimonial(review.getContent())
                        .batch(null)
                        .build())
                .collect(Collectors.toList());
        return new PageImpl<>(testimonials, pageable, reviews.getTotalElements());
    }

    public CampusLandingPageResponse.ContactInfo getContactInfo(String campusId) {
        Campus campus = campusRepository.findById(campusId)
                .orElseThrow(() -> new IllegalArgumentException("Campus not found"));
        return CampusLandingPageResponse.ContactInfo.builder()
                .email(campus.getAdminEmail())
                .phone(campus.getAdminPhone())
                .address(campus.getCampusAddress())
                .campusName(campus.getCampusName())
                .build();
    }
}

