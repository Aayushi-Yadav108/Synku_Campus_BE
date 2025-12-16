package com.synkup.campus.service;

import com.synkup.campus.dto.request.ProspectusRequest;
import com.synkup.campus.model.Course;
import com.synkup.campus.model.Prospectus;
import com.synkup.campus.model.enums.NotificationType;
import com.synkup.campus.repository.CourseRepository;
import com.synkup.campus.repository.ProspectusRepository;
import com.synkup.campus.util.DocumentValidator;
import com.synkup.campus.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProspectusService {

    private final ProspectusRepository prospectusRepository;
    private final FileStorageService fileStorageService;
    private final DocumentValidator documentValidator;
    private final CourseRepository courseRepository;
    private final NotificationService notificationService;

    @Transactional
    public Prospectus uploadProspectus(String userId, ProspectusRequest request) throws Exception {
        // Validate campus selection
        if (request.getCampusId() == null || request.getCampusId().trim().isEmpty()) {
            throw new IllegalArgumentException("Campus selection is required. Please select a campus.");
        }

        // Validate course selection
        if (request.getCourseId() == null || request.getCourseId().trim().isEmpty()) {
            throw new IllegalArgumentException("Course selection is required. Please select a course.");
        }

        // Verify course belongs to campus
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Course not found. Please select a valid course."));

        if (!course.getCampusId().equals(request.getCampusId())) {
            throw new IllegalArgumentException(
                "Selected course does not belong to the selected campus. Please verify your selections.");
        }

        // Validate files
        if (request.getFiles() == null || request.getFiles().isEmpty()) {
            throw new IllegalArgumentException("At least one file must be uploaded. Please select a file.");
        }

        // Validate and upload files
        List<String> fileUrls = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < request.getFiles().size(); i++) {
            MultipartFile file = request.getFiles().get(i);
            
            if (file == null || file.isEmpty()) {
                continue; // Skip empty files
            }

            // Validate document
            DocumentValidator.ValidationResult validation = documentValidator.validate(file);
            if (!validation.isValid()) {
                errors.add(String.format("File %d: %s", i + 1, validation.getMessage()));
                continue;
            }

            try {
                String fileUrl = fileStorageService.storeFile(file, "prospectus");
                fileUrls.add(fileUrl);
            } catch (Exception e) {
                log.error("Error uploading prospectus file {}: {}", file.getOriginalFilename(), e.getMessage());
                errors.add(String.format("File %d (%s): Upload failed. Please try again.", 
                    i + 1, file.getOriginalFilename()));
            }
        }

        // Check if at least one file was successfully uploaded
        if (fileUrls.isEmpty()) {
            String errorMessage = errors.isEmpty() 
                ? "No valid files were uploaded. Please check your file selections."
                : "File upload failed:\n" + String.join("\n", errors);
            throw new IllegalArgumentException(errorMessage);
        }

        // If there were some errors but at least one file succeeded, log warnings
        if (!errors.isEmpty()) {
            log.warn("Some files failed to upload: {}", String.join(", ", errors));
        }

        // Check for existing prospectus for this campus-course combination
        List<Prospectus> existingProspectuses = prospectusRepository
                .findByCampusIdAndCourseId(request.getCampusId(), request.getCourseId());
        
        String version = "1.0";
        if (!existingProspectuses.isEmpty()) {
            // Increment version
            Prospectus latest = existingProspectuses.stream()
                    .max((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                    .orElse(null);
            
            if (latest != null && latest.getVersion() != null) {
                try {
                    double currentVersion = Double.parseDouble(latest.getVersion());
                    version = String.format("%.1f", currentVersion + 0.1);
                } catch (NumberFormatException e) {
                    version = "1.0";
                }
            }
        }

        Prospectus prospectus = Prospectus.builder()
                .campusId(request.getCampusId())
                .courseId(request.getCourseId())
                .fileUrls(fileUrls)
                .version(version)
                .build();

        Prospectus savedProspectus = prospectusRepository.save(prospectus);

        // Create notification
        try {
            String courseName = course.getCourseName();
            notificationService.createNotification(
                    userId,
                    request.getCampusId(),
                    NotificationType.NEW_ANNOUNCEMENT,
                    "Prospectus Uploaded",
                    String.format("Prospectus for %s (%s) has been uploaded successfully.", 
                        courseName, course.getFullCourseTitle()),
                    savedProspectus.getId(),
                    null,
                    null
            );
        } catch (Exception e) {
            log.warn("Failed to create notification for prospectus upload: {}", e.getMessage());
        }

        log.info("Prospectus uploaded successfully: {} files for course {} in campus {}", 
                fileUrls.size(), request.getCourseId(), request.getCampusId());
        
        return savedProspectus;
    }

    public List<Prospectus> getProspectusesByCampus(String campusId) {
        return prospectusRepository.findByCampusIdOrderByCreatedAtDesc(campusId);
    }

    public List<Prospectus> getProspectusesByCourse(String courseId) {
        return prospectusRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    public Prospectus getProspectusById(String prospectusId) {
        return prospectusRepository.findById(prospectusId)
                .orElseThrow(() -> new IllegalArgumentException("Prospectus not found"));
    }

    /**
     * Get prospectus for download (campus and course selection)
     */
    public Prospectus getProspectusForDownload(String campusId, String courseId) {
        List<Prospectus> prospectuses = prospectusRepository
                .findByCampusIdAndCourseId(campusId, courseId);
        
        if (prospectuses.isEmpty()) {
            throw new IllegalArgumentException(
                "No prospectus found for the selected campus and course combination.");
        }

        // Return the latest version
        return prospectuses.stream()
                .max((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .orElseThrow(() -> new IllegalArgumentException("Prospectus not found"));
    }

    @Transactional
    public void deleteProspectus(String prospectusId) {
        Prospectus prospectus = getProspectusById(prospectusId);
        
        // Delete associated files
        if (prospectus.getFileUrls() != null) {
            for (String fileUrl : prospectus.getFileUrls()) {
                fileStorageService.deleteFile(fileUrl);
            }
        }
        
        prospectusRepository.delete(prospectus);
        log.info("Prospectus deleted successfully: {} (ID: {})", prospectusId, prospectusId);
    }
}

