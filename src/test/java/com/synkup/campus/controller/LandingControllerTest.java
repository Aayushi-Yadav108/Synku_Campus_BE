package com.synkup.campus.controller;

import com.synkup.campus.dto.response.CampusLandingPageResponse;
import com.synkup.campus.service.LandingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LandingController.class)
class LandingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LandingService landingService;

    private CampusLandingPageResponse.HeroSection heroSection;
    private Page<CampusLandingPageResponse.RisingStarResponse> risingStarsPage;

    @BeforeEach
    void setUp() {
        heroSection = CampusLandingPageResponse.HeroSection.builder()
                .campusName("Test Campus")
                .tagline("Shaping the Future")
                .build();

        CampusLandingPageResponse.RisingStarResponse star = 
                CampusLandingPageResponse.RisingStarResponse.builder()
                        .id("student1")
                        .studentName("John Doe")
                        .batch("2024")
                        .build();

        risingStarsPage = new PageImpl<>(
                List.of(star),
                PageRequest.of(0, 8),
                1
        );
    }

    @Test
    void testGetHeroSection_Success() throws Exception {
        when(landingService.getHeroSection("campus123")).thenReturn(heroSection);

        mockMvc.perform(get("/api/public/landing/campus/campus123/hero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.campusName").value("Test Campus"));
    }

    @Test
    void testGetRisingStars_Success() throws Exception {
        when(landingService.getRisingStars(anyString(), any()))
                .thenReturn(risingStarsPage);

        mockMvc.perform(get("/api/public/landing/campus/campus123/rising-stars")
                        .param("page", "0")
                        .param("size", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void testGetCourses_WithPagination() throws Exception {
        CampusLandingPageResponse.CourseCardResponse course = 
                CampusLandingPageResponse.CourseCardResponse.builder()
                        .id("course1")
                        .courseName("BCA")
                        .totalSeats(30)
                        .build();

        Page<CampusLandingPageResponse.CourseCardResponse> coursesPage = 
                new PageImpl<>(List.of(course), PageRequest.of(0, 4), 1);

        when(landingService.getCourses(anyString(), any())).thenReturn(coursesPage);

        mockMvc.perform(get("/api/public/landing/campus/campus123/courses")
                        .param("page", "0")
                        .param("size", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content[0].courseName").value("BCA"));
    }
}

