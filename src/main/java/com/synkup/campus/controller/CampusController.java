package com.synkup.campus.controller;

import com.synkup.campus.dto.request.CampusProfileUpdateRequest;
import com.synkup.campus.dto.request.CampusRegistrationRequest;
import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.model.Campus;
import com.synkup.campus.service.CampusService;
import com.synkup.campus.util.RequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
 * Handles campus registration, profile management, and related operations.
 * Most endpoints need the X-User-Id header from the auth service.
 */
@RestController
@RequestMapping("/campus")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Campus", description = "Campus registration and profile management APIs")
public class CampusController {

    private final CampusService campusService;

    /**
     * Registers a new campus. Validates campus name, admin info, and handles photo upload.
     * Checks for duplicates before creating. Returns the campus with a unique ID.
     * 
     * @param request registration data including campus name, admin details, and photo
     * @return the created campus
     */
    @Operation(
        summary = "Register a new campus",
        description = "Registers a new campus with validation. Requires campus name, admin details, " +
                     "campus rank, and photo. Returns unique campus ID upon successful registration."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Campus registered successfully",
            content = @Content(schema = @Schema(implementation = Campus.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error or invalid input"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate campus detected"
        )
    })
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Campus>> registerCampus(
            @Valid @ModelAttribute CampusRegistrationRequest request) {
        log.debug("Received campus registration request for campus: {}", request.getCampusName());
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            log.debug("Processing campus registration for userId: {}", userId);
            Campus campus = campusService.registerCampus(userId, request);
            log.info("Campus registered successfully. CampusId: {}, CampusName: {}, UserId: {}", 
                    campus.getCampusId(), campus.getCampusName(), userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                        "Campus registration successful! Your unique Campus ID is " + campus.getCampusId() + 
                        ". You will receive a confirmation email shortly.", 
                        campus));
        } catch (IllegalArgumentException e) {
            log.warn("Validation error during campus registration: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            log.warn("Business logic error during campus registration: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during campus registration", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(
                        "We're experiencing technical difficulties. Please try again later. " +
                        "If the problem persists, please contact support."));
        }
    }

    /**
     * Gets the full campus profile for the logged-in user's campus.
     * Returns everything - admin details, contact info, settings, etc.
     */
    @Operation(
        summary = "Get campus profile",
        description = "Retrieves the complete campus profile for the authenticated user. " +
                     "Returns all campus information including admin details, contact information, " +
                     "and campus settings."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Campus profile retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Campus not found"
        )
    })
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Campus>> getCampusProfile() {
        log.debug("Received request to get campus profile");
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            log.debug("Fetching campus profile for userId: {}", userId);
            Campus campus = campusService.getCampusByUserId(userId);
            log.info("Campus profile retrieved successfully. CampusId: {}, UserId: {}", 
                    campus.getId(), userId);
            return ResponseEntity.ok(ApiResponse.success(campus));
        } catch (Exception e) {
            log.error("Error retrieving campus profile for userId: {}", 
                    RequestUtil.getUserIdFromHeader(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Updates campus profile. You can update just the fields you want - it's partial updates.
     * Photo is optional, but campus name, admin name, and email are required.
     * 
     * @param request fields to update
     * @return updated campus
     */
    @Operation(
        summary = "Update campus profile",
        description = "Updates campus profile with validation. Supports partial updates. " +
                     "Photo update is optional. All mandatory fields must be provided."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Profile updated successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Not authorized"
        )
    })
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Campus>> updateCampusProfile(
            @Valid @ModelAttribute CampusProfileUpdateRequest request) {
        log.debug("Received request to update campus profile");
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            log.debug("Updating campus profile for userId: {}, campusName: {}", 
                    userId, request.getCampusName());
            Campus updatedCampus = campusService.updateCampusProfile(userId, request);
            log.info("Campus profile updated successfully. CampusId: {}, UserId: {}", 
                    updatedCampus.getId(), userId);
            return ResponseEntity.ok(ApiResponse.success(
                "Profile updated successfully. All changes have been saved.", 
                updatedCampus));
        } catch (IllegalArgumentException e) {
            log.warn("Validation error during campus profile update: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalAccessException e) {
            log.warn("Authorization error during campus profile update: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You are not authorized to update this profile."));
        } catch (Exception e) {
            log.error("Unexpected error during campus profile update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(
                        "An error occurred while updating the profile. Please try again."));
        }
    }

    /**
     * Just updates the campus photo. Everything else stays the same.
     * Validates the image format and size before saving.
     * 
     * @param photo the new photo file
     * @return updated campus
     */
    @Operation(
        summary = "Update campus image",
        description = "Updates only the campus photo. Validates image format (JPG, PNG, WebP), " +
                     "size (max 5MB), and dimensions (min 300x300px). Preserves all other profile fields."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Campus image updated successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid image format or size"
        )
    })
    @PutMapping("/profile/image")
    public ResponseEntity<ApiResponse<Campus>> updateCampusImage(
            @RequestParam("photo") org.springframework.web.multipart.MultipartFile photo) {
        log.debug("Received request to update campus image. File size: {} bytes", 
                photo != null ? photo.getSize() : 0);
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            log.debug("Updating campus image for userId: {}", userId);
            CampusProfileUpdateRequest request = new CampusProfileUpdateRequest();
            request.setPhoto(photo);
            // Get existing campus to preserve other fields
            Campus existingCampus = campusService.getCampusByUserId(userId);
            request.setCampusName(existingCampus.getCampusName());
            request.setAdminName(existingCampus.getAdminName());
            request.setAdminEmail(existingCampus.getAdminEmail());
            request.setCampusRank(existingCampus.getCampusRank());
            request.setAdminPhone(existingCampus.getAdminPhone());
            request.setAdminDepartment(existingCampus.getAdminDepartment());
            request.setAdminDesignation(existingCampus.getAdminDesignation());
            request.setCampusWebsiteUrl(existingCampus.getCampusWebsiteUrl());
            request.setOtherWebsiteUrl(existingCampus.getOtherWebsiteUrl());
            request.setAboutCampus(existingCampus.getAboutCampus());
            request.setCampusAddress(existingCampus.getCampusAddress());
            request.setCampusTagline(existingCampus.getCampusTagline());
            request.setResearchInfo(existingCampus.getResearchInfo());
            
            Campus updatedCampus = campusService.updateCampusProfile(userId, request);
            log.info("Campus image updated successfully. CampusId: {}, UserId: {}", 
                    updatedCampus.getId(), userId);
            return ResponseEntity.ok(ApiResponse.success(
                "Campus image updated successfully.", 
                updatedCampus));
        } catch (IllegalArgumentException e) {
            log.warn("Validation error during campus image update: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during campus image update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while updating the image. Please try again."));
        }
    }

    /**
     * Removes the campus photo. Sets photo URL to null.
     * 
     * @return campus without photo
     */
    @Operation(
        summary = "Remove campus image",
        description = "Removes the campus photo from the profile. Sets photo URL to null."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Campus image removed successfully"
        )
    })
    @DeleteMapping("/profile/image")
    public ResponseEntity<ApiResponse<Campus>> removeCampusImage() {
        log.debug("Received request to remove campus image");
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            log.debug("Removing campus image for userId: {}", userId);
            Campus updatedCampus = campusService.removeCampusImage(userId);
            log.info("Campus image removed successfully. CampusId: {}, UserId: {}", 
                    updatedCampus.getId(), userId);
            return ResponseEntity.ok(ApiResponse.success(
                "Campus image removed successfully.", 
                updatedCampus));
        } catch (Exception e) {
            log.error("Error removing campus image for userId: {}", 
                    RequestUtil.getUserIdFromHeader(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets all public campuses. No auth needed for this one.
     * 
     * @return list of public campuses
     */
    @Operation(
        summary = "Get public campuses",
        description = "Retrieves all campuses marked as public. Public endpoint - no authentication required."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Public campuses retrieved successfully"
        )
    })
    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<Campus>>> getPublicCampuses() {
        log.debug("Received request to get public campuses");
        List<Campus> campuses = campusService.getPublicCampuses();
        log.info("Retrieved {} public campuses", campuses.size());
        return ResponseEntity.ok(ApiResponse.success(campuses));
    }

    /**
     * Gets campus by ID. Can be used for public viewing.
     * 
     * @param campusId the campus ID
     * @return campus details
     */
    @Operation(
        summary = "Get campus by ID",
        description = "Retrieves campus details by campus ID. Can be used for public viewing."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Campus retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Campus not found"
        )
    })
    @GetMapping("/{campusId}")
    public ResponseEntity<ApiResponse<Campus>> getCampusById(@PathVariable String campusId) {
        log.debug("Received request to get campus by ID: {}", campusId);
        try {
            Campus campus = campusService.getCampusById(campusId);
            log.info("Campus retrieved successfully. CampusId: {}, CampusName: {}", 
                    campusId, campus.getCampusName());
            return ResponseEntity.ok(ApiResponse.success(campus));
        } catch (Exception e) {
            log.error("Error retrieving campus with ID: {}", campusId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

