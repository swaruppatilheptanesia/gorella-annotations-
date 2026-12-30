package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.EventDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface EventService {
    
    // Basic CRUD operations
    EventDTO createEvent(EventDTO eventDTO);
    EventDTO updateEvent(String recCode, EventDTO eventDTO);
    EventDTO getEventById(String recCode);
    Page<EventDTO> getAllEvents(Pageable pageable);
    void deleteEvent(String recCode, String userId);
    
    // Status-based queries
    Page<EventDTO> getEventsByStatus(String eventStatus, Pageable pageable);
    List<EventDTO> getEventsByStatus(String eventStatus);
    
    // Date-based queries
    List<EventDTO> getOngoingEvents();
    Page<EventDTO> getOngoingEvents(Pageable pageable);
    List<EventDTO> getUpcomingEvents();
    Page<EventDTO> getUpcomingEvents(Pageable pageable);
    List<EventDTO> getCompletedEvents();
    Page<EventDTO> getCompletedEvents(Pageable pageable);
    List<EventDTO> getEventsByDateRange(LocalDate startDate, LocalDate endDate);
    
    // Event manager queries
    Page<EventDTO> getEventsByManager(String managerId, Pageable pageable);
    List<EventDTO> getEventsByManager(String managerId);
    
    // Project-based queries
    List<EventDTO> getEventsByLinkedProject(String projectId);
    
    // Search and filter
    Page<EventDTO> searchEvents(String searchTerm, Pageable pageable);
    Page<EventDTO> searchEventsWithFilters(
            String searchTerm,
            String eventType,
            String eventStatus,
            String eventManager,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );
    
    // Event management operations
    void updateEventStatus(String eventId, String eventStatus, String userId);
    void updateEventManager(String eventId, String eventManager, String userId);
    
    // Validation
    boolean isEventNameExists(String eventName, String excludeId);
    boolean isEventLocationOverlapping(String location, LocalDate startDate, LocalDate endDate, String excludeId);
    
    // Statistics
    Object[] getEventSummaryStatistics();
    List<Object[]> getEventCountsByManager();
}