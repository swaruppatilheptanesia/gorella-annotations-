package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.dto.sales.LeadsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.sales.LeadsService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Leads Controller
 * Manages lead information and CRUD operations
 * 
 * Base URL: /api/v1/sales/leads
 * 
 * Features:
 * - Create, Read, Update, Delete leads
 * - Find lead by mobile (for agent validation)
 * - Find lead by email
 * - Search leads by keyword
 * - Get leads by company, industry, source
 */
@RestController
@RequestMapping("/api/v1/sales/leads")
public class LeadsController {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadsController.class);
    
    private final LeadsService leadsService;
    private final ApiResponseBuilder responseBuilder;
    
    public LeadsController(LeadsService leadsService, ApiResponseBuilder responseBuilder) {
        this.leadsService = leadsService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CORE CRUD OPERATIONS =====
    
    /**
     * Create new lead
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadsDTO>> createLead(
            @Valid @RequestBody LeadsDTO leadsDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new lead with mobile: {}", leadsDTO.getMobile());
        
        try {
            LeadsDTO created = leadsService.createLead(leadsDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Lead created successfully", created)
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate lead: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating lead: ", e);
            throw new ServerErrorException("Failed to create lead");
        }
    }
    
    /**
     * Get lead by ID
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadsDTO>> getLeadById(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Fetching lead with ID: {}", recCode);
        
        try {
            LeadsDTO lead = leadsService.getLeadById(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Lead retrieved successfully", lead)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Lead not found: {}", recCode);
            throw e;
        } catch (Exception e) {
            logger.error("Error retrieving lead: ", e);
            throw new ServerErrorException("Failed to retrieve lead");
        }
    }
    
    /**
     * Update lead
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PutMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadsDTO>> updateLead(
            @PathVariable String recCode,
            @Valid @RequestBody LeadsDTO leadsDTO,
            HttpServletRequest request) {
        
        logger.info("Updating lead: {}", recCode);
        
        try {
            LeadsDTO updated = leadsService.updateLead(recCode, leadsDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Lead updated successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Lead not found: {}", recCode);
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating lead: ", e);
            throw new ServerErrorException("Failed to update lead");
        }
    }
    
    /**
     * Delete lead (soft delete)
     * Authorization: Admin, Head, Supervisor
     */
    @SuppressWarnings("unused")
	@DeleteMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> deleteLead(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Deleting lead: {}", recCode);
        
        try {
            leadsService.deleteLead(recCode, "SYSTEM"); // TODO: Get actual user ID
            return ResponseEntity.ok(
                responseBuilder.<Void>success("Lead deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Lead not found: {}", recCode);
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting lead: ", e);
            throw new ServerErrorException("Failed to delete lead");
        }
    }
    
    /**
     * Get all leads (paginated)
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<LeadsDTO>>> getAllLeads(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "insertDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching all leads - page: {}, size: {}", page, size);
        
        try {
            Sort.Direction direction = sort[1].equalsIgnoreCase("asc") ? 
                Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<LeadsDTO> leads = leadsService.getAllLeads(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching leads: ", e);
            throw new ServerErrorException("Failed to retrieve leads");
        }
    }
    
    // ===== LOOKUP BY MOBILE (FOR AGENT VALIDATION) =====
    
    /**
     * Find lead by mobile number
     * This is the KEY endpoint for your agent to validate if lead exists
     * 
     * Returns:
     * - 200 with lead data if found
     * - 404 if not found
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/mobile/{mobile}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadsDTO>> getLeadByMobile(
            @PathVariable @NotBlank String mobile,
            HttpServletRequest request) {
        
        logger.info("Looking up lead by mobile: {}", mobile);
        
        try {
            LeadsDTO lead = leadsService.getLeadByMobile(mobile);
            return ResponseEntity.ok(
                responseBuilder.success("Lead found", lead)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.info("Lead not found for mobile: {}", mobile);
            throw e; // Returns 404
        } catch (Exception e) {
            logger.error("Error looking up lead by mobile: ", e);
            throw new ServerErrorException("Failed to lookup lead");
        }
    }
    
    /**
     * Check if mobile exists
     * Alternative endpoint that returns boolean instead of throwing 404
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/mobile/{mobile}/exists")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Boolean>> checkMobileExists(
            @PathVariable @NotBlank String mobile,
            HttpServletRequest request) {
        
        logger.info("Checking if mobile exists: {}", mobile);
        
        try {
            boolean exists = leadsService.isMobileExists(mobile);
            return ResponseEntity.ok(
                responseBuilder.success(
                    exists ? "Mobile exists" : "Mobile available", 
                    exists
                ).withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking mobile existence: ", e);
            throw new ServerErrorException("Failed to check mobile");
        }
    }
    
    // ===== LOOKUP BY EMAIL =====
    
    /**
     * Find lead by email
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/email/{email}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadsDTO>> getLeadByEmail(
            @PathVariable @NotBlank String email,
            HttpServletRequest request) {
        
        logger.info("Looking up lead by email: {}", email);
        
        try {
            LeadsDTO lead = leadsService.getLeadByEmail(email);
            return ResponseEntity.ok(
                responseBuilder.success("Lead found", lead)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.info("Lead not found for email: {}", email);
            throw e; // Returns 404
        } catch (Exception e) {
            logger.error("Error looking up lead by email: ", e);
            throw new ServerErrorException("Failed to lookup lead");
        }
    }
    
    /**
     * Check if email exists
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/email/{email}/exists")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailExists(
            @PathVariable @NotBlank String email,
            HttpServletRequest request) {
        
        logger.info("Checking if email exists: {}", email);
        
        try {
            boolean exists = leadsService.isEmailExists(email);
            return ResponseEntity.ok(
                responseBuilder.success(
                    exists ? "Email exists" : "Email available", 
                    exists
                ).withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking email existence: ", e);
            throw new ServerErrorException("Failed to check email");
        }
    }
    
    // ===== SEARCH OPERATIONS =====
    
    /**
     * Search leads by keyword
     * Searches in: name, email, mobile, company, designation
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<LeadsDTO>>> searchLeads(
            @RequestParam @NotBlank String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "insertDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Searching leads with keyword: {}", keyword);
        
        try {
            Sort.Direction direction = sort[1].equalsIgnoreCase("asc") ? 
                Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<LeadsDTO> leads = leadsService.searchLeads(keyword, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search completed successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching leads: ", e);
            throw new ServerErrorException("Failed to search leads");
        }
    }
    
    // ===== COMPANY-BASED QUERIES =====
    
    /**
     * Get leads by company name
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/company/{companyName}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<LeadsDTO>>> getLeadsByCompany(
            @PathVariable String companyName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        logger.info("Fetching leads for company: {}", companyName);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "insertDate"));
            Page<LeadsDTO> leads = leadsService.getLeadsByCompany(companyName, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching leads by company: ", e);
            throw new ServerErrorException("Failed to retrieve leads by company");
        }
    }
    
    // ===== INDUSTRY-BASED QUERIES =====
    
    /**
     * Get leads by industry
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/industry/{industry}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<LeadsDTO>>> getLeadsByIndustry(
            @PathVariable String industry,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        logger.info("Fetching leads for industry: {}", industry);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "insertDate"));
            Page<LeadsDTO> leads = leadsService.getLeadsByIndustry(industry, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching leads by industry: ", e);
            throw new ServerErrorException("Failed to retrieve leads by industry");
        }
    }
    
    // ===== SOURCE-BASED QUERIES =====
    
    /**
     * Get leads by original source
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/source/{originalSource}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadsDTO>>> getLeadsBySource(
            @PathVariable String originalSource,
            HttpServletRequest request) {
        
        logger.info("Fetching leads from source: {}", originalSource);
        
        try {
            List<LeadsDTO> leads = leadsService.getLeadsByOriginalSource(originalSource);
            return ResponseEntity.ok(
                responseBuilder.success("Leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching leads by source: ", e);
            throw new ServerErrorException("Failed to retrieve leads by source");
        }
    }
    
    // ===== EVENT-BASED QUERIES =====
    
    /**
     * Get leads by first captured event
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<LeadsDTO>>> getLeadsByEvent(
            @PathVariable String eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        logger.info("Fetching leads for event: {}", eventId);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "insertDate"));
            Page<LeadsDTO> leads = leadsService.getLeadsByFirstCapturedEvent(eventId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching leads by event: ", e);
            throw new ServerErrorException("Failed to retrieve leads by event");
        }
    }
    
    // ===== STATISTICS =====
    
    /**
     * Get leads summary statistics
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/stats/summary")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getLeadsSummary(
            HttpServletRequest request) {
        
        logger.info("Fetching leads summary statistics");
        
        try {
            Object[] summary = leadsService.getLeadsSummary();
            return ResponseEntity.ok(
                responseBuilder.success("Summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching leads summary: ", e);
            throw new ServerErrorException("Failed to retrieve leads summary");
        }
    }
}