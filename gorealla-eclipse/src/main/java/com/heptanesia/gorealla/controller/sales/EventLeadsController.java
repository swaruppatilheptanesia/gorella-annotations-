package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.dto.sales.EventLeadsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.sales.EventLeadsService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * EventLeads Controller
 * Manages leads associated with specific events
 */
@RestController
@RequestMapping("/api/v1/sales/event-leads")
public class EventLeadsController {
    
    private static final Logger logger = LoggerFactory.getLogger(EventLeadsController.class);
    
    private final EventLeadsService eventLeadsService;
    private final ApiResponseBuilder responseBuilder;
    
    public EventLeadsController(EventLeadsService eventLeadsService,
                               ApiResponseBuilder responseBuilder) {
        this.eventLeadsService = eventLeadsService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CRUD Operations =====
    
    /**
     * Create new EventLead
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<EventLeadsDTO>> createEventLead(
            @Valid @RequestBody EventLeadsDTO eventLeadsDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new EventLead for event: {}", eventLeadsDTO.getEventId());
        
        try {
            EventLeadsDTO created = eventLeadsService.createEventLead(eventLeadsDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("EventLead created successfully", created)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating EventLead: ", e);
            throw new ServerErrorException("Failed to create EventLead");
        }
    }
    
    /**
     * Get EventLead by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<EventLeadsDTO>> getEventLeadById(
            @PathVariable String id,
            HttpServletRequest request) {
        
        logger.info("Fetching EventLead with ID: {}", id);
        
        try {
            EventLeadsDTO eventLead = eventLeadsService.getEventLeadById(id);
            return ResponseEntity.ok(
                responseBuilder.success("EventLead retrieved successfully", eventLead)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead not found: {}", id);
            throw e;
        } catch (Exception e) {
            logger.error("Error retrieving EventLead: ", e);
            throw new ServerErrorException("Failed to retrieve EventLead");
        }
    }
    
    /**
     * Update EventLead
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<EventLeadsDTO>> updateEventLead(
            @PathVariable String id,
            @Valid @RequestBody EventLeadsDTO eventLeadsDTO,
            HttpServletRequest request) {
        
        logger.info("Updating EventLead with ID: {}", id);
        
        try {
            EventLeadsDTO updated = eventLeadsService.updateEventLead(id, eventLeadsDTO);
            return ResponseEntity.ok(
                responseBuilder.success("EventLead updated successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead not found: {}", id);
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating EventLead: ", e);
            throw new ServerErrorException("Failed to update EventLead");
        }
    }
    
    /**
     * Delete EventLead (soft delete)
     */
//    @DeleteMapping("/{id}")
//    @PreAuthorize("hasAnyRole('Admin', 'SalesManager')")
//    public ResponseEntity<ApiResponse<Void>> deleteEventLead(
//            @PathVariable String id,
//            HttpServletRequest request) {
//        
//        logger.info("Deleting EventLead with ID: {}", id);
//        
//        try {
//            eventLeadsService.deleteEventLead(id);
//            return ResponseEntity.ok(
//                responseBuilder.<Void>success("EventLead deleted successfully")
//                    .withPath(request.getRequestURI())
//            );
//        } catch (ResourceNotFoundException e) {
//            logger.error("EventLead not found: {}", id);
//            throw e;
//        } catch (Exception e) {
//            logger.error("Error deleting EventLead: ", e);
//            throw new ServerErrorException("Failed to delete EventLead");
//        }
//    }
    
    // ===== Event-Based Queries =====
    
    /**
     * Get all leads for an event (paginated)
     */
    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<Page<EventLeadsDTO>>> getAllLeadsByEvent(
            @PathVariable String eventId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all leads for event: {}", eventId);
        
        try {
            Page<EventLeadsDTO> leads = eventLeadsService.getLeadsByEvent(eventId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Event leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving event leads: ", e);
            throw new ServerErrorException("Failed to retrieve event leads");
        }
    }
    
    /**
     * Get all leads for an event (non-paginated)
     */
    @GetMapping("/event/{eventId}/all")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getAllLeadsByEventList(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching all leads for event (non-paginated): {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getLeadsByEvent(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Event leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving event leads: ", e);
            throw new ServerErrorException("Failed to retrieve event leads");
        }
    }
    
    // ===== Temperature-Based Queries =====
    
    /**
     * Get leads by temperature category
     */
//    @GetMapping("/event/{eventId}/temperature/{category}")
//    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
//    public ResponseEntity<ApiResponse<Page<EventLeadsDTO>>> getLeadsByTemperature(
//            @PathVariable String eventId,
//            @PathVariable String category,
//            @PageableDefault(size = 20, sort = "temperatureScore", direction = Sort.Direction.DESC) Pageable pageable,
//            HttpServletRequest request) {
//        
//        logger.info("Fetching leads by temperature for event: {} - category: {}", eventId, category);
//        
//        try {
//            Page<EventLeadsDTO> leads = eventLeadsService.getLeadsByTemperature(eventId, category, pageable);
//            return ResponseEntity.ok(
//                responseBuilder.success("Leads retrieved by temperature: " + category, leads)
//                    .withPath(request.getRequestURI())
//            );
//        } catch (Exception e) {
//            logger.error("Error retrieving leads by temperature: ", e);
//            throw new ServerErrorException("Failed to retrieve leads by temperature");
//        }
//    }
//    
//    /**
//     * Get leads by temperature score range
//     */
//    @GetMapping("/event/{eventId}/temperature-range")
//    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
//    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getLeadsByTemperatureRange(
//            @PathVariable String eventId,
//            @RequestParam BigDecimal minScore,
//            @RequestParam BigDecimal maxScore,
//            HttpServletRequest request) {
//        
//        logger.info("Fetching leads by temperature range for event: {} (min: {}, max: {})", 
//                   eventId, minScore, maxScore);
//        
//        try {
//            List<EventLeadsDTO> leads = eventLeadsService.getLeadsByTemperatureRange(eventId, minScore, maxScore);
//            return ResponseEntity.ok(
//                responseBuilder.success("Leads retrieved by temperature range", leads)
//                    .withPath(request.getRequestURI())
//            );
//        } catch (Exception e) {
//            logger.error("Error retrieving leads by temperature range: ", e);
//            throw new ServerErrorException("Failed to retrieve leads by temperature range");
//        }
//    }
    
    /**
     * Get hot leads
     */
    @GetMapping("/event/{eventId}/hot-leads")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getHotLeads(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching hot leads for event: {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getHotLeads(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Hot leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving hot leads: ", e);
            throw new ServerErrorException("Failed to retrieve hot leads");
        }
    }
    
    /**
     * Get temperature distribution
     */
    @GetMapping("/event/{eventId}/temperature-distribution")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getTemperatureDistribution(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching temperature distribution for event: {}", eventId);
        
        try {
            List<Object[]> distribution = eventLeadsService.getTemperatureDistribution(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Temperature distribution retrieved successfully", distribution)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving temperature distribution: ", e);
            throw new ServerErrorException("Failed to retrieve temperature distribution");
        }
    }
    
    // ===== Status-Based Queries =====
    
    /**
     * Get leads by status
     */
    @GetMapping("/event/{eventId}/status/{status}")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<Page<EventLeadsDTO>>> getLeadsByStatus(
            @PathVariable String eventId,
            @PathVariable String status,
            @PageableDefault(size = 20, sort = "lastInteractionDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching leads by status for event: {} - status: {}", eventId, status);
        
        try {
            Page<EventLeadsDTO> leads = eventLeadsService.getLeadsByEventAndStatus(eventId, status, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Leads retrieved by status: " + status, leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving leads by status: ", e);
            throw new ServerErrorException("Failed to retrieve leads by status");
        }
    }
    
    /**
     * Get count by status
     */
    @GetMapping("/event/{eventId}/status-count")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCountByStatus(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching status count for event: {}", eventId);
        
        try {
            List<Object[]> statusCount = eventLeadsService.getCountByLeadStatus(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Status count retrieved successfully", statusCount)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving status count: ", e);
            throw new ServerErrorException("Failed to retrieve status count");
        }
    }
    
    // ===== Priority-Based Queries =====
    
    /**
     * Get leads by priority
     */
    @GetMapping("/event/{eventId}/priority/{priority}")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<Page<EventLeadsDTO>>> getLeadsByPriority(
            @PathVariable String eventId,
            @PathVariable String priority,
            @PageableDefault(size = 20) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching leads by priority for event: {} - priority: {}", eventId, priority);
        
        try {
            Page<EventLeadsDTO> leads = eventLeadsService.getLeadsByEventAndPriority(eventId, priority, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Leads retrieved by priority: " + priority, leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving leads by priority: ", e);
            throw new ServerErrorException("Failed to retrieve leads by priority");
        }
    }
    
    /**
     * Get high priority leads
     */
    @GetMapping("/event/{eventId}/high-priority")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getHighPriorityLeads(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching high priority leads for event: {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getHighPriorityLeads(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("High priority leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving high priority leads: ", e);
            throw new ServerErrorException("Failed to retrieve high priority leads");
        }
    }
    
    // ===== Assignment-Based Queries =====
    
    /**
     * Get leads assigned to team member
     */
    @GetMapping("/assigned/{teamMemberId}")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<Page<EventLeadsDTO>>> getLeadsByTeamMember(
            @PathVariable String teamMemberId,
            @PageableDefault(size = 20, sort = "lastInteractionDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching leads assigned to team member: {}", teamMemberId);
        
        try {
            Page<EventLeadsDTO> leads = eventLeadsService.getLeadsByAssignedTeamMember(teamMemberId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Assigned leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving assigned leads: ", e);
            throw new ServerErrorException("Failed to retrieve assigned leads");
        }
    }
    
    /**
     * Get unassigned leads
     */
    @GetMapping("/event/{eventId}/unassigned")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getUnassignedLeads(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching unassigned leads for event: {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getUnassignedLeads(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Unassigned leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving unassigned leads: ", e);
            throw new ServerErrorException("Failed to retrieve unassigned leads");
        }
    }
    
    /**
     * Get count by team member
     */
    @GetMapping("/event/{eventId}/team-member-count")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCountByTeamMember(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching team member count for event: {}", eventId);
        
        try {
            List<Object[]> teamMemberCount = eventLeadsService.getCountByTeamMember(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Team member count retrieved successfully", teamMemberCount)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving team member count: ", e);
            throw new ServerErrorException("Failed to retrieve team member count");
        }
    }
    
    // ===== Interaction-Based Queries =====
    
    /**
     * Get leads with no interactions
     */
    @GetMapping("/event/{eventId}/no-interactions")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getLeadsWithNoInteractions(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching leads with no interactions for event: {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getLeadsWithNoInteractions(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Leads with no interactions retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving leads with no interactions: ", e);
            throw new ServerErrorException("Failed to retrieve leads with no interactions");
        }
    }
    
    /**
     * Get recently interacted leads
     */
    @GetMapping("/event/{eventId}/recent-interactions")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getRecentlyInteractedLeads(
            @PathVariable String eventId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sinceDate,
            HttpServletRequest request) {
        
        logger.info("Fetching recently interacted leads for event: {} since {}", eventId, sinceDate);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getRecentlyInteractedLeads(eventId, sinceDate);
            return ResponseEntity.ok(
                responseBuilder.success("Recently interacted leads retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving recently interacted leads: ", e);
            throw new ServerErrorException("Failed to retrieve recently interacted leads");
        }
    }
    
    // ===== AI Analysis Queries =====
    
    /**
     * Get leads requiring reanalysis
     */
    @GetMapping("/event/{eventId}/requires-reanalysis")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager')")
    public ResponseEntity<ApiResponse<Page<EventLeadsDTO>>> getLeadsRequiringReanalysis(
            @PathVariable String eventId,
            @PageableDefault(size = 20) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching leads requiring reanalysis for event: {}", eventId);
        
        try {
            Page<EventLeadsDTO> leads = eventLeadsService.getLeadsRequiringReanalysis(eventId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Leads requiring reanalysis retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving leads requiring reanalysis: ", e);
            throw new ServerErrorException("Failed to retrieve leads requiring reanalysis");
        }
    }
    
    /**
     * Get leads never analyzed
     */
    @GetMapping("/event/{eventId}/never-analyzed")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getLeadsNeverAnalyzed(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching leads never analyzed for event: {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getLeadsNeverAnalyzed(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Leads never analyzed retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving leads never analyzed: ", e);
            throw new ServerErrorException("Failed to retrieve leads never analyzed");
        }
    }
    
    // ===== Follow-Up Queries =====
    
    /**
     * Get leads needing follow-up
     */
    @GetMapping("/event/{eventId}/needs-followup")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getLeadsNeedingFollowUp(
            @PathVariable String eventId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest request) {
        
        LocalDate followUpDate = date != null ? date : LocalDate.now();
        logger.info("Fetching leads needing follow-up for event: {} on date: {}", eventId, followUpDate);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getLeadsNeedingFollowUp(eventId, followUpDate);
            return ResponseEntity.ok(
                responseBuilder.success("Leads needing follow-up retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving leads needing follow-up: ", e);
            throw new ServerErrorException("Failed to retrieve leads needing follow-up");
        }
    }
    
    /**
     * Get overdue follow-ups
     */
    @GetMapping("/event/{eventId}/overdue-followups")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getOverdueFollowUps(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching overdue follow-ups for event: {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getOverdueFollowUps(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Overdue follow-ups retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving overdue follow-ups: ", e);
            throw new ServerErrorException("Failed to retrieve overdue follow-ups");
        }
    }
    
    // ===== Checklist Queries =====
    
    /**
     * Get incomplete checklists
     */
    @GetMapping("/event/{eventId}/incomplete-checklists")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<List<EventLeadsDTO>>> getIncompleteChecklists(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching incomplete checklists for event: {}", eventId);
        
        try {
            List<EventLeadsDTO> leads = eventLeadsService.getIncompleteChecklists(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Incomplete checklists retrieved successfully", leads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving incomplete checklists: ", e);
            throw new ServerErrorException("Failed to retrieve incomplete checklists");
        }
    }
    
    // ===== Statistics =====
    
    /**
     * Get event leads summary
     */
    @GetMapping("/event/{eventId}/summary")
    @PreAuthorize("hasAnyRole('Admin', 'SalesManager', 'SalesRep')")
    public ResponseEntity<ApiResponse<Object[]>> getEventLeadsSummary(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching event leads summary for event: {}", eventId);
        
        try {
            Object[] summary = eventLeadsService.getEventLeadsSummary(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Event leads summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error retrieving event leads summary: ", e);
            throw new ServerErrorException("Failed to retrieve event leads summary");
        }
    }
}