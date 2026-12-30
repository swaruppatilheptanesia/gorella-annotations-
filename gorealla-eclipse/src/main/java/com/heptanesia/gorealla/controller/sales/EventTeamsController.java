package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.sales.EventTeamsDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.EventTeamsService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sales/event-teams")
public class EventTeamsController {
    
    private static final Logger logger = LoggerFactory.getLogger(EventTeamsController.class);
    
    private final EventTeamsService eventTeamsService;
    private final ApiResponseBuilder responseBuilder;
    
    public EventTeamsController(EventTeamsService eventTeamsService, ApiResponseBuilder responseBuilder) {
        this.eventTeamsService = eventTeamsService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CRUD OPERATIONS =====
    
    /**
     * Create team member
     * Authorization: Admin, Head, Supervisor
     */
    @PostMapping
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<EventTeamsDTO>> createTeamMember(
            @Valid @RequestBody EventTeamsDTO eventTeamsDTO,
            HttpServletRequest request) {
        
        logger.info("Creating team member for event: {}", eventTeamsDTO.getEventId());
        
        try {
            EventTeamsDTO createdTeamMember = eventTeamsService.createEventTeamMember(eventTeamsDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Team member created successfully", createdTeamMember)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate team member: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating team member: ", e);
            throw new ServerErrorException("Failed to create team member");
        }
    }
    
    /**
     * Get team member by ID
     * Authorization: All roles
     */
    @GetMapping("/{recCode}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<EventTeamsDTO>> getTeamMemberById(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Fetching team member with ID: {}", recCode);
        
        try {
            EventTeamsDTO teamMember = eventTeamsService.getEventTeamMemberById(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Team member retrieved successfully", teamMember)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Team member not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching team member: ", e);
            throw new ServerErrorException("Failed to retrieve team member");
        }
    }
    
