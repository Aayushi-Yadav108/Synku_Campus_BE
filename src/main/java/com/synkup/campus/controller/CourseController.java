package com.synkup.campus.controller;

import com.synkup.campus.dto.request.CourseRequest;
import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.model.Course;
import com.synkup.campus.service.CampusService;
import com.synkup.campus.service.CourseService;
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
 * Manages course catalog - add, update, delete courses.
 * Course names are 2-10 chars, alphanumeric only, auto-uppercased.
 * Duplicate names aren't allowed within the same campus.
 */
@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Course", description = "Course catalog management APIs")
public class CourseController {

    private final CourseService courseService;
    private final CampusService campusService;

    /**
     * Adds a new course. Validates name (2-10 chars), duration (1-6 years), 
     * and seats (1-100). Won't let you add duplicate course names.
     * 
     * @param request course details
     * @return the created course
     */
    @Operation(
        summary = "Add a new course",
        description = "Adds a new course to the campus catalog with validation. " +
                     "Course name must be unique within the campus. Returns the created course."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Course added successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate course name"
        )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<Course>> addCourse(
            @Valid @RequestBody CourseRequest request) {
        log.debug("Received request to add course: {}", request.getCourseName());
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            log.debug("Adding course for campusId: {}, courseName: {}", campus.getId(), request.getCourseName());
            Course course = courseService.addCourse(campus.getId(), request);
            log.info("Course added successfully. CourseId: {}, CourseName: {}, CampusId: {}", 
                    course.getId(), course.getCourseName(), campus.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                        "Course '" + course.getCourseName() + "' added successfully. " +
                        "The course is now available in your course catalog.", 
                        course));
        } catch (IllegalArgumentException e) {
            log.warn("Validation error during course addition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            log.warn("Business logic error during course addition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during course addition", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while adding the course. Please try again."));
        }
    }

    /**
     * Gets all courses for your campus. Sorted alphabetically.
     * 
     * @return list of courses
     */
    @Operation(
        summary = "Get all courses",
        description = "Retrieves all courses for the campus. Returns course cards with " +
                     "course name, full title, available seats, and duration. Sorted alphabetically."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Courses retrieved successfully"
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<List<Course>>> getCourses() {
        log.debug("Received request to get all courses");
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            log.debug("Fetching courses for campusId: {}", campus.getId());
            List<Course> courses = courseService.getCoursesByCampus(campus.getId());
            log.info("Retrieved {} courses for campusId: {}", courses.size(), campus.getId());
            
            if (courses.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.success(
                    "No courses found. Click 'Add Course' to add your first course.", 
                    courses));
            }
            
            return ResponseEntity.ok(ApiResponse.success(courses));
        } catch (Exception e) {
            log.error("Error retrieving courses", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Gets a course by its ID.
     * 
     * @param courseId the course ID
     * @return course details
     */
    @Operation(
        summary = "Get course by ID",
        description = "Retrieves course details by course ID."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Course retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Course not found"
        )
    })
    @GetMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Course>> getCourseById(@PathVariable String courseId) {
        try {
            Course course = courseService.getCourseById(courseId);
            return ResponseEntity.ok(ApiResponse.success(course));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Updates course details. Validates everything and prevents duplicate names.
     * If you change total seats, available seats get adjusted automatically.
     * 
     * @param courseId course to update
     * @param request updated course data
     * @return updated course
     */
    @Operation(
        summary = "Update course",
        description = "Updates course details with validation. Prevents duplicate course names. " +
                     "Automatically adjusts available seats if total seats change."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Course updated successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate course name"
        )
    })
    @PutMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Course>> updateCourse(
            @PathVariable String courseId,
            @Valid @RequestBody CourseRequest request) {
        try {
            Course course = courseService.updateCourse(courseId, request);
            return ResponseEntity.ok(ApiResponse.success(
                "Course '" + course.getCourseName() + "' updated successfully.", 
                course));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while updating the course. Please try again."));
        }
    }

    /**
     * Deletes a course.
     * 
     * @param courseId course to delete
     */
    @Operation(
        summary = "Delete course",
        description = "Deletes a course from the campus catalog."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Course deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Course not found"
        )
    })
    @DeleteMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable String courseId) {
        try {
            courseService.deleteCourse(courseId);
            return ResponseEntity.ok(ApiResponse.success("Course deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Checks if a course name already exists. Used for real-time validation 
     * in the frontend when typing.
     * 
     * @param courseName name to check
     * @return true if exists, false otherwise
     */
    @Operation(
        summary = "Check course name exists",
        description = "Checks if a course name already exists in the campus. " +
                     "Used for real-time validation in the frontend."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Check completed successfully"
        )
    })
    @GetMapping("/check-name")
    public ResponseEntity<ApiResponse<Boolean>> checkCourseNameExists(
            @RequestParam String courseName) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            boolean exists = courseService.courseNameExists(campus.getId(), courseName);
            return ResponseEntity.ok(ApiResponse.success(exists));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

