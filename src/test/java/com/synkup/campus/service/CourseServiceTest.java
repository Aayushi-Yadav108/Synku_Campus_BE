package com.synkup.campus.service;

import com.synkup.campus.dto.request.CourseRequest;
import com.synkup.campus.model.Course;
import com.synkup.campus.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private CourseRequest request;
    private Course testCourse;

    @BeforeEach
    void setUp() {
        request = new CourseRequest();
        request.setCourseName("BCA");
        request.setFullCourseTitle("Bachelor of Computer Applications");
        request.setDuration(3);
        request.setTotalSeats(30);

        testCourse = Course.builder()
                .id("course123")
                .courseName("BCA")
                .fullCourseTitle("Bachelor of Computer Applications")
                .duration(3)
                .totalSeats(30)
                .availableSeats(30)
                .campusId("campus123")
                .build();
    }

    @Test
    void testAddCourse_Success() {
        when(courseRepository.findByCampusIdAndCourseNameContainingIgnoreCase(anyString(), anyString()))
                .thenReturn(List.of());
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        Course result = courseService.addCourse("campus123", request);

        assertNotNull(result);
        assertEquals("BCA", result.getCourseName());
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void testAddCourse_DuplicateName() {
        when(courseRepository.findByCampusIdAndCourseNameContainingIgnoreCase(anyString(), anyString()))
                .thenReturn(List.of(testCourse));

        assertThrows(IllegalStateException.class, () -> {
            courseService.addCourse("campus123", request);
        });
    }

    @Test
    void testGetCoursesByCampus() {
        when(courseRepository.findByCampusId("campus123")).thenReturn(List.of(testCourse));

        List<Course> result = courseService.getCoursesByCampus("campus123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("BCA", result.get(0).getCourseName());
    }

    @Test
    void testCourseNameExists_Exists() {
        when(courseRepository.findByCampusIdAndCourseNameContainingIgnoreCase("campus123", "BCA"))
                .thenReturn(List.of(testCourse));

        boolean exists = courseService.courseNameExists("campus123", "BCA");

        assertTrue(exists);
    }

    @Test
    void testCourseNameExists_NotExists() {
        when(courseRepository.findByCampusIdAndCourseNameContainingIgnoreCase("campus123", "MCA"))
                .thenReturn(List.of());

        boolean exists = courseService.courseNameExists("campus123", "MCA");

        assertFalse(exists);
    }
}

