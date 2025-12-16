package com.synkup.campus.controller;

import com.synkup.campus.dto.request.CourseRequest;
import com.synkup.campus.model.Campus;
import com.synkup.campus.model.Course;
import com.synkup.campus.service.CampusService;
import com.synkup.campus.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService courseService;

    @MockBean
    private CampusService campusService;

    private Course testCourse;
    private Campus testCampus;

    @BeforeEach
    void setUp() {
        testCampus = Campus.builder()
                .id("campus123")
                .campusId("CAMPUS-001")
                .campusName("Test Campus")
                .build();

        testCourse = Course.builder()
                .id("course123")
                .courseName("BCA")
                .fullCourseTitle("Bachelor of Computer Applications")
                .duration(3)
                .totalSeats(30)
                .availableSeats(25)
                .campusId("campus123")
                .build();
    }

    @Test
    void testAddCourse_Success() throws Exception {
        CourseRequest request = new CourseRequest();
        request.setCourseName("BCA");
        request.setFullCourseTitle("Bachelor of Computer Applications");
        request.setDuration(3);
        request.setTotalSeats(30);

        when(campusService.getCampusByUserId("user123")).thenReturn(testCampus);
        when(courseService.addCourse(anyString(), any(CourseRequest.class))).thenReturn(testCourse);

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseName\":\"BCA\",\"fullCourseTitle\":\"Bachelor of Computer Applications\",\"duration\":3,\"totalSeats\":30}")
                        .header("X-User-Id", "user123"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.courseName").value("BCA"));
    }

    @Test
    void testGetCourses_Success() throws Exception {
        when(campusService.getCampusByUserId("user123")).thenReturn(testCampus);
        when(courseService.getCoursesByCampus("campus123")).thenReturn(List.of(testCourse));

        mockMvc.perform(get("/api/courses")
                        .header("X-User-Id", "user123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testCheckCourseNameExists_Exists() throws Exception {
        when(campusService.getCampusByUserId("user123")).thenReturn(testCampus);
        when(courseService.courseNameExists("campus123", "BCA")).thenReturn(true);

        mockMvc.perform(get("/api/courses/check-name")
                        .param("courseName", "BCA")
                        .header("X-User-Id", "user123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }
}

