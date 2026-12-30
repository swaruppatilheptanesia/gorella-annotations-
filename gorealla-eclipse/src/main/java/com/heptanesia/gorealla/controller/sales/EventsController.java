package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.sales.EventDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.EventService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sales/events")
public class EventsController {
    
    private static final Logger logger = LoggerFactory.getLogger(EventsController.class);
    
    private final EventService eventService;
    private final ApiResponseBuilder responseBuilder;
    
    public EventsController(EventService eventService, ApiResponseBuilder responseBuilder) {
        this.eventService = eventService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CRUD OPERATIONS =====
    
    /**
     * Create new event
     * Authorization: Admin, Head, Supervisor
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<EventDTO>> createEvent(
            @Valid @RequestBody EventDTO eventDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new event: {}", eventDTO.getEventName());
        
        try {
            EventDTO createdEvent = eventService.createEvent(eventDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Event created successfully", createdEvent)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate event: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating event: ", e);
            throw new ServerErrorException("Failed to create event");
        }
    }
    
    /**
     * Get event by ID
     * Authorization: All roles
     */
    @GetMapping("/{recCode}")
	@PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<EventDTO>> getEventById(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Fetching event with ID: {}", recCode);
        
        try {
            EventDTO event = eventService.getEventById(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Event retrieved successfully", event)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Event not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching event: ", e);
            throw new ServerErrorException("Failed to retrieve event");
        }
    }
    
    /**
     * Get all events with pagination
     * Authorization: All roles
     */
    @GetMapping
//    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching all events (page: {}, size: {})", page, size);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventDTO> events = eventService.getAllEvents(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching events: ", e);
            throw new ServerErrorException("Failed to retrieve events");
        }
    }
    
    /**
     * Update event
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<EventDTO>> updateEvent(
            @PathVariable String recCode,
            @Valid @RequestBody EventDTO eventDTO,
            HttpServletRequest request) {
        
        logger.info("Updating event: {}", recCode);
        
        try {
            EventDTO updatedEvent = eventService.updateEvent(recCode, eventDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Event updated successfully", updatedEvent)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Event not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating event: ", e);
            throw new ServerErrorException("Failed to update event");
        }
    }
    
    /**
     * Delete event (soft delete)
     * Authorization: Admin only
     */
    @DeleteMapping("/{recCode}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Deleting event: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            eventService.deleteEvent(recCode, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Event deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Event not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting event: ", e);
            throw new ServerErrorException("Failed to delete event");
        }
    }
    
    // ===== STATUS-BASED QUERIES =====
    
    /**
     * Get events by status
     * Authorization: All roles
     */
    @GetMapping("/status/{eventStatus}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getEventsByStatus(
            @PathVariable String eventStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching events with status: {}", eventStatus);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventDTO> events = eventService.getEventsByStatus(eventStatus, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching events by status: ", e);
            throw new ServerErrorException("Failed to retrieve events by status");
        }
    }
    
    /**
     * Get ongoing events
     * Authorization: All roles
     */
    @GetMapping("/ongoing")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getOngoingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching ongoing events");
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventDTO> events = eventService.getOngoingEvents(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Ongoing events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching ongoing events: ", e);
            throw new ServerErrorException("Failed to retrieve ongoing events");
        }
    }
    
    /**
     * Get upcoming events
     * Authorization: All roles
     */
    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching upcoming events");
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventDTO> events = eventService.getUpcomingEvents(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Upcoming events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching upcoming events: ", e);
            throw new ServerErrorException("Failed to retrieve upcoming events");
        }
    }
    
    /**
     * Get completed events
     * Authorization: All roles
     */
    @GetMapping("/completed")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getCompletedEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "endDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching completed events");
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventDTO> events = eventService.getCompletedEvents(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Completed events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching completed events: ", e);
            throw new ServerErrorException("Failed to retrieve completed events");
        }
    }
    
    /**
     * Get events by date range
     * Authorization: All roles
     */
    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<EventDTO>>> getEventsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching events between {} and {}", startDate, endDate);
        
        try {
            List<EventDTO> events = eventService.getEventsByDateRange(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching events by date range: ", e);
            throw new ServerErrorException("Failed to retrieve events by date range");
        }
    }
    
    // ===== MANAGER-BASED QUERIES =====
    
    /**
     * Get events by manager
     * Authorization: Admin, Head, Supervisor, or own ID
     */
    @GetMapping("/manager/{managerId}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor') or #managerId == authentication.principal.id")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getEventsByManager(
            @PathVariable String managerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching events for manager: {}", managerId);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventDTO> events = eventService.getEventsByManager(managerId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching events by manager: ", e);
            throw new ServerErrorException("Failed to retrieve events by manager");
        }
    }
    
    // ===== SEARCH OPERATIONS =====
    
    /**
     * Search events with filters
     * Authorization: All roles
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> searchEvents(
            @RequestParam(required = false, defaultValue = "") String searchTerm,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String eventStatus,
            @RequestParam(required = false) String eventManager,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Searching events with term: {}", searchTerm);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<EventDTO> events = eventService.searchEventsWithFilters(
                searchTerm, eventType, eventStatus, eventManager, startDate, endDate, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Events retrieved successfully", events)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching events: ", e);
            throw new ServerErrorException("Failed to search events");
        }
    }
    
    // ===== UPDATE OPERATIONS =====
    
    /**
     * Update event status
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{eventId}/status")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> updateEventStatus(
            @PathVariable String eventId,
            @RequestParam @NotBlank String eventStatus,
            HttpServletRequest request) {
        
        logger.info("Updating status for event {} to {}", eventId, eventStatus);
        
        try {
            String userId = getCurrentUserId();
            eventService.updateEventStatus(eventId, eventStatus, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Event status updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Event not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating event status: ", e);
            throw new ServerErrorException("Failed to update event status");
        }
    }
    
    /**
     * Update event manager
     * Authorization: Admin, Head
     */
    @PutMapping("/{eventId}/manager")
    @PreAuthorize("hasAnyRole('Admin', 'Head')")
    public ResponseEntity<ApiResponse<Void>> updateEventManager(
            @PathVariable String eventId,
            @RequestParam @NotBlank String eventManager,
            HttpServletRequest request) {
        
        logger.info("Updating manager for event {} to {}", eventId, eventManager);
        
        try {
            String userId = getCurrentUserId();
            eventService.updateEventManager(eventId, eventManager, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Event manager updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating event manager: ", e);
            throw new ServerErrorException("Failed to update event manager");
        }
    }
    
    // ===== STATISTICS =====
    
    /**
     * Get event statistics summary
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/statistics/summary")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getEventStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching event statistics");
        
        try {
            Object[] statistics = eventService.getEventSummaryStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Event statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching event statistics: ", e);
            throw new ServerErrorException("Failed to retrieve event statistics");
        }
    }
    
    /**
     * Get event counts by manager
     * Authorization: Admin, Head
     */
    @GetMapping("/statistics/by-manager")
    @PreAuthorize("hasAnyRole('Admin', 'Head')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getEventCountsByManager(
            HttpServletRequest request) {
        
        logger.info("Fetching event counts by manager");
        
        try {
            List<Object[]> counts = eventService.getEventCountsByManager();
            return ResponseEntity.ok(
                responseBuilder.success("Event counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching event counts by manager: ", e);
            throw new ServerErrorException("Failed to retrieve event counts by manager");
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