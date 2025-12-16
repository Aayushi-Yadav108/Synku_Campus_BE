package com.synkup.campus.service;

import com.synkup.campus.dto.request.CourseRequest;
import com.synkup.campus.model.Course;
import com.synkup.campus.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {

    private final CourseRepository courseRepository;

    @Transactional
    public Course addCourse(String campusId, CourseRequest request) {
        // Check for duplicate course name within the same campus
        List<Course> existingCourses = courseRepository.findByCampusId(campusId);
        boolean duplicateExists = existingCourses.stream()
                .anyMatch(c -> c.getCourseName().equalsIgnoreCase(request.getCourseName()));
        
        if (duplicateExists) {
            throw new IllegalStateException(
                "A course with the name '" + request.getCourseName() + "' already exists. " +
                "Please use a different course name.");
        }

        // Validate course name format (uppercase for consistency)
        String courseName = request.getCourseName().toUpperCase().trim();
        
        // Validate full course title
        String fullTitle = request.getFullCourseTitle().trim();
        
        Course course = Course.builder()
                .campusId(campusId)
                .courseName(courseName)
                .fullCourseTitle(fullTitle)
                .duration(request.getDuration())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getTotalSeats()) // Initially all seats are available
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .build();

        Course savedCourse = courseRepository.save(course);
        log.info("Course added successfully: {} for campus: {}", courseName, campusId);
        return savedCourse;
    }

    public List<Course> getCoursesByCampus(String campusId) {
        List<Course> courses = courseRepository.findByCampusId(campusId);
        // Sort by course name for better display
        return courses.stream()
                .sorted((a, b) -> a.getCourseName().compareToIgnoreCase(b.getCourseName()))
                .toList();
    }

    public Course getCourseById(String courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
    }

    @Transactional
    public Course updateCourse(String courseId, CourseRequest request) {
        Course course = getCourseById(courseId);
        
        // Check for duplicate course name (excluding current course)
        List<Course> existingCourses = courseRepository.findByCampusId(course.getCampusId());
        boolean duplicateExists = existingCourses.stream()
                .anyMatch(c -> !c.getId().equals(courseId) && 
                             c.getCourseName().equalsIgnoreCase(request.getCourseName()));
        
        if (duplicateExists) {
            throw new IllegalStateException(
                "A course with the name '" + request.getCourseName() + "' already exists. " +
                "Please use a different course name.");
        }
        
        // Update course name (uppercase for consistency)
        course.setCourseName(request.getCourseName().toUpperCase().trim());
        course.setFullCourseTitle(request.getFullCourseTitle().trim());
        course.setDuration(request.getDuration());
        
        // Update seats - adjust available seats if total seats changed
        int seatDifference = request.getTotalSeats() - course.getTotalSeats();
        course.setTotalSeats(request.getTotalSeats());
        course.setAvailableSeats(Math.max(0, course.getAvailableSeats() + seatDifference));
        
        // Ensure available seats don't exceed total seats
        if (course.getAvailableSeats() > course.getTotalSeats()) {
            course.setAvailableSeats(course.getTotalSeats());
        }
        
        if (request.getDescription() != null) {
            course.setDescription(request.getDescription().trim());
        }

        Course updatedCourse = courseRepository.save(course);
        log.info("Course updated successfully: {} (ID: {})", updatedCourse.getCourseName(), courseId);
        return updatedCourse;
    }

    @Transactional
    public void deleteCourse(String courseId) {
        Course course = getCourseById(courseId);
        courseRepository.delete(course);
        log.info("Course deleted successfully: {} (ID: {})", course.getCourseName(), courseId);
    }

    public boolean courseNameExists(String campusId, String courseName) {
        List<Course> courses = courseRepository.findByCampusId(campusId);
        return courses.stream()
                .anyMatch(c -> c.getCourseName().equalsIgnoreCase(courseName));
    }
}

