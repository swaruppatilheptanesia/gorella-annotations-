package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.EventDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.Events;
import com.heptanesia.gorealla.repository.TreeNodesRepository;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.repository.EventsRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class EventsServiceImpl implements EventService {
    
    private static final Logger logger = LoggerFactory.getLogger(EventsServiceImpl.class);
    
    @Autowired
    private EventsRepository eventsRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    @Override
    public EventDTO createEvent(EventDTO eventsDTO) {
        logger.info("Creating new event: {}", eventsDTO.getEventName());
        
//        validateEvent(eventsDTO);
        
        Events event = new Events();
        mapDtoToEntity(eventsDTO, event);
        event.setInsertUser(getCurrentUserId());
        
        Events savedEvent = eventsRepository.save(event);
        
        return mapEntityToDto(savedEvent);
    }
    
    @Override
    public EventDTO updateEvent(String recCode, EventDTO eventsDTO) {
        logger.info("Updating event: {}", recCode);
        
        Events event = getEventEntityById(recCode);
        
        validateEvent(eventsDTO);
        
        mapDtoToEntity(eventsDTO, event);
        event.setUpdateUser(getCurrentUserId());
        
        Events updatedEvent = eventsRepository.save(event);
        
        return mapEntityToDto(updatedEvent);
    }
    
    @Override
    public EventDTO getEventById(String recCode) {
        Events event = getEventEntityById(recCode);
        return mapEntityToDto(event);
    }
    
    @Override
    public Page<EventDTO> getAllEvents(Pageable pageable) {
        return eventsRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteEvent(String recCode, String userId) {
        logger.info("Deleting event: {}", recCode);
        
        Events event = getEventEntityById(recCode);
        event.setActiveFlag(false);
        event.setUpdateUser(userId);
        eventsRepository.save(event);
    }
    
    @Override
    public List<EventDTO> getEventsByStatus(String eventStatus) {
        return eventsRepository.findByEventStatusAndActiveFlag(eventStatus, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventDTO> getEventsByStatus(String eventStatus, Pageable pageable) {
        return eventsRepository.findByEventStatusAndActiveFlag(eventStatus, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    
    @Override
    public List<EventDTO> getEventsByManager(String managerId) {
        return eventsRepository.findByEventManagerAndActiveFlag(managerId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventDTO> getEventsByManager(String managerId, Pageable pageable) {
        return eventsRepository.findByEventManagerAndActiveFlag(managerId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventDTO> getEventsByDateRange(LocalDate startDate, LocalDate endDate) {
        return eventsRepository.findEventsByDateRange(startDate, endDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventDTO> getOngoingEvents() {
        return eventsRepository.findOngoingEvents(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventDTO> getOngoingEvents(Pageable pageable) {
        return eventsRepository.findOngoingEvents(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventDTO> getUpcomingEvents() {
        return eventsRepository.findUpcomingEvents(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventDTO> getUpcomingEvents(Pageable pageable) {
        return eventsRepository.findUpcomingEvents(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventDTO> getCompletedEvents() {
        return eventsRepository.findCompletedEvents(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventDTO> getCompletedEvents(Pageable pageable) {
        return eventsRepository.findCompletedEvents(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventDTO> getEventsByLinkedProject(String projectId) {
        return eventsRepository.findByLinkedProjectIdAndActiveFlag(projectId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventDTO> searchEvents(String searchTerm, Pageable pageable) {
        return eventsRepository.searchEvents(searchTerm, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<EventDTO> searchEventsWithFilters(
            String searchTerm,
            String eventType,
            String eventStatus,
            String eventManager,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {
        return eventsRepository.searchEventsWithFilters(
                searchTerm,
                eventType,
                eventStatus,
                eventManager,
                startDate,
                endDate,
                true,
                pageable
        ).map(this::mapEntityToDto);
    }
    
    @Override
    public void updateEventStatus(String eventId, String eventStatus, String userId) {
        logger.info("Updating event {} status to {}", eventId, eventStatus);
        
        Events event = getEventEntityById(eventId);
        event.setEventStatus(eventStatus);
        event.setUpdateUser(userId);
        eventsRepository.save(event);
    }
    
    @Override
    public void updateEventManager(String eventId, String eventManager, String userId) {
        logger.info("Updating event {} manager to {}", eventId, eventManager);
        
        Events event = getEventEntityById(eventId);
        
        // Validate the new manager exists
        if (!userRepository.existsById(eventManager)) {
            throw new ResourceNotFoundException("User", eventManager);
        }
        
        event.setEventManager(eventManager);
        event.setUpdateUser(userId);
        eventsRepository.save(event);
    }
    
    @Override
    public boolean isEventNameExists(String eventName, String excludeId) {
        if (excludeId == null) {
            excludeId = "";
        }
        return eventsRepository.existsByEventName(eventName, excludeId);
    }
    
    @Override
    public boolean isEventLocationOverlapping(String location, LocalDate startDate, LocalDate endDate, String excludeId) {
        if (excludeId == null) {
            excludeId = "";
        }
        return eventsRepository.existsOverlappingEventAtLocation(location, startDate, endDate, excludeId);
    }
    
    @Override
    public Object[] getEventSummaryStatistics() {
        return eventsRepository.getEventSummaryStatistics(true);
    }
    
    @Override
    public List<Object[]> getEventCountsByManager() {
        return eventsRepository.getEventCountsByManager(true);
    }
    
    
    // Helper methods
    
    private Events getEventEntityById(String recCode) {
        return eventsRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("Event", recCode));
    }
    
    private void validateEvent(EventDTO dto) {
        if (dto.getStartDate() != null && dto.getEndDate() != null) {
            if (dto.getEndDate().isBefore(dto.getStartDate())) {
                throw new ValidationException("End date must be after start date");
            }
        }
        
        if (dto.getEventManager() != null) {
            if (!userRepository.existsById(dto.getEventManager())) {
                throw new ResourceNotFoundException("User", dto.getEventManager());
            }
        }
        
        if (dto.getLinkedProjectId() != null) {
            if (!projectNodesRepository.existsById(dto.getLinkedProjectId())) {
                throw new ResourceNotFoundException("TreeNode", dto.getLinkedProjectId());
            }
        }
    }
    
    private EventDTO mapEntityToDto(Events entity) {
        EventDTO dto = new EventDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventName(entity.getEventName());
        dto.setEventDescription(entity.getEventDescription());
        dto.setEventType(entity.getEventType());
        dto.setLinkedProjectId(entity.getLinkedProjectId());
        dto.setEventLocation(entity.getEventLocation());
        dto.setVenueDetails(entity.getVenueDetails());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setTimeZone(entity.getTimeZone());
        dto.setEventStatus(entity.getEventStatus());
        dto.setEventManager(entity.getEventManager());
        dto.setHasChecklist(entity.getHasChecklist());
        dto.setChecklistTemplateId(entity.getChecklistTemplateId());
        dto.setAllowChecklistModification(entity.getAllowChecklistModification());
        dto.setBoothNumber(entity.getBoothNumber());
        dto.setExpectedFootfall(entity.getExpectedFootfall());
        dto.setTargetLeads(entity.getTargetLeads());
        dto.setEventBudget(entity.getEventBudget());
        dto.setEventTags(entity.getEventTags());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Set computed fields
        dto.setIsOngoing(entity.isOngoing());
        dto.setIsUpcoming(entity.isUpcoming());
        dto.setIsCompleted(entity.isCompleted());
        
        // Set related entity names if available
        if (entity.getEventManagerUser() != null) {
            dto.setEventManagerName(entity.getEventManagerUser().getShortName());
        }
        
        if (entity.getLinkedProject() != null) {
            dto.setLinkedProjectName(entity.getLinkedProject().getNodeName());
        }
        
        return dto;
    }
    
    private void mapDtoToEntity(EventDTO dto, Events entity) {
        if (dto.getEventName() != null) entity.setEventName(dto.getEventName());
        if (dto.getEventDescription() != null) entity.setEventDescription(dto.getEventDescription());
        if (dto.getEventType() != null) entity.setEventType(dto.getEventType());
        if (dto.getLinkedProjectId() != null) entity.setLinkedProjectId(dto.getLinkedProjectId());
        if (dto.getEventLocation() != null) entity.setEventLocation(dto.getEventLocation());
        if (dto.getVenueDetails() != null) entity.setVenueDetails(dto.getVenueDetails());
        if (dto.getStartDate() != null) entity.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) entity.setEndDate(dto.getEndDate());
        if (dto.getTimeZone() != null) entity.setTimeZone(dto.getTimeZone());
        if (dto.getEventStatus() != null) entity.setEventStatus(dto.getEventStatus());
        if (dto.getEventManager() != null) entity.setEventManager(dto.getEventManager());
        if (dto.getHasChecklist() != null) entity.setHasChecklist(dto.getHasChecklist());
        if (dto.getChecklistTemplateId() != null) entity.setChecklistTemplateId(dto.getChecklistTemplateId());
        if (dto.getAllowChecklistModification() != null) entity.setAllowChecklistModification(dto.getAllowChecklistModification());
        if (dto.getBoothNumber() != null) entity.setBoothNumber(dto.getBoothNumber());
        if (dto.getExpectedFootfall() != null) entity.setExpectedFootfall(dto.getExpectedFootfall());
        if (dto.getTargetLeads() != null) entity.setTargetLeads(dto.getTargetLeads());
        if (dto.getEventBudget() != null) entity.setEventBudget(dto.getEventBudget());
        if (dto.getEventTags() != null) entity.setEventTags(dto.getEventTags());
    }
}