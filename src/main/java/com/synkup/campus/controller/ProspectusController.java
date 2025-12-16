package com.synkup.campus.controller;

import com.synkup.campus.dto.request.ProspectusRequest;
import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.model.Prospectus;
import com.synkup.campus.service.ProspectusService;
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
 * Prospectus document management. Upload multiple files (PDF, DOCX, JPG, PNG, max 50MB each),
 * download by campus/course, get lists, delete.
 */
@RestController
@RequestMapping("/prospectus")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Prospectus", description = "Prospectus document management APIs")
public class ProspectusController {

    private final ProspectusService prospectusService;

    /**
     * Uploads prospectus files. Need campus, course, and at least one file.
     * Course must belong to the selected campus. Handles versioning automatically.
     * 
     * @param request campus ID, course ID, and files
     * @return created prospectus with file URLs
     */
    @Operation(
        summary = "Upload prospectus documents",
        description = "Uploads prospectus documents for a campus-course combination. " +
                     "Supports multiple files (PDF, DOCX, JPG, PNG, max 50MB each). " +
                     "Automatic versioning for existing prospectuses."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Prospectus uploaded successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error or invalid file"
        )
    })
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Prospectus>> uploadProspectus(
            @Valid @ModelAttribute ProspectusRequest request) {
        log.debug("Received request to upload prospectus. CampusId: {}, CourseId: {}, Files: {}", 
                request.getCampusId(), request.getCourseId(), 
                request.getFiles() != null ? request.getFiles().size() : 0);
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            Prospectus prospectus = prospectusService.uploadProspectus(userId, request);
            log.info("Prospectus uploaded successfully. ProspectusId: {}, CampusId: {}, CourseId: {}, Files: {}", 
                    prospectus.getId(), prospectus.getCampusId(), prospectus.getCourseId(), 
                    prospectus.getFileUrls().size());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                        String.format("Prospectus uploaded successfully. %d file(s) have been uploaded.", 
                            prospectus.getFileUrls().size()), 
                        prospectus));
        } catch (IllegalArgumentException e) {
            log.warn("Validation error during prospectus upload: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during prospectus upload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(
                        "An error occurred while uploading the prospectus. Please try again. " +
                        "If the problem persists, please contact support."));
        }
    }

    /**
     * Download Prospectus
     * 
     * <p>Retrieves prospectus for download by campus and course selection.
     * Returns the latest version if multiple versions exist.
     * 
     * @param campusId Campus ID
     * @param courseId Course ID
     * @return Prospectus entity with file URLs
     */
    @Operation(
        summary = "Download prospectus",
        description = "Retrieves prospectus for download by campus and course. " +
                     "Returns the latest version if multiple versions exist."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Prospectus retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Prospectus not found"
        )
    })
    @GetMapping("/download")
    public ResponseEntity<ApiResponse<Prospectus>> downloadProspectus(
            @RequestParam String campusId,
            @RequestParam String courseId) {
        try {
            Prospectus prospectus = prospectusService.getProspectusForDownload(campusId, courseId);
            return ResponseEntity.ok(ApiResponse.success(prospectus));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while retrieving the prospectus."));
        }
    }

    /**
     * Get prospectuses by campus
     * 
     * <p>Retrieves all prospectuses for a specific campus.
     * 
     * @param campusId Campus ID
     * @return List of prospectuses
     */
    @Operation(
        summary = "Get prospectuses by campus",
        description = "Retrieves all prospectuses for a specific campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Prospectuses retrieved successfully"
        )
    })
    @GetMapping("/campus/{campusId}")
    public ResponseEntity<ApiResponse<List<Prospectus>>> getProspectusesByCampus(
            @PathVariable String campusId) {
        try {
            List<Prospectus> prospectuses = prospectusService.getProspectusesByCampus(campusId);
            return ResponseEntity.ok(ApiResponse.success(prospectuses));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading prospectuses."));
        }
    }

    /**
     * Get prospectuses by course
     * 
     * <p>Retrieves all prospectuses for a specific course.
     * 
     * @param courseId Course ID
     * @return List of prospectuses
     */
    @Operation(
        summary = "Get prospectuses by course",
        description = "Retrieves all prospectuses for a specific course."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Prospectuses retrieved successfully"
        )
    })
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<Prospectus>>> getProspectusesByCourse(
            @PathVariable String courseId) {
        try {
            List<Prospectus> prospectuses = prospectusService.getProspectusesByCourse(courseId);
            return ResponseEntity.ok(ApiResponse.success(prospectuses));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading prospectuses."));
        }
    }

    /**
     * Get prospectus by ID
     * 
     * @param prospectusId Prospectus ID to retrieve
     * @return Prospectus entity
     */
    @Operation(
        summary = "Get prospectus by ID",
        description = "Retrieves prospectus details by prospectus ID."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Prospectus retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Prospectus not found"
        )
    })
    @GetMapping("/{prospectusId}")
    public ResponseEntity<ApiResponse<Prospectus>> getProspectusById(@PathVariable String prospectusId) {
        try {
            Prospectus prospectus = prospectusService.getProspectusById(prospectusId);
            return ResponseEntity.ok(ApiResponse.success(prospectus));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while retrieving the prospectus."));
        }
    }

    /**
     * Delete prospectus
     * 
     * <p>Deletes a prospectus and removes all associated files.
     * 
     * @param prospectusId Prospectus ID to delete
     * @return Success response
     */
    @Operation(
        summary = "Delete prospectus",
        description = "Deletes a prospectus and removes all associated files."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Prospectus deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Prospectus not found"
        )
    })
    @DeleteMapping("/{prospectusId}")
    public ResponseEntity<ApiResponse<Void>> deleteProspectus(@PathVariable String prospectusId) {
        try {
            prospectusService.deleteProspectus(prospectusId);
            return ResponseEntity.ok(ApiResponse.success("Prospectus deleted successfully", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while deleting the prospectus."));
        }
    }
}

