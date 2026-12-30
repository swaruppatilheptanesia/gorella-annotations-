package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.sales.ChecklistTemplatesDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.ChecklistTemplatesService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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

@RestController
@RequestMapping("/api/v1/sales/checklist-templates")
public class ChecklistTemplatesController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChecklistTemplatesController.class);
    
    private final ChecklistTemplatesService checklistTemplatesService;
    private final ApiResponseBuilder responseBuilder;
    
    public ChecklistTemplatesController(ChecklistTemplatesService checklistTemplatesService, 
                                       ApiResponseBuilder responseBuilder) {
        this.checklistTemplatesService = checklistTemplatesService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CRUD OPERATIONS =====
    
    /**
     * Create checklist template
     * Authorization: Admin, Head, Supervisor
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<ChecklistTemplatesDTO>> createTemplate(
            @Valid @RequestBody ChecklistTemplatesDTO checklistTemplatesDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new checklist template: {}", checklistTemplatesDTO.getTemplateName());
        
        try {
            ChecklistTemplatesDTO createdTemplate = checklistTemplatesService.createChecklistTemplate(checklistTemplatesDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Checklist template created successfully", createdTemplate)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate template: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating template: ", e);
            throw new ServerErrorException("Failed to create checklist template");
        }
    }
    
    /**
     * Update checklist template
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<ChecklistTemplatesDTO>> updateTemplate(
            @PathVariable String recCode,
            @Valid @RequestBody ChecklistTemplatesDTO checklistTemplatesDTO,
            HttpServletRequest request) {
        
        logger.info("Updating checklist template: {}", recCode);
        
        try {
            ChecklistTemplatesDTO updatedTemplate = checklistTemplatesService.updateChecklistTemplate(recCode, checklistTemplatesDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist template updated successfully", updatedTemplate)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Template not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating template: ", e);
            throw new ServerErrorException("Failed to update checklist template");
        }
    }
    
    /**
     * Get template by ID
     * Authorization: All roles
     */
    @GetMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<ChecklistTemplatesDTO>> getTemplateById(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Fetching checklist template with ID: {}", recCode);
        
        try {
            ChecklistTemplatesDTO template = checklistTemplatesService.getChecklistTemplateById(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist template retrieved successfully", template)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Template not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching template: ", e);
            throw new ServerErrorException("Failed to retrieve checklist template");
        }
    }
    
    /**
     * Get template by name
     * Authorization: All roles
     */
    @GetMapping("/name/{templateName}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<ChecklistTemplatesDTO>> getTemplateByName(
            @PathVariable String templateName,
            HttpServletRequest request) {
        
        logger.info("Fetching checklist template with name: {}", templateName);
        
        try {
            ChecklistTemplatesDTO template = checklistTemplatesService.getChecklistTemplateByName(templateName);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist template retrieved successfully", template)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Template not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching template: ", e);
            throw new ServerErrorException("Failed to retrieve checklist template");
        }
    }
    
    /**
     * Get all templates with pagination
     * Authorization: All roles
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<ChecklistTemplatesDTO>>> getAllTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "templateName,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching all checklist templates (page: {}, size: {})", page, size);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<ChecklistTemplatesDTO> templates = checklistTemplatesService.getAllChecklistTemplates(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist templates retrieved successfully", templates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching templates: ", e);
            throw new ServerErrorException("Failed to retrieve checklist templates");
        }
    }
    
    /**
     * Delete template (soft delete)
     * Authorization: Admin, Head, Supervisor
     */
    @DeleteMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Deleting checklist template: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            checklistTemplatesService.deleteChecklistTemplate(recCode, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist template deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Template not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting template: ", e);
            throw new ServerErrorException("Failed to delete checklist template");
        }
    }
    
    // ===== SYSTEM VS USER TEMPLATES =====
    
    /**
     * Get system templates
     * Authorization: All roles
     */
    @GetMapping("/system")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistTemplatesDTO>>> getSystemTemplates(
            HttpServletRequest request) {
        
        logger.info("Fetching system templates");
        
        try {
            List<ChecklistTemplatesDTO> templates = checklistTemplatesService.getSystemTemplates();
            return ResponseEntity.ok(
                responseBuilder.success("System templates retrieved successfully", templates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching system templates: ", e);
            throw new ServerErrorException("Failed to retrieve system templates");
        }
    }
    
    /**
     * Get user templates
     * Authorization: All roles
     */
    @GetMapping("/user")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistTemplatesDTO>>> getUserTemplates(
            HttpServletRequest request) {
        
        logger.info("Fetching user templates");
        
        try {
            List<ChecklistTemplatesDTO> templates = checklistTemplatesService.getUserTemplates();
            return ResponseEntity.ok(
                responseBuilder.success("User templates retrieved successfully", templates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user templates: ", e);
            throw new ServerErrorException("Failed to retrieve user templates");
        }
    }
    
    // ===== INDUSTRY-BASED QUERIES =====
    
    /**
     * Get templates by industry
     * Authorization: All roles
     */
    @GetMapping("/industry/{industry}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistTemplatesDTO>>> getTemplatesByIndustry(
            @PathVariable String industry,
            HttpServletRequest request) {
        
        logger.info("Fetching templates for industry: {}", industry);
        
        try {
            List<ChecklistTemplatesDTO> templates = checklistTemplatesService.getTemplatesByIndustry(industry);
            return ResponseEntity.ok(
                responseBuilder.success("Templates retrieved successfully", templates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching templates by industry: ", e);
            throw new ServerErrorException("Failed to retrieve templates by industry");
        }
    }
    
    /**
     * Get distinct industries
     * Authorization: All roles
     */
    @GetMapping("/industries/distinct")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<String>>> getDistinctIndustries(
            HttpServletRequest request) {
        
        logger.info("Fetching distinct industries");
        
        try {
            List<String> industries = checklistTemplatesService.getDistinctIndustries();
            return ResponseEntity.ok(
                responseBuilder.success("Industries retrieved successfully", industries)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching distinct industries: ", e);
            throw new ServerErrorException("Failed to retrieve distinct industries");
        }
    }
    
    // ===== EVENT TYPE QUERIES =====
    
    /**
     * Get templates by event type
     * Authorization: All roles
     */
    @GetMapping("/event-type/{eventTypeTarget}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistTemplatesDTO>>> getTemplatesByEventType(
            @PathVariable String eventTypeTarget,
            HttpServletRequest request) {
        
        logger.info("Fetching templates for event type: {}", eventTypeTarget);
        
        try {
            List<ChecklistTemplatesDTO> templates = checklistTemplatesService.getTemplatesByEventType(eventTypeTarget);
            return ResponseEntity.ok(
                responseBuilder.success("Templates retrieved successfully", templates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching templates by event type: ", e);
            throw new ServerErrorException("Failed to retrieve templates by event type");
        }
    }
    
    // ===== SEARCH OPERATIONS =====
    
    /**
     * Search templates
     * Authorization: All roles
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<ChecklistTemplatesDTO>>> searchTemplates(
            @RequestParam(required = false, defaultValue = "") String searchTerm,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String eventTypeTarget,
            @RequestParam(required = false) Boolean isSystemTemplate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "templateName,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Searching templates with term: {}", searchTerm);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<ChecklistTemplatesDTO> templates = checklistTemplatesService.searchTemplatesWithFilters(
                searchTerm, industry, eventTypeTarget, isSystemTemplate, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Templates retrieved successfully", templates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching templates: ", e);
            throw new ServerErrorException("Failed to search templates");
        }
    }
    
    // ===== POPULAR TEMPLATES =====
    
    /**
     * Get most used templates
     * Authorization: All roles
     */
    @GetMapping("/most-used")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistTemplatesDTO>>> getMostUsedTemplates(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching most used templates (limit: {})", limit);
        
        try {
            Pageable pageable = PageRequest.of(0, limit);
            List<ChecklistTemplatesDTO> templates = checklistTemplatesService.getMostUsedTemplates(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Most used templates retrieved successfully", templates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching most used templates: ", e);
            throw new ServerErrorException("Failed to retrieve most used templates");
        }
    }
    
    /**
     * Increment usage count
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}/increment-usage")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> incrementUsage(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Incrementing usage count for template: {}", recCode);
        
        try {checklistTemplatesService.incrementUsageCount(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Usage count incremented successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Template not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error incrementing usage count: ", e);
            throw new ServerErrorException("Failed to increment usage count");
        }
    }
    
    // ===== STATISTICS =====
    
    /**
     * Get template summary statistics
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/statistics/summary")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getTemplateSummary(
            HttpServletRequest request) {
        
        logger.info("Fetching template summary statistics");
        
        try {
            Object[] summary = checklistTemplatesService.getTemplateSummary();
            return ResponseEntity.ok(
                responseBuilder.success("Template summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching template summary: ", e);
            throw new ServerErrorException("Failed to retrieve template summary");
        }
    }
    
    /**
     * Get template count by industry
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/statistics/by-industry")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCountByIndustry(
            HttpServletRequest request) {
        
        logger.info("Fetching template count by industry");
        
        try {
            List<Object[]> counts = checklistTemplatesService.getCountByIndustry();
            return ResponseEntity.ok(
                responseBuilder.success("Template counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching template count by industry: ", e);
            throw new ServerErrorException("Failed to retrieve template count by industry");
        }
    }
    
    // ===== HELPER METHODS =====
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "SYSTEM";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "SYSTEM";
        }
    }
}