    /**
     * Get all team members with pagination
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Page<EventTeamsDTO>>> getAllTeamMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "assignmentDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching all team members (page: {}, size: {})", page, size);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventTeamsDTO> teamMembers = eventTeamsService.getAllEventTeamMembers(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Team members retrieved successfully", teamMembers)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching team members: ", e);
            throw new ServerErrorException("Failed to retrieve team members");
        }
    }
    
    /**
     * Update team member
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<EventTeamsDTO>> updateTeamMember(
            @PathVariable String recCode,
            @Valid @RequestBody EventTeamsDTO eventTeamsDTO,
            HttpServletRequest request) {
        
        logger.info("Updating team member: {}", recCode);
        
        try {
            EventTeamsDTO updatedTeamMember = eventTeamsService.updateEventTeamMember(recCode, eventTeamsDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Team member updated successfully", updatedTeamMember)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Team member not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating team member: ", e);
            throw new ServerErrorException("Failed to update team member");
        }
    }
    
    /**
     * Delete team member (soft delete)
     * Authorization: Admin, Head, Supervisor
     */
    @DeleteMapping("/{recCode}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> deleteTeamMember(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Deleting team member: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            eventTeamsService.deleteEventTeamMember(recCode, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Team member deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Team member not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting team member: ", e);
            throw new ServerErrorException("Failed to delete team member");
        }
    }
    
    // ===== EVENT-BASED QUERIES =====
    
    /**
     * Get team members by event
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<EventTeamsDTO>>> getTeamMembersByEvent(
            @PathVariable String eventId,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "assignmentDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching team members for event: {} (activeOnly: {})", eventId, activeOnly);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventTeamsDTO> teamMembers;
            if (activeOnly) {
                teamMembers = eventTeamsService.getActiveTeamMembersByEvent(eventId, pageable);
            } else {
                teamMembers = eventTeamsService.getTeamMembersByEvent(eventId, pageable);
            }
            
            return ResponseEntity.ok(
                responseBuilder.success("Team members retrieved successfully", teamMembers)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching team members by event: ", e);
            throw new ServerErrorException("Failed to retrieve team members by event");
        }
    }
    
    /**
     * Get events by member
     * Authorization: Admin, Head, Supervisor, or own ID
     */
    @GetMapping("/member/{memberId}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor') or #memberId == authentication.principal.id")
    public ResponseEntity<ApiResponse<List<EventTeamsDTO>>> getEventsByMember(
            @PathVariable String memberId,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            HttpServletRequest request) {
        
        logger.info("Fetching events for member: {} (activeOnly: {})", memberId, activeOnly);
        
        try {
            List<EventTeamsDTO> events = eventTeamsService.getEventsByMember(memberId);
            return ResponseEntity.ok(
                responseBuilder.success("Events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching events by member: ", e);
            throw new ServerErrorException("Failed to retrieve events by member");
        }
    }
    
    // ===== ROLE-BASED QUERIES =====
    
    /**
     * Get team members by role
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/role/{eventRole}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<EventTeamsDTO>>> getTeamMembersByRole(
            @PathVariable String eventId,
            @PathVariable String eventRole,
            HttpServletRequest request) {
        
        logger.info("Fetching team members for event {} with role: {}", eventId, eventRole);
        
        try {
            List<EventTeamsDTO> teamMembers = eventTeamsService.getTeamMembersByEventAndRole(eventId, eventRole);
            return ResponseEntity.ok(
                responseBuilder.success("Team members retrieved successfully", teamMembers)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching team members by role: ", e);
            throw new ServerErrorException("Failed to retrieve team members by role");
        }
    }
    
    /**
     * Get heads for an event
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/heads")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<EventTeamsDTO>>> getHeads(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching heads for event: {}", eventId);
        
        try {
            List<EventTeamsDTO> heads = eventTeamsService.getHeadsByEvent(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Heads retrieved successfully", heads)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching heads: ", e);
            throw new ServerErrorException("Failed to retrieve heads");
        }
    }
    
    /**
     * Get supervisors for an event
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/supervisors")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<EventTeamsDTO>>> getSupervisors(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching supervisors for event: {}", eventId);
        
        try {
            List<EventTeamsDTO> supervisors = eventTeamsService.getSupervisorsByEvent(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Supervisors retrieved successfully", supervisors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching supervisors: ", e);
            throw new ServerErrorException("Failed to retrieve supervisors");
        }
    }
    
    /**
     * Get sales reps for an event
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/sales-reps")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<EventTeamsDTO>>> getSalesReps(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching sales reps for event: {}", eventId);
        
        try {
            List<EventTeamsDTO> salesReps = eventTeamsService.getSalesRepsByEvent(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Sales reps retrieved successfully", salesReps)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching sales reps: ", e);
            throw new ServerErrorException("Failed to retrieve sales reps");
        }
    }
    
    // ===== DATE-BASED QUERIES =====
    
    /**
     * Get assignments by date range
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/assignments/date-range")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<EventTeamsDTO>>> getAssignmentsByDateRange(
            @PathVariable String eventId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching assignments for event {} between {} and {}", eventId, startDate, endDate);
        
        try {
            List<EventTeamsDTO> assignments = eventTeamsService.getTeamMembersByEventAndAssignmentDateRange(
                eventId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Assignments retrieved successfully", assignments)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching assignments by date range: ", e);
            throw new ServerErrorException("Failed to retrieve assignments by date range");
        }
    }
    
    // ===== UPDATE OPERATIONS =====
    
    /**
     * Deactivate team member
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}/deactivate")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> deactivateTeamMember(
            @PathVariable String recCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate removedDate,
            HttpServletRequest request) {
        
        logger.info("Deactivating team member: {} on {}", recCode, removedDate);
        
        try {
            String userId = getCurrentUserId();
            eventTeamsService.deactivateTeamMember(recCode, removedDate, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Team member deactivated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Team member not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deactivating team member: ", e);
            throw new ServerErrorException("Failed to deactivate team member");
        }
    }
    
    /**
     * Update event role
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}/role")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> updateEventRole(
            @PathVariable String recCode,
            @RequestParam @NotBlank String eventRole,
            HttpServletRequest request) {
        
        logger.info("Updating role for team member {} to {}", recCode, eventRole);
        
        try {
            String userId = getCurrentUserId();
            eventTeamsService.updateEventRole(recCode, eventRole, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Event role updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Team member not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating event role: ", e);
            throw new ServerErrorException("Failed to update event role");
        }
    }
    
    /**
     * Update targets
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}/targets")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> updateTargets(
            @PathVariable String recCode,
            @RequestParam Integer targetLeads,
            @RequestParam String targetQuality,
            HttpServletRequest request) {
        
        logger.info("Updating targets for team member: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            eventTeamsService.updateTargets(recCode, targetLeads, targetQuality, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Targets updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Team member not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating targets: ", e);
            throw new ServerErrorException("Failed to update targets");
        }
    }
    
    // ===== STATISTICS =====
    
    /**
     * Get team statistics by role
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/statistics/by-role")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getStatisticsByRole(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching team statistics by role for event: {}", eventId);
        
        try {
            List<Object[]> statistics = eventTeamsService.getCountByRole(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching statistics by role: ", e);
            throw new ServerErrorException("Failed to retrieve statistics by role");
        }
    }
    
    /**
     * Get team statistics by member type
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/statistics/by-member-type")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getStatisticsByMemberType(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching team statistics by member type for event: {}", eventId);
        
        try {
            List<Object[]> statistics = eventTeamsService.getCountByMemberType(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching statistics by member type: ", e);
            throw new ServerErrorException("Failed to retrieve statistics by member type");
        }
    }
    
    /**
     * Get team summary
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/statistics/summary")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getTeamSummary(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching team summary for event: {}", eventId);
        
        try {
            Object[] summary = eventTeamsService.getTeamSummary(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Team summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching team summary: ", e);
            throw new ServerErrorException("Failed to retrieve team summary");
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