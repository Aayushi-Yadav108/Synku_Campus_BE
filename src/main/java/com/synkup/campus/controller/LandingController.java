package com.synkup.campus.controller;

import com.synkup.campus.dto.request.AboutContentRequest;
import com.synkup.campus.dto.request.SearchRequest;
import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.dto.response.CarouselItemResponse;
import com.synkup.campus.dto.response.SearchResultResponse;
import com.synkup.campus.model.AboutContent;
import com.synkup.campus.model.Campus;
import com.synkup.campus.model.Review;
import com.synkup.campus.service.AboutContentService;
import com.synkup.campus.service.CampusService;
import com.synkup.campus.service.LandingService;
import com.synkup.campus.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public landing page endpoints. No auth needed.
 * Search, carousels, reviews, and full campus landing page data.
 */
@RestController
@RequestMapping("/public/landing")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Landing", description = "Public landing page data APIs (no authentication required)")
public class LandingController {

    private final CampusService campusService;
    private final ReviewService reviewService;
    private final LandingService landingService;
    private final AboutContentService aboutContentService;

    /**
     * Searches across campuses, companies, and institutions. 
     * Need at least 2 characters in the query.
     * 
     * @param request search query
     * @return search results
     */
    @Operation(
        summary = "Unified search",
        description = "Searches across campuses, companies, and institutions. " +
                     "Minimum 2 characters required. Returns results with entity type, name, description, and image."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Search completed successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Query too short (minimum 2 characters)"
        )
    })
    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<SearchResultResponse>>> search(@Valid @RequestBody SearchRequest request) {
        log.debug("Received search request. Query: {}", request.getQuery());
        if (request.getQuery().length() < 2) {
            log.warn("Search query too short: {}", request.getQuery());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Search query must be at least 2 characters"));
        }
        
        List<SearchResultResponse> results = landingService.unifiedSearch(request.getQuery());
        log.info("Search completed. Query: {}, Results: {}", request.getQuery(), results.size());
        
        if (results.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.success("No results found", results));
        }
        
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    /**
     * Get campuses for carousel
     * 
     * <p>Retrieves campuses for carousel display. Limited to specified number.
     * 
     * @param limit Maximum number of campuses to return (default: 10)
     * @return List of campuses for carousel
     */
    @Operation(
        summary = "Get campuses carousel",
        description = "Retrieves campuses for carousel display. Limited to specified number."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Campuses carousel retrieved successfully"
        )
    })
    @GetMapping("/campuses/carousel")
    public ResponseEntity<ApiResponse<List<CarouselItemResponse>>> getCampusCarousel(
            @RequestParam(defaultValue = "10") int limit) {
        List<CarouselItemResponse> campuses = landingService.getCampusCarousel(limit);
        return ResponseEntity.ok(ApiResponse.success(campuses));
    }

    /**
     * Get companies for carousel
     * 
     * <p>Retrieves companies for carousel display. Limited to specified number.
     * 
     * @param limit Maximum number of companies to return (default: 10)
     * @return List of companies for carousel
     */
    @Operation(
        summary = "Get companies carousel",
        description = "Retrieves companies for carousel display. Limited to specified number."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Companies carousel retrieved successfully"
        )
    })
    @GetMapping("/companies/carousel")
    public ResponseEntity<ApiResponse<List<CarouselItemResponse>>> getCompanyCarousel(
            @RequestParam(defaultValue = "10") int limit) {
        List<CarouselItemResponse> companies = landingService.getCompanyCarousel(limit);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    /**
     * Get institutions for carousel
     * 
     * <p>Retrieves institutions (filtered campuses) for carousel display.
     * 
     * @param limit Maximum number of institutions to return (default: 10)
     * @return List of institutions for carousel
     */
    @Operation(
        summary = "Get institutions carousel",
        description = "Retrieves institutions (filtered campuses) for carousel display."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Institutions carousel retrieved successfully"
        )
    })
    @GetMapping("/institutions/carousel")
    public ResponseEntity<ApiResponse<List<CarouselItemResponse>>> getInstitutionCarousel(
            @RequestParam(defaultValue = "10") int limit) {
        List<CarouselItemResponse> institutions = landingService.getInstitutionCarousel(limit);
        return ResponseEntity.ok(ApiResponse.success(institutions));
    }

    /**
     * Get latest reviews/news
     * 
     * <p>Retrieves latest reviews and testimonials. Limited to specified number.
     * 
     * @param limit Maximum number of reviews to return (default: 10)
     * @return List of latest reviews
     */
    @Operation(
        summary = "Get latest reviews",
        description = "Retrieves latest reviews and testimonials. Limited to specified number."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Latest reviews retrieved successfully"
        )
    })
    @GetMapping("/reviews/latest")
    public ResponseEntity<ApiResponse<List<Review>>> getLatestReviews(
            @RequestParam(defaultValue = "10") int limit) {
        List<Review> reviews = reviewService.getLatestReviews(limit);
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }

    /**
     * Get About RecN content
     * 
     * <p>Retrieves the About RecN content displayed on the landing page.
     * 
     * @return About RecN content
     */
    @Operation(
        summary = "Get About RecN content",
        description = "Retrieves the About RecN content displayed on the landing page."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "About content retrieved successfully"
        )
    })
    @GetMapping("/about")
    public ResponseEntity<ApiResponse<AboutContent>> getAboutRecN() {
        AboutContent aboutContent = aboutContentService.getAboutRecN();
        return ResponseEntity.ok(ApiResponse.success(aboutContent));
    }

    /**
     * Update About RecN content
     * 
     * <p>Updates the About RecN content. Admin only - can be secured later.
     * 
     * @param request About content update request
     * @return Updated About RecN content
     */
    @Operation(
        summary = "Update About RecN content",
        description = "Updates the About RecN content. Admin only - can be secured later."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "About content updated successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        )
    })
    @PutMapping("/about")
    public ResponseEntity<ApiResponse<AboutContent>> updateAboutRecN(
            @Valid @RequestBody AboutContentRequest request) {
        try {
            AboutContent updatedContent = aboutContentService.updateAboutRecN(request.getContent());
            return ResponseEntity.ok(ApiResponse.success("About RecN content updated successfully", updatedContent));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all public campuses
     * 
     * <p>Retrieves all campuses marked as public. For backward compatibility.
     * 
     * @return List of public campuses
     */
    @Operation(
        summary = "Get all public campuses",
        description = "Retrieves all campuses marked as public. For backward compatibility."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Public campuses retrieved successfully"
        )
    })
    @GetMapping("/campuses")
    public ResponseEntity<ApiResponse<List<Campus>>> getPublicCampuses() {
        List<Campus> campuses = campusService.getPublicCampuses();
        return ResponseEntity.ok(ApiResponse.success(campuses));
    }

    /**
     * Get campus details by ID
     * 
     * <p>Retrieves campus details by campus ID. Public endpoint.
     * 
     * @param campusId Campus ID to retrieve
     * @return Campus entity
     */
    @Operation(
        summary = "Get campus details by ID",
        description = "Retrieves campus details by campus ID. Public endpoint."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Campus details retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Campus not found"
        )
    })
    @GetMapping("/campus/{campusId}")
    public ResponseEntity<ApiResponse<Campus>> getCampusDetails(@PathVariable String campusId) {
        try {
            Campus campus = campusService.getCampusById(campusId);
            return ResponseEntity.ok(ApiResponse.success(campus));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets hero section data - campus name, tagline, background image.
     */
    @Operation(
        summary = "Get hero section",
        description = "Gets hero section data for landing page banner."
    )
    @GetMapping("/campus/{campusId}/hero")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.CampusLandingPageResponse.HeroSection>> getHeroSection(
            @PathVariable String campusId) {
        try {
            var hero = landingService.getHeroSection(campusId);
            return ResponseEntity.ok(ApiResponse.success(hero));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets campus insights - image, description, tagline.
     */
    @Operation(
        summary = "Get campus insights",
        description = "Gets campus insights section with image and description."
    )
    @GetMapping("/campus/{campusId}/insights")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.CampusLandingPageResponse.CampusInsights>> getCampusInsights(
            @PathVariable String campusId) {
        try {
            var insights = landingService.getCampusInsights(campusId);
            return ResponseEntity.ok(ApiResponse.success(insights));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets research section info.
     */
    @Operation(
        summary = "Get research section",
        description = "Gets research and innovation information."
    )
    @GetMapping("/campus/{campusId}/research")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.CampusLandingPageResponse.ResearchSection>> getResearchSection(
            @PathVariable String campusId) {
        try {
            var research = landingService.getResearchSection(campusId);
            return ResponseEntity.ok(ApiResponse.success(research));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets rising stars (current students) with pagination.
     */
    @Operation(
        summary = "Get rising stars",
        description = "Gets current students (not placed) with pagination. Default 8 per page."
    )
    @GetMapping("/campus/{campusId}/rising-stars")
    public ResponseEntity<ApiResponse<Page<com.synkup.campus.dto.response.CampusLandingPageResponse.RisingStarResponse>>> getRisingStars(
            @PathVariable String campusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<com.synkup.campus.dto.response.CampusLandingPageResponse.RisingStarResponse> stars = 
                    landingService.getRisingStars(campusId, pageable);
            return ResponseEntity.ok(ApiResponse.success(stars));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets success stories (placed students) with pagination.
     */
    @Operation(
        summary = "Get success stories",
        description = "Gets placed students with pagination. Default 6 per page."
    )
    @GetMapping("/campus/{campusId}/success-stories")
    public ResponseEntity<ApiResponse<Page<com.synkup.campus.dto.response.CampusLandingPageResponse.SuccessStoryResponse>>> getSuccessStories(
            @PathVariable String campusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<com.synkup.campus.dto.response.CampusLandingPageResponse.SuccessStoryResponse> stories = 
                    landingService.getSuccessStories(campusId, pageable);
            return ResponseEntity.ok(ApiResponse.success(stories));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets analytics dashboard stats.
     */
    @Operation(
        summary = "Get analytics dashboard",
        description = "Gets dashboard statistics - student counts, placements, trends."
    )
    @GetMapping("/campus/{campusId}/analytics")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.CampusLandingPageResponse.AnalyticsDashboard>> getAnalytics(
            @PathVariable String campusId) {
        try {
            var analytics = landingService.getAnalyticsDashboard(campusId);
            return ResponseEntity.ok(ApiResponse.success(analytics));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets courses with pagination.
     */
    @Operation(
        summary = "Get courses",
        description = "Gets courses offered with pagination. Default 4 per page."
    )
    @GetMapping("/campus/{campusId}/courses")
    public ResponseEntity<ApiResponse<Page<com.synkup.campus.dto.response.CampusLandingPageResponse.CourseCardResponse>>> getCourses(
            @PathVariable String campusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<com.synkup.campus.dto.response.CampusLandingPageResponse.CourseCardResponse> courses = 
                    landingService.getCourses(campusId, pageable);
            return ResponseEntity.ok(ApiResponse.success(courses));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets placement insights - stats and companies with pagination.
     */
    @Operation(
        summary = "Get placement insights",
        description = "Gets placement statistics and companies with pagination. Default 9 companies per page."
    )
    @GetMapping("/campus/{campusId}/placement-insights")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.CampusLandingPageResponse.PlacementInsights>> getPlacementInsights(
            @PathVariable String campusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            var insights = landingService.getPlacementInsights(campusId, pageable);
            return ResponseEntity.ok(ApiResponse.success(insights));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets faculties with pagination.
     */
    @Operation(
        summary = "Get faculties",
        description = "Gets faculty members with pagination. Default 6 per page."
    )
    @GetMapping("/campus/{campusId}/faculties")
    public ResponseEntity<ApiResponse<Page<com.synkup.campus.dto.response.CampusLandingPageResponse.FacultyCardResponse>>> getFaculties(
            @PathVariable String campusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<com.synkup.campus.dto.response.CampusLandingPageResponse.FacultyCardResponse> faculties = 
                    landingService.getFaculties(campusId, pageable);
            return ResponseEntity.ok(ApiResponse.success(faculties));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets alumni with pagination.
     */
    @Operation(
        summary = "Get alumni",
        description = "Gets alumni community with pagination. Default 7 per page."
    )
    @GetMapping("/campus/{campusId}/alumni")
    public ResponseEntity<ApiResponse<Page<com.synkup.campus.dto.response.CampusLandingPageResponse.AlumniCardResponse>>> getAlumni(
            @PathVariable String campusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<com.synkup.campus.dto.response.CampusLandingPageResponse.AlumniCardResponse> alumni = 
                    landingService.getAlumni(campusId, pageable);
            return ResponseEntity.ok(ApiResponse.success(alumni));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets testimonials/reviews with pagination.
     */
    @Operation(
        summary = "Get testimonials",
        description = "Gets student testimonials/reviews with pagination. Default 5 per page."
    )
    @GetMapping("/campus/{campusId}/testimonials")
    public ResponseEntity<ApiResponse<Page<com.synkup.campus.dto.response.CampusLandingPageResponse.TestimonialResponse>>> getTestimonials(
            @PathVariable String campusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<com.synkup.campus.dto.response.CampusLandingPageResponse.TestimonialResponse> testimonials = 
                    landingService.getTestimonials(campusId, pageable);
            return ResponseEntity.ok(ApiResponse.success(testimonials));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets contact info - email, phone, address.
     */
    @Operation(
        summary = "Get contact info",
        description = "Gets campus contact information - email, phone, address."
    )
    @GetMapping("/campus/{campusId}/contact")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.CampusLandingPageResponse.ContactInfo>> getContactInfo(
            @PathVariable String campusId) {
        try {
            var contact = landingService.getContactInfo(campusId);
            return ResponseEntity.ok(ApiResponse.success(contact));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get comprehensive campus landing page data (deprecated - use individual endpoints instead)
     */
    @Operation(
        summary = "Get comprehensive campus landing page (deprecated)",
        description = "DEPRECATED: Use individual paginated endpoints instead. " +
                     "This endpoint returns all data at once without pagination."
    )
    @Deprecated
    @GetMapping("/campus/{campusId}/landing")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.CampusLandingPageResponse>> getCampusLandingPage(
            @PathVariable String campusId) {
        try {
            com.synkup.campus.dto.response.CampusLandingPageResponse landingPage = 
                    landingService.getCampusLandingPage(campusId);
            return ResponseEntity.ok(ApiResponse.success(landingPage));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading the campus landing page."));
        }
    }
}

