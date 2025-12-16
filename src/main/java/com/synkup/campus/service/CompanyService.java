package com.synkup.campus.service;

import com.synkup.campus.dto.request.CompanyRequest;
import com.synkup.campus.model.Company;
import com.synkup.campus.model.enums.NotificationType;
import com.synkup.campus.repository.CompanyRepository;
import com.synkup.campus.util.CompanyNameValidator;
import com.synkup.campus.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final FileStorageService fileStorageService;
    private final CompanyNameValidator companyNameValidator;
    private final NotificationService notificationService;

    @Transactional
    public Company addCompany(String campusId, CompanyRequest request) throws Exception {
        // Validate company name
        if (request.getCompanyName() == null || request.getCompanyName().trim().isEmpty()) {
            throw new IllegalArgumentException("Company Name is required. Please enter a valid company name.");
        }

        CompanyNameValidator.ValidationResult nameValidation = companyNameValidator.validate(request.getCompanyName());
        if (!nameValidation.isValid()) {
            throw new IllegalArgumentException(nameValidation.getMessage());
        }

        String normalizedCompanyName = nameValidation.getNormalizedValue();

        // Check for duplicate company name within the same campus
        List<Company> existingCompanies = companyRepository.findByCampusId(campusId);
        boolean duplicateExists = existingCompanies.stream()
                .anyMatch(c -> c.getCompanyName().equalsIgnoreCase(normalizedCompanyName));

        if (duplicateExists) {
            throw new IllegalStateException(
                "A company with the name '" + normalizedCompanyName + "' already exists in your campus. " +
                "Please use a different company name or check your existing entries.");
        }

        // Upload logo if provided (optional)
        String logoUrl = null;
        if (request.getLogo() != null && !request.getLogo().isEmpty()) {
            try {
                logoUrl = fileStorageService.storeCompanyLogo(request.getLogo(), "company");
            } catch (IllegalArgumentException e) {
                // Re-throw validation errors
                throw e;
            } catch (Exception e) {
                log.error("Error uploading company logo: {}", e.getMessage());
                throw new IllegalArgumentException(
                    "Logo upload failed. Please try again or contact support if the problem persists.");
            }
        }

        Company company = Company.builder()
                .campusId(campusId)
                .companyName(normalizedCompanyName)
                .logoUrl(logoUrl)
                .visitedDate(LocalDateTime.now())
                .build();

        Company savedCompany = companyRepository.save(company);

        // Create notification for company visit
        try {
            notificationService.createNotification(
                    null, // userId - can be null for campus-wide notifications
                    campusId,
                    NotificationType.COMPANY_VISITED,
                    "Company Visited",
                    normalizedCompanyName + " has visited the campus.",
                    savedCompany.getId(),
                    null, // userPhotoUrl
                    null  // userName
            );
        } catch (Exception e) {
            log.warn("Failed to create notification for company visit: {}", e.getMessage());
            // Don't fail the company creation if notification fails
        }

        log.info("Company added successfully: {} for campus: {}", normalizedCompanyName, campusId);
        return savedCompany;
    }

    public List<Company> getCompaniesByCampus(String campusId) {
        return companyRepository.findByCampusIdOrderByVisitedDateDesc(campusId);
    }

    /**
     * Get company names for autocomplete suggestions
     */
    public List<String> getCompanyNameSuggestions(String campusId, String query) {
        List<Company> companies = companyRepository.findByCampusId(campusId);
        String lowerQuery = query != null ? query.toLowerCase() : "";
        
        return companies.stream()
                .map(Company::getCompanyName)
                .filter(name -> name.toLowerCase().contains(lowerQuery))
                .distinct()
                .limit(10) // Limit to 10 suggestions
                .toList();
    }

    public Company getCompanyById(String companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found"));
    }

    @Transactional
    public void deleteCompany(String companyId) {
        Company company = getCompanyById(companyId);
        
        // Delete logo file if exists
        if (company.getLogoUrl() != null) {
            fileStorageService.deleteFile(company.getLogoUrl());
        }
        
        companyRepository.delete(company);
        log.info("Company deleted successfully: {} (ID: {})", company.getCompanyName(), companyId);
    }
}

