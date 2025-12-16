package com.synkup.campus.controller;

import com.synkup.campus.dto.request.FacultyRequest;
import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.model.Faculty;
import com.synkup.campus.service.CampusService;
import com.synkup.campus.service.FacultyService;
import com.synkup.campus.util.RequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Manages faculty members - add, update, delete, view profiles.
 * Validates names (alphabetic only), emails (unique per campus), 
 * age (18-80), and photo uploads (JPG/PNG/WebP, max 5MB).
 */
@RestController
@RequestMapping("/faculty")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Faculty", description = "Faculty member management APIs")
public class FacultyController {

    private final FacultyService facultyService;
    private final CampusService campusService;

    /**
     * Adds a new faculty member. Validates name, email (must be unique), 
     * age (18-80), and handles photo upload. You can add multiple certificates.
     * 
     * @param request faculty details
     * @return the created faculty
     */
    @Operation(
        summary = "Add a new faculty member",
        description = "Adds a new faculty member with comprehensive validation. " +
                     "Supports photo upload, multiple certificates, and all professional details. " +
                     "Email must be unique within the campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Faculty added successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate email"
        )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<Faculty>> addFaculty(
            @Valid @ModelAttribute FacultyRequest request) {
        log.debug("Received request to add faculty. Name: {}, Email: {}", 
                request.getFullName(), request.getEmail());
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            log.debug("Adding faculty for campusId: {}, facultyName: {}", 
                    campus.getId(), request.getFullName());
            Faculty faculty = facultyService.addFaculty(campus.getId(), request);
            log.info("Faculty added successfully. FacultyId: {}, Name: {}, CampusId: {}", 
                    faculty.getId(), faculty.getFullName(), campus.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                        "Faculty member '" + faculty.getFullName() + "' added successfully. " +
                        "The faculty profile is now available in your faculty directory.", 
                        faculty));
        } catch (IllegalArgumentException e) {
            log.warn("Validation error during faculty addition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            log.warn("Business logic error during faculty addition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during faculty addition", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(
                        "An error occurred while adding the faculty member. Please try again. " +
                        "If the problem persists, please contact support."));
        }
    }

    /**
     * Get all faculty members
     * 
     * <p>Retrieves all faculty members for the authenticated user's campus.
     * Returns list sorted alphabetically by name.
     * 
     * @return List of faculty members
     */
    @Operation(
        summary = "Get all faculty members",
        description = "Retrieves all faculty members for the campus. " +
                     "Returns list sorted alphabetically by name."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Faculty members retrieved successfully"
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<List<Faculty>>> getFaculties() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<Faculty> faculties = facultyService.getFacultiesByCampus(campus.getId());
            return ResponseEntity.ok(ApiResponse.success(faculties));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get Faculty by ID
     * 
     * <p>Retrieves basic faculty information by faculty ID.
     * 
     * @param facultyId Faculty ID to retrieve
     * @return Faculty entity
     */
    @Operation(
        summary = "Get faculty by ID",
        description = "Retrieves basic faculty information by faculty ID."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Faculty retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Faculty not found"
        )
    })
    @GetMapping("/{facultyId}")
    public ResponseEntity<ApiResponse<Faculty>> getFacultyById(@PathVariable String facultyId) {
        try {
            Faculty faculty = facultyService.getFacultyById(facultyId);
            return ResponseEntity.ok(ApiResponse.success(faculty));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get Faculty Profile Detailed View
     * 
     * <p>Retrieves detailed faculty profile optimized for modal display.
     * Includes formatted fields like designation display and experience display.
     * 
     * @param facultyId Faculty ID to retrieve profile for
     * @return Detailed faculty profile response
     */
    @Operation(
        summary = "Get faculty profile (detailed view)",
        description = "Retrieves detailed faculty profile optimized for modal display. " +
                     "Includes formatted fields like designation display and experience display."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Faculty profile retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Faculty not found"
        )
    })
    @GetMapping("/{facultyId}/profile")
    public ResponseEntity<ApiResponse<com.synkup.campus.dto.response.FacultyProfileResponse>> getFacultyProfile(
            @PathVariable String facultyId) {
        try {
            com.synkup.campus.dto.response.FacultyProfileResponse profile = 
                    facultyService.getFacultyProfileById(facultyId);
            return ResponseEntity.ok(ApiResponse.success(profile));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while retrieving the faculty profile. Please try again."));
        }
    }

    /**
     * Update faculty member
     * 
     * <p>Updates faculty member details with validation. Supports partial updates.
     * Photo update is optional - only updates if provided.
     * 
     * @param facultyId Faculty ID to update
     * @param request Faculty update request
     * @return Updated faculty entity
     */
    @Operation(
        summary = "Update faculty member",
        description = "Updates faculty member details with validation. Supports partial updates. " +
                     "Photo update is optional."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Faculty updated successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate email"
        )
    })
    @PutMapping("/{facultyId}")
    public ResponseEntity<ApiResponse<Faculty>> updateFaculty(
            @PathVariable String facultyId,
            @Valid @ModelAttribute FacultyRequest request) {
        try {
            Faculty faculty = facultyService.updateFaculty(facultyId, request);
            return ResponseEntity.ok(ApiResponse.success(
                "Faculty member '" + faculty.getFullName() + "' updated successfully.", 
                faculty));
        } catch (IllegalArgumentException e) {
            // Validation errors
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            // Business logic errors (duplicates)
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            // Generic errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while updating the faculty member. Please try again."));
        }
    }

    /**
     * Delete faculty member
     * 
     * <p>Deletes a faculty member and removes associated photo file.
     * 
     * @param facultyId Faculty ID to delete
     * @return Success response
     */
    @Operation(
        summary = "Delete faculty member",
        description = "Deletes a faculty member and removes associated photo file."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Faculty deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Faculty not found"
        )
    })
    @DeleteMapping("/{facultyId}")
    public ResponseEntity<ApiResponse<Void>> deleteFaculty(@PathVariable String facultyId) {
        try {
            facultyService.deleteFaculty(facultyId);
            return ResponseEntity.ok(ApiResponse.success("Faculty deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Check if faculty email already exists
     * 
     * <p>Used for real-time validation in the frontend. Checks if an email
     * already exists for a faculty member within the campus.
     * 
     * @param email Email address to check
     * @return true if email exists, false otherwise
     */
    @Operation(
        summary = "Check faculty email exists",
        description = "Checks if a faculty email already exists in the campus. " +
                     "Used for real-time validation in the frontend."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Check completed successfully"
        )
    })
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailExists(
            @RequestParam String email) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            boolean exists = facultyService.emailExistsInCampus(campus.getId(), email);
            return ResponseEntity.ok(ApiResponse.success(exists));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

