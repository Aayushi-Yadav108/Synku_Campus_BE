package com.synkup.campus.service;

import com.synkup.campus.dto.request.FacultyRequest;
import com.synkup.campus.model.Faculty;
import com.synkup.campus.repository.FacultyRepository;
import com.synkup.campus.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FacultyService {

    private final FacultyRepository facultyRepository;
    private final FileStorageService fileStorageService;
    private final EmailValidator emailValidator;
    private final AdminNameValidator adminNameValidator;
    private final DateOfBirthValidator dateOfBirthValidator;
    private final PhoneValidator phoneValidator;

    @Transactional
    public Faculty addFaculty(String campusId, FacultyRequest request) throws Exception {
        // Validate Full Name (mandatory, alphabetic)
        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full Name is required");
        }
        AdminNameValidator.ValidationResult nameValidation = adminNameValidator.validate(request.getFullName());
        if (!nameValidation.isValid()) {
            throw new IllegalArgumentException(nameValidation.getMessage());
        }

        // Validate Email (mandatory)
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        EmailValidator.ValidationResult emailValidation = emailValidator.validate(request.getEmail());
        if (!emailValidation.isValid()) {
            String message = emailValidation.getMessage();
            if (message.contains("Invalid email format")) {
                throw new IllegalArgumentException("Invalid email format. Please use a valid email address (e.g., name@example.com).");
            }
            throw new IllegalArgumentException(message);
        }

        // Check for duplicate email within the same campus
        List<Faculty> existingFaculties = facultyRepository.findByCampusId(campusId);
        boolean duplicateEmail = existingFaculties.stream()
                .anyMatch(f -> f.getEmail().equalsIgnoreCase(request.getEmail()));
        
        if (duplicateEmail) {
            throw new IllegalStateException(
                "A faculty member with this email already exists in your campus. " +
                "Please use a different email address.");
        }

        // Validate Date of Birth (mandatory, age restrictions)
        if (request.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of Birth is required");
        }
        DateOfBirthValidator.ValidationResult dobValidation = dateOfBirthValidator.validate(request.getDateOfBirth());
        if (!dobValidation.isValid()) {
            throw new IllegalArgumentException(dobValidation.getMessage());
        }

        // Validate Designation (mandatory)
        if (request.getDesignation() == null) {
            throw new IllegalArgumentException("Designation is required");
        }

        // Validate Phone Number (optional)
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty()) {
            PhoneValidator.ValidationResult phoneValidation = phoneValidator.validate(request.getPhoneNumber());
            if (!phoneValidation.isValid()) {
                throw new IllegalArgumentException(phoneValidation.getMessage());
            }
        }

        // Upload photo if provided (optional)
        String photoUrl = null;
        if (request.getPhoto() != null && !request.getPhoto().isEmpty()) {
            try {
                photoUrl = fileStorageService.storeImage(request.getPhoto(), "faculty");
            } catch (IllegalArgumentException e) {
                // Re-throw validation errors
                throw e;
            } catch (Exception e) {
                log.error("Error uploading faculty photo: {}", e.getMessage());
                throw new IllegalArgumentException("Image upload failed. Please try again or contact support if the problem persists.");
            }
        }

        // Process certificates list (can be null or empty)
        List<String> certificates = new ArrayList<>();
        if (request.getCertificates() != null && !request.getCertificates().isEmpty()) {
            certificates = request.getCertificates().stream()
                    .filter(cert -> cert != null && !cert.trim().isEmpty())
                    .map(String::trim)
                    .toList();
        }

        Faculty faculty = Faculty.builder()
                .campusId(campusId)
                .email(request.getEmail().toLowerCase().trim())
                .fullName(request.getFullName().trim())
                .dateOfBirth(request.getDateOfBirth())
                .photoUrl(photoUrl)
                .designation(request.getDesignation())
                .department(request.getDepartment() != null ? request.getDepartment().trim() : null)
                .specialization(request.getSpecialization() != null ? request.getSpecialization().trim() : null)
                .yearsOfExperience(request.getYearsOfExperience())
                .qualifications(request.getQualifications() != null ? request.getQualifications().trim() : null)
                .certificates(certificates)
                .phoneNumber(request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null)
                .build();

        Faculty savedFaculty = facultyRepository.save(faculty);
        log.info("Faculty added successfully: {} ({}) for campus: {}", 
                savedFaculty.getFullName(), savedFaculty.getEmail(), campusId);
        return savedFaculty;
    }

    public List<Faculty> getFacultiesByCampus(String campusId) {
        List<Faculty> faculties = facultyRepository.findByCampusId(campusId);
        // Sort by name for better display
        return faculties.stream()
                .sorted((a, b) -> a.getFullName().compareToIgnoreCase(b.getFullName()))
                .toList();
    }

    public Faculty getFacultyById(String facultyId) {
        return facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));
    }

    /**
     * Get detailed faculty profile with formatted display fields
     */
    public com.synkup.campus.dto.response.FacultyProfileResponse getFacultyProfileById(String facultyId) {
        Faculty faculty = getFacultyById(facultyId);
        return buildFacultyProfileResponse(faculty);
    }

    /**
     * Build FacultyProfileResponse from Faculty entity
     */
    private com.synkup.campus.dto.response.FacultyProfileResponse buildFacultyProfileResponse(Faculty faculty) {
        // Format designation display
        String designationDisplay = formatDesignation(faculty.getDesignation());
        
        // Format experience display
        String experienceDisplay = formatExperience(faculty.getYearsOfExperience());
        
        return com.synkup.campus.dto.response.FacultyProfileResponse.builder()
                .id(faculty.getId())
                .fullName(faculty.getFullName())
                .photoUrl(faculty.getPhotoUrl())
                .designation(faculty.getDesignation())
                .designationDisplay(designationDisplay)
                .department(faculty.getDepartment())
                .specialization(faculty.getSpecialization())
                .qualifications(faculty.getQualifications())
                .yearsOfExperience(faculty.getYearsOfExperience())
                .experienceDisplay(experienceDisplay)
                .certificates(faculty.getCertificates() != null ? faculty.getCertificates() : List.of())
                .email(faculty.getEmail())
                .phoneNumber(faculty.getPhoneNumber())
                .dateOfBirth(faculty.getDateOfBirth())
                .campusId(faculty.getCampusId())
                .createdAt(faculty.getCreatedAt() != null ? faculty.getCreatedAt().toString() : null)
                .updatedAt(faculty.getUpdatedAt() != null ? faculty.getUpdatedAt().toString() : null)
                .build();
    }

    /**
     * Format designation enum to readable text
     */
    private String formatDesignation(com.synkup.campus.model.enums.Designation designation) {
        if (designation == null) {
            return null;
        }
        
        return switch (designation) {
            case PRINCIPAL -> "Principal";
            case PROFESSOR -> "Professor";
            case ASSOCIATE_PROFESSOR -> "Associate Professor";
            case ASSISTANT_PROFESSOR -> "Assistant Professor";
            case LECTURER -> "Lecturer";
            case HEAD_OF_DEPARTMENT -> "Head of Department";
            case DEAN -> "Dean";
            case DIRECTOR -> "Director";
        };
    }

    /**
     * Format years of experience to readable text
     */
    private String formatExperience(Integer yearsOfExperience) {
        if (yearsOfExperience == null) {
            return null;
        }
        
        if (yearsOfExperience == 0) {
            return "New faculty member";
        } else if (yearsOfExperience == 1) {
            return "1 year of teaching experience";
        } else {
            return yearsOfExperience + " years of teaching experience";
        }
    }

    @Transactional
    public Faculty updateFaculty(String facultyId, FacultyRequest request) throws Exception {
        Faculty faculty = getFacultyById(facultyId);

        // Validate and update Full Name
        if (request.getFullName() != null && !request.getFullName().trim().isEmpty()) {
            AdminNameValidator.ValidationResult nameValidation = adminNameValidator.validate(request.getFullName());
            if (!nameValidation.isValid()) {
                throw new IllegalArgumentException(nameValidation.getMessage());
            }
            faculty.setFullName(request.getFullName().trim());
        }

        // Validate and update Email
        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            if (!request.getEmail().equalsIgnoreCase(faculty.getEmail())) {
                EmailValidator.ValidationResult emailValidation = emailValidator.validate(request.getEmail());
                if (!emailValidation.isValid()) {
                    throw new IllegalArgumentException(emailValidation.getMessage());
                }
                // Check duplicate within same campus
                List<Faculty> existingFaculties = facultyRepository.findByCampusId(faculty.getCampusId());
                boolean duplicateEmail = existingFaculties.stream()
                        .anyMatch(f -> !f.getId().equals(facultyId) && 
                                     f.getEmail().equalsIgnoreCase(request.getEmail()));
                if (duplicateEmail) {
                    throw new IllegalStateException(
                        "A faculty member with this email already exists in your campus.");
                }
                faculty.setEmail(request.getEmail().toLowerCase().trim());
            }
        }

        // Validate and update Date of Birth
        if (request.getDateOfBirth() != null) {
            DateOfBirthValidator.ValidationResult dobValidation = dateOfBirthValidator.validate(request.getDateOfBirth());
            if (!dobValidation.isValid()) {
                throw new IllegalArgumentException(dobValidation.getMessage());
            }
            faculty.setDateOfBirth(request.getDateOfBirth());
        }

        // Update Photo (delete old if updating)
        if (request.getPhoto() != null && !request.getPhoto().isEmpty()) {
            try {
                // Delete old photo if exists
                if (faculty.getPhotoUrl() != null) {
                    fileStorageService.deleteFile(faculty.getPhotoUrl());
                }
                // Upload new photo
                String photoUrl = fileStorageService.storeImage(request.getPhoto(), "faculty");
                faculty.setPhotoUrl(photoUrl);
            } catch (IllegalArgumentException e) {
                throw e; // Re-throw validation errors
            } catch (Exception e) {
                log.error("Error updating faculty photo: {}", e.getMessage());
                throw new IllegalArgumentException("Image upload failed. Please try again.");
            }
        }

        // Update other fields
        if (request.getDesignation() != null) {
            faculty.setDesignation(request.getDesignation());
        }
        if (request.getDepartment() != null) {
            faculty.setDepartment(request.getDepartment().trim());
        }
        if (request.getSpecialization() != null) {
            faculty.setSpecialization(request.getSpecialization().trim());
        }
        if (request.getYearsOfExperience() != null) {
            faculty.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getQualifications() != null) {
            faculty.setQualifications(request.getQualifications().trim());
        }
        if (request.getCertificates() != null) {
            List<String> certificates = request.getCertificates().stream()
                    .filter(cert -> cert != null && !cert.trim().isEmpty())
                    .map(String::trim)
                    .toList();
            faculty.setCertificates(certificates);
        }
        if (request.getPhoneNumber() != null) {
            if (!request.getPhoneNumber().trim().isEmpty()) {
                PhoneValidator.ValidationResult phoneValidation = phoneValidator.validate(request.getPhoneNumber());
                if (!phoneValidation.isValid()) {
                    throw new IllegalArgumentException(phoneValidation.getMessage());
                }
                faculty.setPhoneNumber(request.getPhoneNumber().trim());
            } else {
                faculty.setPhoneNumber(null);
            }
        }

        Faculty updatedFaculty = facultyRepository.save(faculty);
        log.info("Faculty updated successfully: {} (ID: {})", updatedFaculty.getFullName(), facultyId);
        return updatedFaculty;
    }

    @Transactional
    public void deleteFaculty(String facultyId) {
        Faculty faculty = getFacultyById(facultyId);
        // Delete photo if exists
        if (faculty.getPhotoUrl() != null) {
            fileStorageService.deleteFile(faculty.getPhotoUrl());
        }
        facultyRepository.delete(faculty);
        log.info("Faculty deleted successfully: {} (ID: {})", faculty.getFullName(), facultyId);
    }

    /**
     * Check if email already exists for a faculty in the campus
     * Useful for real-time validation
     */
    public boolean emailExistsInCampus(String campusId, String email) {
        List<Faculty> faculties = facultyRepository.findByCampusId(campusId);
        return faculties.stream()
                .anyMatch(f -> f.getEmail().equalsIgnoreCase(email));
    }
}

