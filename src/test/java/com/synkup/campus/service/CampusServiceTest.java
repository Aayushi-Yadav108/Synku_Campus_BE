package com.synkup.campus.service;

import com.synkup.campus.dto.request.CampusRegistrationRequest;
import com.synkup.campus.model.Campus;
import com.synkup.campus.model.enums.CampusRank;
import com.synkup.campus.repository.CampusRepository;
import com.synkup.campus.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CampusServiceTest {

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private EmailValidator emailValidator;

    @Mock
    private UrlValidator urlValidator;

    @Mock
    private PhoneValidator phoneValidator;

    @Mock
    private CampusNameValidator campusNameValidator;

    @Mock
    private AdminNameValidator adminNameValidator;

    @InjectMocks
    private CampusService campusService;

    private CampusRegistrationRequest request;
    private MultipartFile testImage;
    private Campus testCampus;

    @BeforeEach
    void setUp() {
        request = new CampusRegistrationRequest();
        request.setCampusName("Test Campus");
        request.setCampusRank(CampusRank.TIER_1);
        request.setAdminName("Admin Name");
        request.setAdminEmail("admin@test.com");
        request.setAdminPhone("+919876543210");

        testImage = new MockMultipartFile(
                "photo",
                "test.jpg",
                "image/jpeg",
                "test content".getBytes()
        );
        request.setPhoto(testImage);

        testCampus = Campus.builder()
                .id("campus123")
                .campusId("CAMPUS-001")
                .campusName("Test Campus")
                .build();
    }

    @Test
    void testRegisterCampus_Success() throws Exception {
        when(campusRepository.findByUserId(anyString())).thenReturn(Optional.empty());
        when(campusNameValidator.validate(anyString()))
                .thenReturn(CampusNameValidator.ValidationResult.valid());
        when(adminNameValidator.validate(anyString()))
                .thenReturn(AdminNameValidator.ValidationResult.valid());
        when(emailValidator.validate(anyString()))
                .thenReturn(EmailValidator.ValidationResult.valid());
        when(phoneValidator.validate(anyString()))
                .thenReturn(PhoneValidator.ValidationResult.valid());
        when(campusRepository.findByCampusNameContaining(anyString())).thenReturn(List.of());
        when(fileStorageService.storeImage(any(), anyString())).thenReturn("http://example.com/photo.jpg");
        when(campusRepository.save(any(Campus.class))).thenReturn(testCampus);

        Campus result = campusService.registerCampus("user123", request);

        assertNotNull(result);
        assertEquals("Test Campus", result.getCampusName());
        verify(campusRepository, times(1)).save(any(Campus.class));
    }

    @Test
    void testRegisterCampus_DuplicateUser() {
        when(campusRepository.findByUserId(anyString())).thenReturn(Optional.of(testCampus));

        assertThrows(IllegalStateException.class, () -> {
            campusService.registerCampus("user123", request);
        });
    }

    @Test
    void testRegisterCampus_InvalidCampusName() {
        when(campusRepository.findByUserId(anyString())).thenReturn(Optional.empty());
        when(campusNameValidator.validate(anyString()))
                .thenReturn(CampusNameValidator.ValidationResult.invalid("Invalid name"));

        assertThrows(IllegalArgumentException.class, () -> {
            campusService.registerCampus("user123", request);
        });
    }

    @Test
    void testRegisterCampus_MissingPhoto() {
        request.setPhoto(null);
        when(campusRepository.findByUserId(anyString())).thenReturn(Optional.empty());
        when(campusNameValidator.validate(anyString()))
                .thenReturn(CampusNameValidator.ValidationResult.valid());

        assertThrows(IllegalArgumentException.class, () -> {
            campusService.registerCampus("user123", request);
        });
    }
}

