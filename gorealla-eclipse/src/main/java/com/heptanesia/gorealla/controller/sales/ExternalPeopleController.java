package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.sales.ExternalPeopleDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.ExternalPeopleService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * External People Controller
 * Handles CRUD operations for external people/users
 * 
 * Base URL: /api/v1/sales/external-people
 * 
 * Features:
 * - Create, Read, Update, Delete external people
 * - Search and filter external people
 * - Company-based queries
 * - Status management
 * - Email/Mobile validation
 */
@RestController
@RequestMapping("/api/v1/sales/external-people")
public class ExternalPeopleController {
    
    private static final Logger logger = LoggerFactory.getLogger(ExternalPeopleController.class);
    
    private final ExternalPeopleService externalPeopleService;
    private final ApiResponseBuilder responseBuilder;
    
    public ExternalPeopleController(ExternalPeopleService externalPeopleService, 
                                   ApiResponseBuilder responseBuilder) {
        this.externalPeopleService = externalPeopleService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CRUD OPERATIONS =====
    
    /**
     * Create new external person
     * Authorization: Admin, Head, Supervisor
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<ExternalPeopleDTO>> createExternalPerson(
            @Valid @RequestBody ExternalPeopleDTO externalPeopleDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new external person: {}", externalPeopleDTO.getEmail());
        
        try {
            ExternalPeopleDTO createdPerson = externalPeopleService.createExternalPerson(externalPeopleDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("External person created successfully", createdPerson)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate external person: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating external person: ", e);
            throw new ServerErrorException("Failed to create external person");
        }
    }
    
    /**
     * Get external person by ID
     * Authorization: All roles
     */
    @GetMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<ExternalPeopleDTO>> getExternalPersonById(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Fetching external person with ID: {}", recCode);
        
        try {
            ExternalPeopleDTO externalPerson = externalPeopleService.getExternalPersonById(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("External person retrieved successfully", externalPerson)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("External person not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching external person: ", e);
            throw new ServerErrorException("Failed to retrieve external person");
        }
    }
    
    /**
     * Get all external people with pagination
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Page<ExternalPeopleDTO>>> getAllExternalPeople(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "insertDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching all external people (page: {}, size: {})", page, size);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<ExternalPeopleDTO> externalPeople = externalPeopleService.getAllExternalPeople(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("External people retrieved successfully", externalPeople)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching external people: ", e);
            throw new ServerErrorException("Failed to retrieve external people");
        }
    }
    
    /**
     * Update external person
     * Authorization: Admin, Head, Supervisor, or own ID
     */
    @PutMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor') or #recCode == authentication.principal.id")
    public ResponseEntity<ApiResponse<ExternalPeopleDTO>> updateExternalPerson(
            @PathVariable String recCode,
            @Valid @RequestBody ExternalPeopleDTO externalPeopleDTO,
            HttpServletRequest request) {
        
        logger.info("Updating external person: {}", recCode);
        
        try {
            ExternalPeopleDTO updatedPerson = externalPeopleService.updateExternalPerson(recCode, externalPeopleDTO);
            return ResponseEntity.ok(
                responseBuilder.success("External person updated successfully", updatedPerson)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("External person not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating external person: ", e);
            throw new ServerErrorException("Failed to update external person");
        }
    }
    
    /**
     * Delete external person (soft delete)
     * Authorization: Admin only
     */
    @DeleteMapping("/{recCode}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteExternalPerson(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Deleting external person: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            externalPeopleService.deleteExternalPerson(recCode, userId);
            return ResponseEntity.ok(
                responseBuilder.success("External person deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("External person not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting external person: ", e);
            throw new ServerErrorException("Failed to delete external person");
        }
    }
    
    // ===== SEARCH OPERATIONS =====
    
    /**
     * Search external people
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Page<ExternalPeopleDTO>>> searchExternalPeople(
            @RequestParam @NotBlank String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Searching external people with term: {}", searchTerm);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<ExternalPeopleDTO> results = externalPeopleService.searchExternalPeople(searchTerm, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search completed successfully", results)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching external people: ", e);
            throw new ServerErrorException("Failed to search external people");
        }
    }
    
    /**
     * Advanced search with filters
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/search/advanced")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Page<ExternalPeopleDTO>>> advancedSearch(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String personStatus,
            @RequestParam(required = false) String companyName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Advanced search: term={}, status={}, company={}", searchTerm, personStatus, companyName);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<ExternalPeopleDTO> results = externalPeopleService.searchExternalPeopleWithFilters(
                searchTerm, personStatus, companyName, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Advanced search completed successfully", results)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in advanced search: ", e);
            throw new ServerErrorException("Failed to perform advanced search");
        }
    }
    
    // ===== STATUS-BASED QUERIES =====
    
    /**
     * Get external people by status
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/status/{personStatus}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Page<ExternalPeopleDTO>>> getExternalPeopleByStatus(
            @PathVariable String personStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching external people with status: {}", personStatus);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<ExternalPeopleDTO> externalPeople = externalPeopleService.getExternalPeopleByStatus(personStatus, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("External people retrieved successfully", externalPeople)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching external people by status: ", e);
            throw new ServerErrorException("Failed to retrieve external people by status");
        }
    }
    
    /**
     * Get active external people
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<ExternalPeopleDTO>>> getActiveExternalPeople(
            HttpServletRequest request) {
        
        logger.info("Fetching active external people");
        
        try {
            List<ExternalPeopleDTO> externalPeople = externalPeopleService.getActiveExternalPeople();
            return ResponseEntity.ok(
                responseBuilder.success("Active external people retrieved successfully", externalPeople)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching active external people: ", e);
            throw new ServerErrorException("Failed to retrieve active external people");
        }
    }
    
    // ===== COMPANY-BASED QUERIES =====
    
    /**
     * Get external people by company
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/company/{companyName}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Page<ExternalPeopleDTO>>> getExternalPeopleByCompany(
            @PathVariable String companyName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching external people for company: {}", companyName);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<ExternalPeopleDTO> externalPeople = externalPeopleService.getExternalPeopleByCompany(companyName, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("External people retrieved successfully", externalPeople)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching external people by company: ", e);
            throw new ServerErrorException("Failed to retrieve external people by company");
        }
    }
    
    /**
     * Get distinct companies
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/companies")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<String>>> getDistinctCompanies(
            HttpServletRequest request) {
        
        logger.info("Fetching distinct companies");
        
        try {
            List<String> companies = externalPeopleService.getDistinctCompanies();
            return ResponseEntity.ok(
                responseBuilder.success("Companies retrieved successfully", companies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching companies: ", e);
            throw new ServerErrorException("Failed to retrieve companies");
        }
    }
    
    /**
     * Get company count statistics
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/companies/statistics")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCompanyStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching company statistics");
        
        try {
            List<Object[]> statistics = externalPeopleService.getCountByCompany();
            return ResponseEntity.ok(
                responseBuilder.success("Company statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching company statistics: ", e);
            throw new ServerErrorException("Failed to retrieve company statistics");
        }
    }
    
    // ===== VALIDATION ENDPOINTS (PUBLIC) =====
    
    /**
     * Check email availability
     * Public endpoint for registration validation
     */
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @RequestParam @NotBlank String email,
            HttpServletRequest request) {
        
        logger.info("Checking email availability: {}", email);
        
        try {
            boolean exists = externalPeopleService.isEmailExistsInAnyUserTable(email);
            boolean available = !exists;
            return ResponseEntity.ok(
                responseBuilder.success("Email availability checked", available)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking email availability: ", e);
            throw new ServerErrorException("Failed to check email availability");
        }
    }
    
    /**
     * Check mobile availability
     * Public endpoint for registration validation
     */
    @GetMapping("/check-mobile")
    public ResponseEntity<ApiResponse<Boolean>> checkMobileAvailability(
            @RequestParam @NotBlank String mobile,
            HttpServletRequest request) {
        
        logger.info("Checking mobile availability: {}", mobile);
        
        try {
            boolean exists = externalPeopleService.isMobileExistsInAnyUserTable(mobile);
            boolean available = !exists;
            return ResponseEntity.ok(
                responseBuilder.success("Mobile availability checked", available)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking mobile availability: ", e);
            throw new ServerErrorException("Failed to check mobile availability");
        }
    }
    
    // ===== STATUS MANAGEMENT =====
    
    /**
     * Update person status
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}/status")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> updatePersonStatus(
            @PathVariable String recCode,
            @RequestParam @NotBlank String personStatus,
            HttpServletRequest request) {
        
        logger.info("Updating status for external person {} to {}", recCode, personStatus);
        
        try {
            String userId = getCurrentUserId();
            externalPeopleService.updatePersonStatus(recCode, personStatus, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Person status updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("External person not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating person status: ", e);
            throw new ServerErrorException("Failed to update person status");
        }
    }
    
    /**
     * Lock account
     * Authorization: Admin only
     */
    @PostMapping("/{recCode}/lock")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> lockAccount(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Locking account for external person: {}", recCode);
        
        try {
            externalPeopleService.lockAccount(recCode, java.time.LocalDateTime.now().plusHours(24));
            return ResponseEntity.ok(
                responseBuilder.success("Account locked successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("External person not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error locking account: ", e);
            throw new ServerErrorException("Failed to lock account");
        }
    }
    
    /**
     * Unlock account
     * Authorization: Admin only
     */
    @PostMapping("/{recCode}/unlock")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> unlockAccount(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Unlocking account for external person: {}", recCode);
        
        try {
            externalPeopleService.unlockAccount(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Account unlocked successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("External person not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error unlocking account: ", e);
            throw new ServerErrorException("Failed to unlock account");
        }
    }
    
    // ===== STATISTICS =====
    
    /**
     * Get status statistics
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/statistics/status")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getStatusStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching status statistics");
        
        try {
            List<Object[]> statistics = externalPeopleService.getCountByStatus();
            return ResponseEntity.ok(
                responseBuilder.success("Status statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching status statistics: ", e);
            throw new ServerErrorException("Failed to retrieve status statistics");
        }
    }
    
    /**
     * Get summary statistics
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/statistics/summary")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getSummaryStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching summary statistics");
        
        try {
            Object[] statistics = externalPeopleService.getSummaryStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Summary statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching summary statistics: ", e);
            throw new ServerErrorException("Failed to retrieve summary statistics");
        }
    }
    
    /**
     * Get verification statistics
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/statistics/verification")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getVerificationStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching verification statistics");
        
        try {
            Object[] statistics = externalPeopleService.getVerificationStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Verification statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching verification statistics: ", e);
            throw new ServerErrorException("Failed to retrieve verification statistics");
        }
    }
    
    /**
     * Get unverified external people
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/unverified")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<ExternalPeopleDTO>>> getUnverifiedExternalPeople(
            HttpServletRequest request) {
        
        logger.info("Fetching unverified external people");
        
        try {
            List<ExternalPeopleDTO> unverified = externalPeopleService.getUnverifiedExternalPeople();
            return ResponseEntity.ok(
                responseBuilder.success("Unverified external people retrieved successfully", unverified)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unverified external people: ", e);
            throw new ServerErrorException("Failed to retrieve unverified external people");
        }
    }
    
    // ===== HELPER METHODS =====
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null && authentication.isAuthenticated()) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.debug("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
}