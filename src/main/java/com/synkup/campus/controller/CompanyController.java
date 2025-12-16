package com.synkup.campus.controller;

import com.synkup.campus.dto.request.CompanyRequest;
import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.model.Company;
import com.synkup.campus.service.CampusService;
import com.synkup.campus.service.CompanyService;
import com.synkup.campus.util.RequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Company visit tracking. Add companies with logos (PNG/JPEG/SVG, max 5MB),
 * get lists, autocomplete suggestions, delete companies.
 */
@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Company", description = "Company visit tracking APIs")
public class CompanyController {

    private final CompanyService companyService;
    private final CampusService campusService;

    /**
     * Adds a company. Logo is optional. Validates name and won't let you 
     * add duplicate company names in the same campus.
     * 
     * @param request company name and optional logo
     * @return the created company
     */
    @Operation(
        summary = "Add a new company",
        description = "Adds a new company to track campus visits. Supports logo upload " +
                     "(PNG, JPEG, SVG, max 5MB). Company name must be unique within the campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Company added successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate company name"
        )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<Company>> addCompany(
            @Valid @ModelAttribute CompanyRequest request) {
        log.debug("Received request to add company. CompanyName: {}", request.getCompanyName());
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            log.debug("Adding company for campusId: {}, companyName: {}", 
                    campus.getId(), request.getCompanyName());
            Company company = companyService.addCompany(campus.getId(), request);
            log.info("Company added successfully. CompanyId: {}, CompanyName: {}, CampusId: {}", 
                    company.getId(), company.getCompanyName(), campus.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                        "Company '" + company.getCompanyName() + "' added successfully. " +
                        "The company has been added to your Companies Visited section.", 
                        company));
        } catch (IllegalArgumentException e) {
            log.warn("Validation error during company addition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            log.warn("Business logic error during company addition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during company addition", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(
                        "An error occurred while adding the company. Please try again. " +
                        "If the problem persists, please contact support."));
        }
    }

    /**
     * Get all companies
     * 
     * <p>Retrieves all companies that have visited the campus.
     * Sorted by visit date (most recent first).
     * 
     * @return List of companies
     */
    @Operation(
        summary = "Get all companies",
        description = "Retrieves all companies that have visited the campus. " +
                     "Sorted by visit date (most recent first)."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Companies retrieved successfully"
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<List<Company>>> getCompanies() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<Company> companies = companyService.getCompaniesByCampus(campus.getId());
            return ResponseEntity.ok(ApiResponse.success(companies));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get company by ID
     * 
     * @param companyId Company ID to retrieve
     * @return Company entity
     */
    @Operation(
        summary = "Get company by ID",
        description = "Retrieves company details by company ID."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Company retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Company not found"
        )
    })
    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponse<Company>> getCompanyById(@PathVariable String companyId) {
        try {
            Company company = companyService.getCompanyById(companyId);
            return ResponseEntity.ok(ApiResponse.success(company));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete company
     * 
     * <p>Deletes a company and removes associated logo file.
     * 
     * @param companyId Company ID to delete
     * @return Success response
     */
    @Operation(
        summary = "Delete company",
        description = "Deletes a company and removes associated logo file."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Company deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Company not found"
        )
    })
    @DeleteMapping("/{companyId}")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(@PathVariable String companyId) {
        try {
            companyService.deleteCompany(companyId);
            return ResponseEntity.ok(ApiResponse.success("Company deleted successfully", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while deleting the company. Please try again."));
        }
    }

    /**
     * Get company name suggestions for autocomplete
     * 
     * <p>Returns up to 10 matching company names for autocomplete functionality.
     * Case-insensitive search based on existing companies in the campus.
     * 
     * @param query Search query string (optional)
     * @return List of company name suggestions
     */
    @Operation(
        summary = "Get company name suggestions",
        description = "Returns up to 10 matching company names for autocomplete. " +
                     "Case-insensitive search based on existing companies."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Suggestions retrieved successfully"
        )
    })
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getCompanyNameSuggestions(
            @RequestParam(required = false) String query) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            List<String> suggestions = companyService.getCompanyNameSuggestions(campus.getId(), query);
            return ResponseEntity.ok(ApiResponse.success(suggestions));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading suggestions."));
        }
    }
}

