package com.synkup.campus.controller;

import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.dto.response.DashboardStatsResponse;
import com.synkup.campus.model.Announcement;
import com.synkup.campus.model.Student;
import com.synkup.campus.service.*;
import com.synkup.campus.util.RequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Dashboard endpoints - stats, students, alumni, announcements.
 * Handles pagination for students and filtering by batch/year.
 */
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Dashboard", description = "Dashboard statistics and data management APIs")
public class DashboardController {

    private final DashboardService dashboardService;
    private final CampusService campusService;
    private final StudentService studentService;
    private final AlumniService alumniService;
    private final AnnouncementService announcementService;

    /**
     * Gets all the dashboard stats - student counts, placements, companies, 
     * faculty, courses, posts, notifications, etc.
     */
    @Operation(
        summary = "Get dashboard statistics",
        description = "Retrieves comprehensive dashboard statistics including student counts, " +
                     "placement statistics, company counts, faculty counts, and notification counts."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Statistics retrieved successfully"
        )
    })
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        log.debug("Received request to get dashboard statistics");
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            log.debug("Fetching dashboard stats for campusId: {}, userId: {}", campus.getId(), userId);
            DashboardStatsResponse stats = dashboardService.getDashboardStats(campus.getId(), userId);
            log.info("Dashboard statistics retrieved successfully. CampusId: {}", campus.getId());
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (Exception e) {
            log.error("Error retrieving dashboard statistics", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get students by batch with pagination
     * 
     * <p>Retrieves students filtered by batch with pagination. Maximum 6 students per page.
     * Supports sorting by name, batch, or performance.
     * 
     * @param batch Batch to filter by (optional)
     * @param page Page number (default: 0)
     * @param size Page size, max 6 (default: 6)
     * @param sortBy Sort field: name, batch, or performance (optional)
     * @return Paginated list of students
     */
    @Operation(
        summary = "Get students by batch",
        description = "Retrieves students filtered by batch with pagination. " +
                     "Maximum 6 students per page. Supports sorting by name, batch, or performance."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Students retrieved successfully"
        )
    })
    @GetMapping("/students/batch")
    public ResponseEntity<ApiResponse<Page<Student>>> getStudentsByBatch(
            @RequestParam(required = false) String batch,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(required = false) String sortBy) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            Page<Student> students = studentService.getStudentsByBatch(campus.getId(), batch, page, size, sortBy);
            return ResponseEntity.ok(ApiResponse.success(students));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Search students within batch
     * 
     * <p>Searches students by name, roll number, or email within a specific batch.
     * 
     * @param batch Batch to search in (optional)
     * @param query Search query string
     * @return List of matching students
     */
    @Operation(
        summary = "Search students",
        description = "Searches students by name, roll number, or email within a batch."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Search completed successfully"
        )
    })
    @GetMapping("/students/search")
    public ResponseEntity<ApiResponse<List<Student>>> searchStudents(
            @RequestParam(required = false) String batch,
            @RequestParam(required = false) String query) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<Student> students = studentService.searchStudentsInBatch(campus.getId(), batch, query);
            return ResponseEntity.ok(ApiResponse.success(students));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get placed students
     * 
     * <p>Retrieves all placed students for the campus. Used for carousel display.
     * 
     * @return List of placed students
     */
    @Operation(
        summary = "Get placed students",
        description = "Retrieves all placed students for the campus. Used for carousel display."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Placed students retrieved successfully"
        )
    })
    @GetMapping("/students/placed")
    public ResponseEntity<ApiResponse<List<Student>>> getPlacedStudents() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<Student> placedStudents = studentService.getPlacedStudents(campus.getId());
            return ResponseEntity.ok(ApiResponse.success(placedStudents));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get available batches
     * 
     * <p>Retrieves list of all available batches for the campus.
     * 
     * @return List of batch names
     */
    @Operation(
        summary = "Get available batches",
        description = "Retrieves list of all available batches for the campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Batches retrieved successfully"
        )
    })
    @GetMapping("/students/batches")
    public ResponseEntity<ApiResponse<List<String>>> getBatches() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<String> batches = studentService.getBatchesByCampus(campus.getId());
            return ResponseEntity.ok(ApiResponse.success(batches));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get RecN announcements
     * 
     * <p>Retrieves system-wide announcements from RecN. Public endpoint.
     * 
     * @param limit Maximum number of announcements to return (default: 10)
     * @return List of RecN announcements
     */
    @Operation(
        summary = "Get RecN announcements",
        description = "Retrieves system-wide announcements from RecN. Public endpoint."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Announcements retrieved successfully"
        )
    })
    @GetMapping("/announcements/recn")
    public ResponseEntity<ApiResponse<List<Announcement>>> getRecNAnnouncements(
            @RequestParam(defaultValue = "10") int limit) {
        List<Announcement> announcements = announcementService.getRecNAnnouncements(limit);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    /**
     * Get campus announcements
     * 
     * <p>Retrieves all announcements for the authenticated user's campus.
     * 
     * @return List of campus announcements
     */
    @Operation(
        summary = "Get campus announcements",
        description = "Retrieves all announcements for the campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Announcements retrieved successfully"
        )
    })
    @GetMapping("/announcements")
    public ResponseEntity<ApiResponse<List<Announcement>>> getCampusAnnouncements() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<Announcement> announcements = announcementService.getCampusAnnouncements(campus.getId());
            return ResponseEntity.ok(ApiResponse.success(announcements));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get daily notices
     * 
     * <p>Retrieves upcoming events and notices for the campus.
     * 
     * @return List of daily notices (upcoming events)
     */
    @Operation(
        summary = "Get daily notices",
        description = "Retrieves upcoming events and notices for the campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Daily notices retrieved successfully"
        )
    })
    @GetMapping("/announcements/daily")
    public ResponseEntity<ApiResponse<List<Announcement>>> getDailyNotices() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<Announcement> notices = announcementService.getDailyNotices(campus.getId());
            return ResponseEntity.ok(ApiResponse.success(notices));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get alumni carousel
     * 
     * <p>Retrieves alumni for carousel display. Limited to specified number.
     * 
     * @param limit Maximum number of alumni to return (default: 10)
     * @return List of alumni for carousel
     */
    @Operation(
        summary = "Get alumni carousel",
        description = "Retrieves alumni for carousel display. Limited to specified number."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Alumni carousel retrieved successfully"
        )
    })
    @GetMapping("/alumni/carousel")
    public ResponseEntity<ApiResponse<List<com.synkup.campus.model.Alumni>>> getAlumniCarousel(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<com.synkup.campus.model.Alumni> alumni = alumniService.getAlumniCarousel(campus.getId(), limit);
            return ResponseEntity.ok(ApiResponse.success(alumni));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get alumni by graduation year
     * 
     * <p>Retrieves alumni filtered by graduation year. If year is not provided,
     * returns all alumni for the campus.
     * 
     * @param year Graduation year to filter by (optional)
     * @return List of alumni
     */
    @Operation(
        summary = "Get alumni",
        description = "Retrieves alumni filtered by graduation year. " +
                     "If year is not provided, returns all alumni for the campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Alumni retrieved successfully"
        )
    })
    @GetMapping("/alumni")
    public ResponseEntity<ApiResponse<List<com.synkup.campus.model.Alumni>>> getAlumni(
            @RequestParam(required = false) String year) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<com.synkup.campus.model.Alumni> alumni;
            if (year != null && !year.isEmpty()) {
                alumni = alumniService.getAlumniByYear(campus.getId(), year);
            } else {
                alumni = alumniService.getAlumniByCampus(campus.getId());
            }
            return ResponseEntity.ok(ApiResponse.success(alumni));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

