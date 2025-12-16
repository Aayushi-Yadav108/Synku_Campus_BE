package com.synkup.campus.service;

import com.synkup.campus.dto.request.CampusRegistrationRequest;
import com.synkup.campus.model.Campus;
import com.synkup.campus.repository.CampusRepository;
import com.synkup.campus.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampusService {

    private final CampusRepository campusRepository;
    private final FileStorageService fileStorageService;
    private final EmailValidator emailValidator;
    private final UrlValidator urlValidator;
    private final PhoneValidator phoneValidator;
    private final CampusNameValidator campusNameValidator;
    private final AdminNameValidator adminNameValidator;

    @Transactional
    public Campus registerCampus(String userId, CampusRegistrationRequest request) throws Exception {
        // Check for duplicate registration
        if (campusRepository.findByUserId(userId).isPresent()) {
            throw new IllegalStateException("Campus already registered for this user");
        }

        // Validate Campus Name
        CampusNameValidator.ValidationResult campusNameValidation = campusNameValidator.validate(request.getCampusName());
        if (!campusNameValidation.isValid()) {
            throw new IllegalArgumentException(campusNameValidation.getMessage());
        }

        // Validate Photo (handled in FileStorageService, but check for null)
        if (request.getPhoto() == null || request.getPhoto().isEmpty()) {
            throw new IllegalArgumentException("Campus identification photo is mandatory. Please upload an image.");
        }

        // Validate Campus Rank
        if (request.getCampusRank() == null) {
            throw new IllegalArgumentException("Campus Rank must be selected. Please choose a rank from the dropdown.");
        }

        // Validate Admin Name
        AdminNameValidator.ValidationResult adminNameValidation = adminNameValidator.validate(request.getAdminName());
        if (!adminNameValidation.isValid()) {
            throw new IllegalArgumentException(adminNameValidation.getMessage());
        }

        // Validate Admin Email
        EmailValidator.ValidationResult emailValidation = emailValidator.validate(request.getAdminEmail());
        if (!emailValidation.isValid()) {
            String message = emailValidation.getMessage();
            if (message.contains("Invalid email format")) {
                throw new IllegalArgumentException("Invalid email format. Please use a valid email address (e.g., name@example.com).");
            }
            throw new IllegalArgumentException("Valid email address is required for communication.");
        }

        // Validate Admin Phone (optional)
        if (request.getAdminPhone() != null && !request.getAdminPhone().trim().isEmpty()) {
            PhoneValidator.ValidationResult phoneValidation = phoneValidator.validate(request.getAdminPhone());
            if (!phoneValidation.isValid()) {
                throw new IllegalArgumentException(phoneValidation.getMessage());
            }
        }

        // Validate Campus Website URL (optional)
        String normalizedUrl = null;
        if (request.getCampusWebsiteUrl() != null && !request.getCampusWebsiteUrl().trim().isEmpty()) {
            UrlValidator.ValidationResult urlValidation = urlValidator.validate(request.getCampusWebsiteUrl());
            if (!urlValidation.isValid()) {
                throw new IllegalArgumentException(urlValidation.getMessage());
            }
            normalizedUrl = urlValidator.normalizeUrl(request.getCampusWebsiteUrl());
        }

        // Check for duplicate campus by name and email
        List<Campus> existingCampuses = campusRepository.findByCampusNameContaining(request.getCampusName());
        for (Campus existing : existingCampuses) {
            if (existing.getCampusName().equalsIgnoreCase(request.getCampusName()) && 
                existing.getAdminEmail().equalsIgnoreCase(request.getAdminEmail())) {
                throw new IllegalStateException(
                    "A campus with similar details already exists in the system. " +
                    "Please review your existing registration or contact support for manual verification.");
            }
        }

        // Upload photo (this will also validate file type, size, and dimensions)
        String photoUrl;
        try {
            photoUrl = fileStorageService.storeImage(request.getPhoto(), "campus");
        } catch (IllegalArgumentException e) {
            // Re-throw with the same message for proper error handling
            throw e;
        } catch (Exception e) {
            log.error("Error uploading campus photo: {}", e.getMessage());
            throw new IllegalArgumentException("Image upload failed. Please try again or contact support if the problem persists.");
        }

        // Generate unique campus ID
        String campusId = "CAMPUS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Campus campus = Campus.builder()
                .campusId(campusId)
                .userId(userId)
                .campusName(request.getCampusName().trim())
                .photoUrl(photoUrl)
                .campusRank(request.getCampusRank())
                .adminName(request.getAdminName().trim())
                .adminEmail(request.getAdminEmail().toLowerCase().trim())
                .adminPhone(request.getAdminPhone() != null ? request.getAdminPhone().trim() : null)
                .adminDepartment(request.getAdminDepartment() != null ? request.getAdminDepartment().trim() : null)
                .adminDesignation(request.getAdminDesignation() != null ? request.getAdminDesignation().trim() : null)
                .campusWebsiteUrl(normalizedUrl)
                .aboutCampus(request.getAboutCampus() != null ? request.getAboutCampus().trim() : null)
                .campusAddress(request.getCampusAddress() != null ? request.getCampusAddress().trim() : null)
                .isPublic(true)
                .build();

        try {
            Campus savedCampus = campusRepository.save(campus);
            log.info("Campus registered successfully: {} with ID: {}", savedCampus.getCampusName(), savedCampus.getCampusId());
            return savedCampus;
        } catch (Exception e) {
            log.error("Error saving campus registration: {}", e.getMessage());
            throw new IllegalStateException(
                "We're experiencing technical difficulties. Please try again later. " +
                "If the problem persists, please contact support with reference: " + UUID.randomUUID().toString().substring(0, 8));
        }
    }

    public Campus getCampusByUserId(String userId) {
        return campusRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Campus not found"));
    }

    public Campus getCampusById(String campusId) {
        return campusRepository.findById(campusId)
                .orElseThrow(() -> new IllegalArgumentException("Campus not found"));
    }

    @Transactional
    public Campus updateCampusProfile(String userId, com.synkup.campus.dto.request.CampusProfileUpdateRequest request) throws Exception {
        Campus existingCampus = getCampusByUserId(userId);
        
        if (!existingCampus.getUserId().equals(userId)) {
            throw new IllegalAccessException("Not authorized to update this campus");
        }

        // Validate and update Campus Name (mandatory)
        if (request.getCampusName() != null && !request.getCampusName().trim().isEmpty()) {
            CampusNameValidator.ValidationResult campusNameValidation = campusNameValidator.validate(request.getCampusName());
            if (!campusNameValidation.isValid()) {
                throw new IllegalArgumentException(campusNameValidation.getMessage());
            }
            existingCampus.setCampusName(request.getCampusName().trim());
        } else {
            throw new IllegalArgumentException("Campus Name is required");
        }

        // Update Campus Rank (optional)
        if (request.getCampusRank() != null) {
            existingCampus.setCampusRank(request.getCampusRank());
        }

        // Update Photo (optional - only if provided)
        if (request.getPhoto() != null && !request.getPhoto().isEmpty()) {
            try {
                // Delete old photo if exists
                if (existingCampus.getPhotoUrl() != null) {
                    fileStorageService.deleteFile(existingCampus.getPhotoUrl());
                }
                // Upload new photo
                String newPhotoUrl = fileStorageService.storeImage(request.getPhoto(), "campus");
                existingCampus.setPhotoUrl(newPhotoUrl);
            } catch (IllegalArgumentException e) {
                throw e; // Re-throw validation errors
            } catch (Exception e) {
                log.error("Error updating campus photo: {}", e.getMessage());
                throw new IllegalArgumentException("Image upload failed. Please try again.");
            }
        }

        // Validate and update Admin Name (mandatory)
        if (request.getAdminName() != null && !request.getAdminName().trim().isEmpty()) {
            AdminNameValidator.ValidationResult adminNameValidation = adminNameValidator.validate(request.getAdminName());
            if (!adminNameValidation.isValid()) {
                throw new IllegalArgumentException(adminNameValidation.getMessage());
            }
            existingCampus.setAdminName(request.getAdminName().trim());
        } else {
            throw new IllegalArgumentException("Admin Name is required");
        }

        // Validate and update Admin Email (mandatory)
        if (request.getAdminEmail() != null && !request.getAdminEmail().trim().isEmpty()) {
            EmailValidator.ValidationResult emailValidation = emailValidator.validate(request.getAdminEmail());
            if (!emailValidation.isValid()) {
                String message = emailValidation.getMessage();
                if (message.contains("Invalid email format")) {
                    throw new IllegalArgumentException("Invalid email format. Please use a valid email address (e.g., name@example.com).");
                }
                throw new IllegalArgumentException("Valid email address is required for communication.");
            }
            existingCampus.setAdminEmail(request.getAdminEmail().toLowerCase().trim());
        } else {
            throw new IllegalArgumentException("Admin Email is required");
        }

        // Validate and update Admin Phone (optional)
        if (request.getAdminPhone() != null && !request.getAdminPhone().trim().isEmpty()) {
            PhoneValidator.ValidationResult phoneValidation = phoneValidator.validate(request.getAdminPhone());
            if (!phoneValidation.isValid()) {
                throw new IllegalArgumentException(phoneValidation.getMessage());
            }
            existingCampus.setAdminPhone(request.getAdminPhone().trim());
        } else {
            existingCampus.setAdminPhone(null); // Allow clearing optional field
        }

        // Update Admin Department (optional)
        existingCampus.setAdminDepartment(
            request.getAdminDepartment() != null ? request.getAdminDepartment().trim() : null);

        // Update Admin Designation (optional)
        existingCampus.setAdminDesignation(
            request.getAdminDesignation() != null ? request.getAdminDesignation().trim() : null);

        // Validate and update Campus Website URL (optional)
        if (request.getCampusWebsiteUrl() != null && !request.getCampusWebsiteUrl().trim().isEmpty()) {
            UrlValidator.ValidationResult urlValidation = urlValidator.validate(request.getCampusWebsiteUrl());
            if (!urlValidation.isValid()) {
                throw new IllegalArgumentException(urlValidation.getMessage());
            }
            existingCampus.setCampusWebsiteUrl(urlValidator.normalizeUrl(request.getCampusWebsiteUrl()));
        } else {
            existingCampus.setCampusWebsiteUrl(null);
        }

        // Validate and update Other Website URL (optional)
        if (request.getOtherWebsiteUrl() != null && !request.getOtherWebsiteUrl().trim().isEmpty()) {
            UrlValidator.ValidationResult urlValidation = urlValidator.validate(request.getOtherWebsiteUrl());
            if (!urlValidation.isValid()) {
                throw new IllegalArgumentException(urlValidation.getMessage());
            }
            existingCampus.setOtherWebsiteUrl(urlValidator.normalizeUrl(request.getOtherWebsiteUrl()));
        } else {
            existingCampus.setOtherWebsiteUrl(null);
        }

        // Update About Campus (optional)
        existingCampus.setAboutCampus(
            request.getAboutCampus() != null ? request.getAboutCampus().trim() : null);

        // Update Campus Address (optional)
        existingCampus.setCampusAddress(
            request.getCampusAddress() != null ? request.getCampusAddress().trim() : null);

        // Update Campus Tagline (optional)
        existingCampus.setCampusTagline(
            request.getCampusTagline() != null ? request.getCampusTagline().trim() : null);

        // Update Research Info (optional)
        existingCampus.setResearchInfo(
            request.getResearchInfo() != null ? request.getResearchInfo().trim() : null);

        Campus updatedCampus = campusRepository.save(existingCampus);
        log.info("Campus profile updated successfully: {} (User ID: {})", updatedCampus.getCampusName(), userId);
        return updatedCampus;
    }

    // Keep old method for backward compatibility (deprecated)
    @Deprecated
    public Campus updateCampus(String userId, Campus campus) throws Exception {
        Campus existingCampus = getCampusByUserId(userId);
        
        if (!existingCampus.getUserId().equals(userId)) {
            throw new IllegalAccessException("Not authorized to update this campus");
        }

        // Update fields
        if (campus.getCampusName() != null) {
            existingCampus.setCampusName(campus.getCampusName());
        }
        if (campus.getCampusRank() != null) {
            existingCampus.setCampusRank(campus.getCampusRank());
        }
        if (campus.getAdminName() != null) {
            existingCampus.setAdminName(campus.getAdminName());
        }
        if (campus.getAdminEmail() != null) {
            EmailValidator.ValidationResult emailValidation = emailValidator.validate(campus.getAdminEmail());
            if (!emailValidation.isValid()) {
                throw new IllegalArgumentException(emailValidation.getMessage());
            }
            existingCampus.setAdminEmail(campus.getAdminEmail());
        }
        if (campus.getAdminPhone() != null) {
            existingCampus.setAdminPhone(campus.getAdminPhone());
        }
        if (campus.getAdminDepartment() != null) {
            existingCampus.setAdminDepartment(campus.getAdminDepartment());
        }
        if (campus.getAdminDesignation() != null) {
            existingCampus.setAdminDesignation(campus.getAdminDesignation());
        }
        if (campus.getCampusWebsiteUrl() != null) {
            existingCampus.setCampusWebsiteUrl(campus.getCampusWebsiteUrl());
        }
        if (campus.getAboutCampus() != null) {
            existingCampus.setAboutCampus(campus.getAboutCampus());
        }
        if (campus.getCampusAddress() != null) {
            existingCampus.setCampusAddress(campus.getCampusAddress());
        }
        if (campus.getCampusTagline() != null) {
            existingCampus.setCampusTagline(campus.getCampusTagline());
        }
        if (campus.getResearchInfo() != null) {
            existingCampus.setResearchInfo(campus.getResearchInfo());
        }

        return campusRepository.save(existingCampus);
    }

    public List<Campus> searchCampuses(String query) {
        return campusRepository.findByCampusNameContaining(query);
    }

    public List<Campus> getPublicCampuses() {
        return campusRepository.findByIsPublicTrue();
    }

    @Transactional
    public Campus removeCampusImage(String userId) {
        Campus campus = getCampusByUserId(userId);
        
        if (campus.getPhotoUrl() != null) {
            // Delete file from storage
            fileStorageService.deleteFile(campus.getPhotoUrl());
            campus.setPhotoUrl(null);
            campus = campusRepository.save(campus);
            log.info("Campus image removed successfully for campus: {}", campus.getCampusName());
        }
        
        return campus;
    }
}

