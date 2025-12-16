package com.synkup.campus.controller;

import com.synkup.campus.dto.request.CampusRegistrationRequest;
import com.synkup.campus.model.Campus;
import com.synkup.campus.model.enums.CampusRank;
import com.synkup.campus.service.CampusService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CampusController.class)
class CampusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CampusService campusService;

    private Campus testCampus;
    private MockMultipartFile testImage;

    @BeforeEach
    void setUp() {
        testCampus = Campus.builder()
                .id("campus123")
                .campusId("CAMPUS-001")
                .campusName("Test Campus")
                .campusRank(CampusRank.TIER_1)
                .adminName("Admin Name")
                .adminEmail("admin@test.com")
                .build();

        testImage = new MockMultipartFile(
                "photo",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content".getBytes()
        );
    }

    @Test
    void testRegisterCampus_Success() throws Exception {
        CampusRegistrationRequest request = new CampusRegistrationRequest();
        request.setCampusName("Test Campus");
        request.setCampusRank(CampusRank.TIER_1);
        request.setAdminName("Admin Name");
        request.setAdminEmail("admin@test.com");
        request.setPhoto(testImage);

        when(campusService.registerCampus(anyString(), any(CampusRegistrationRequest.class)))
                .thenReturn(testCampus);

        mockMvc.perform(multipart("/api/campus/register")
                        .file("photo", testImage.getBytes())
                        .param("campusName", "Test Campus")
                        .param("campusRank", "TIER_1")
                        .param("adminName", "Admin Name")
                        .param("adminEmail", "admin@test.com")
                        .header("X-User-Id", "user123"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.campusName").value("Test Campus"));
    }

    @Test
    void testGetCampusProfile_Success() throws Exception {
        when(campusService.getCampusByUserId("user123")).thenReturn(testCampus);

        mockMvc.perform(get("/api/campus/profile")
                        .header("X-User-Id", "user123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.campusName").value("Test Campus"));
    }

    @Test
    void testGetPublicCampuses_Success() throws Exception {
        when(campusService.getPublicCampuses()).thenReturn(java.util.List.of(testCampus));

        mockMvc.perform(get("/api/campus/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetCampusById_Success() throws Exception {
        when(campusService.getCampusById("campus123")).thenReturn(testCampus);

        mockMvc.perform(get("/api/campus/campus123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("campus123"));
    }
}

