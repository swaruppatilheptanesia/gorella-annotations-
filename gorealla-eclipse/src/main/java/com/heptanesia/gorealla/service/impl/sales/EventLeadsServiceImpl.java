package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.EventDTO;
import com.heptanesia.gorealla.dto.sales.EventLeadsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.EventLeadsService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import com.heptanesia.gorealla.config.LeadConversationConfig;


@Service
@Transactional
public class EventLeadsServiceImpl implements EventLeadsService {
    
    private static final Logger logger = LoggerFactory.getLogger(EventLeadsServiceImpl.class);
    
    @Autowired
    private EventLeadsRepository eventLeadsRepository;
    
    @Autowired
    private EventsRepository eventsRepository;
    
    @Autowired
    private LeadsRepository leadsRepository;
    
    @Autowired
    private EventTeamsRepository eventTeamsRepository;
    
    @Autowired
    private LeadConversationConfig leadConversationConfig;

    @Autowired
    private EventService eventsService; // To validate eventId exists
    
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
    public EventLeadsDTO createEventLead(EventLeadsDTO eventLeadsDTO) {
        logger.info("Creating event lead for event: {} and lead: {}", 
                   eventLeadsDTO.getEventId(), eventLeadsDTO.getLeadId());
        
        validateEventLead(eventLeadsDTO);
        
        if (eventLeadsRepository.existsByEventIdAndLeadIdAndActiveFlag(
                eventLeadsDTO.getEventId(), eventLeadsDTO.getLeadId(), true)) {
            throw new DuplicateResourceException("EventLead", 
                    "eventId-leadId", eventLeadsDTO.getEventId() + "-" + eventLeadsDTO.getLeadId());
        }
        
        EventLeads eventLead = new EventLeads();
        mapDtoToEntity(eventLeadsDTO, eventLead);
        eventLead.setInsertUser(getCurrentUserId());
        
        EventLeads savedEventLead = eventLeadsRepository.save(eventLead);
        
        return mapEntityToDto(savedEventLead);
    }
    
    @Override
    public EventLeadsDTO updateEventLead(String recCode, EventLeadsDTO eventLeadsDTO) {
        logger.info("Updating event lead: {}", recCode);
        
        EventLeads eventLead = getEventLeadEntityById(recCode);
        
        mapDtoToEntity(eventLeadsDTO, eventLead);
        eventLead.setUpdateUser(getCurrentUserId());
        
        EventLeads updatedEventLead = eventLeadsRepository.save(eventLead);
        
        return mapEntityToDto(updatedEventLead);
    }
    
    @Override
    public EventLeadsDTO getEventLeadById(String recCode) {
        EventLeads eventLead = getEventLeadEntityById(recCode);
        return mapEntityToDto(eventLead);
    }
    
    @Override
    public EventLeadsDTO getEventLeadByIdWithDetails(String recCode) {
        EventLeads eventLead = eventLeadsRepository.findByIdWithAllDetails(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("EventLead", recCode));
        return mapEntityToDto(eventLead);
    }
    
    @Override
    public Page<EventLeadsDTO> getAllEventLeads(Pageable pageable) {
        // Repository doesn't have findByActiveFlag(Boolean, Pageable), so get all and filter
        return eventLeadsRepository.findAll(pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteEventLead(String recCode, String userId) {
        logger.info("Deleting event lead: {}", recCode);
        
        EventLeads eventLead = getEventLeadEntityById(recCode);
        eventLead.setActiveFlag(false);
        eventLead.setUpdateUser(userId);
        eventLeadsRepository.save(eventLead);
    }
    
    @Override
    public List<EventLeadsDTO> getLeadsByEvent(String eventId) {
        return eventLeadsRepository.findByEventIdAndActiveFlag(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventLeadsDTO> getLeadsByEvent(String eventId, Pageable pageable) {
        logger.info("Fetching leads for event: {}", eventId);
        
        // Check if current user is External Person
        if (isExternalPerson()) {
            String externalPersonId = getCurrentUserId();
            logger.info("External person access - filtering by creator: {}", externalPersonId);
            
            // Return only leads created by this external person
            return eventLeadsRepository.findByEventIdAndCreatedByExternalPerson(
                eventId, 
                externalPersonId, 
                true, 
                pageable
            ).map(this::mapEntityToDto);
        }
        
        // For all other roles, return all leads
        return eventLeadsRepository.findByEventIdAndActiveFlag(eventId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public EventLeadsDTO getEventLeadByEventAndLead(String eventId, String leadId) {
        EventLeads eventLead = eventLeadsRepository.findByEventIdAndLeadIdAndActiveFlag(eventId, leadId, true)
                .orElseThrow(() -> new ResourceNotFoundException("EventLead", eventId + "-" + leadId));
        return mapEntityToDto(eventLead);
    }
    
    // Temperature queries - renamed to match interface
    @Override
    public List<EventLeadsDTO> getLeadsByEventAndTemperature(String eventId, String temperatureCategory) {
        return eventLeadsRepository.findByEventIdAndTemperatureCategoryAndActiveFlag(
                eventId, temperatureCategory, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventLeadsDTO> getLeadsByEventAndTemperature(String eventId, String temperatureCategory, Pageable pageable) {
        return eventLeadsRepository.findByEventIdAndTemperatureCategoryAndActiveFlag(
                eventId, temperatureCategory, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventLeadsDTO> getHotLeads(String eventId) {
        return eventLeadsRepository.findHotLeads(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventLeadsDTO> getHotLeads(String eventId, Pageable pageable) {
        if (isExternalPerson()) {
            String externalPersonId = getCurrentUserId();
            return eventLeadsRepository.findByEventIdAndTemperatureCategoryAndInsertUser(
                eventId, "Hot", externalPersonId, true, pageable
            ).map(this::mapEntityToDto);
        }
        return eventLeadsRepository.findByEventIdAndTemperatureCategoryAndActiveFlag(
            eventId, "Hot", true, pageable
        ).map(this::mapEntityToDto);
    }
    
    
    
    @Override
    public List<EventLeadsDTO> getLeadsByTemperatureScoreRange(String eventId, BigDecimal minScore, BigDecimal maxScore) {
        return eventLeadsRepository.findByTemperatureScoreRange(eventId, minScore, maxScore, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object[]> getCountByTemperatureCategory(String eventId) {
        return eventLeadsRepository.countByTemperatureCategory(eventId, true);
    }
    
    // Status queries
    @Override
    public List<EventLeadsDTO> getLeadsByEventAndStatus(String eventId, String leadStatus) {
        return eventLeadsRepository.findByEventIdAndLeadStatusAndActiveFlag(eventId, leadStatus, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventLeadsDTO> getLeadsByEventAndStatus(String eventId, String leadStatus, Pageable pageable) {
        return eventLeadsRepository.findByEventIdAndLeadStatusAndActiveFlag(eventId, leadStatus, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<Object[]> getCountByLeadStatus(String eventId) {
        return eventLeadsRepository.countByLeadStatus(eventId, true);
    }
    
    // Priority queries
    @Override
    public List<EventLeadsDTO> getLeadsByEventAndPriority(String eventId, String leadPriority) {
        return eventLeadsRepository.findByEventIdAndLeadPriorityAndActiveFlag(eventId, leadPriority, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventLeadsDTO> getLeadsByEventAndPriority(String eventId, String leadPriority, Pageable pageable) {
        return eventLeadsRepository.findByEventIdAndLeadPriorityAndActiveFlag(eventId, leadPriority, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventLeadsDTO> getHighPriorityLeads(String eventId) {
        return eventLeadsRepository.findHighPriorityLeads(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Assignment queries
    @Override
    public List<EventLeadsDTO> getLeadsByAssignedTeamMember(String teamMemberId) {
        return eventLeadsRepository.findByAssignedTeamMemberIdAndActiveFlag(teamMemberId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventLeadsDTO> getLeadsByAssignedTeamMember(String teamMemberId, Pageable pageable) {
        return eventLeadsRepository.findByAssignedTeamMemberIdAndActiveFlag(teamMemberId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventLeadsDTO> getLeadsByEventAndAssignedTeamMember(String eventId, String teamMemberId) {
        return eventLeadsRepository.findByEventIdAndAssignedTeamMemberId(eventId, teamMemberId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventLeadsDTO> getUnassignedLeads(String eventId) {
        return eventLeadsRepository.findUnassignedLeads(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object[]> getCountByTeamMember(String eventId) {
        return eventLeadsRepository.countByTeamMember(eventId, true);
    }
    
    // Checklist queries
    @Override
    public List<EventLeadsDTO> getLeadsByChecklistCompletionRange(String eventId, BigDecimal minCompletion, BigDecimal maxCompletion) {
        return eventLeadsRepository.findByChecklistCompletionRange(eventId, minCompletion, maxCompletion, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventLeadsDTO> getIncompleteChecklists(String eventId) {
        return eventLeadsRepository.findIncompleteChecklists(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Interaction queries
    @Override
    public List<EventLeadsDTO> getLeadsWithNoInteractions(String eventId) {
        return eventLeadsRepository.findLeadsWithNoInteractions(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventLeadsDTO> getLeadsByInteractionCountRange(String eventId, Integer minInteractions, Integer maxInteractions) {
        return eventLeadsRepository.findByInteractionCountRange(eventId, minInteractions, maxInteractions, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventLeadsDTO> getRecentlyInteractedLeads(String eventId, LocalDateTime sinceDate) {
        return eventLeadsRepository.findRecentlyInteracted(eventId, sinceDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // AI Analysis queries
    @Override
    public List<EventLeadsDTO> getLeadsRequiringReanalysis(String eventId) {
        return eventLeadsRepository.findRequiringReanalysis(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventLeadsDTO> getLeadsRequiringReanalysis(String eventId, Pageable pageable) {
        return eventLeadsRepository.findRequiringReanalysis(eventId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventLeadsDTO> getLeadsNeverAnalyzed(String eventId) {
        return eventLeadsRepository.findNeverAnalyzed(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Follow-up queries
    @Override
    public List<EventLeadsDTO> getLeadsNeedingFollowUp(String eventId, LocalDate date) {
        return eventLeadsRepository.findNeedingFollowUp(eventId, date, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventLeadsDTO> getOverdueFollowUps(String eventId) {
        return eventLeadsRepository.findOverdueFollowUps(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Search
    @Override
    public Page<EventLeadsDTO> searchLeadsWithFilters(
            String eventId,
            String searchTerm,
            String temperatureCategory,
            String leadStatus,
            String assignedTeamMemberId,
            BigDecimal minScore,
            BigDecimal maxScore,
            Pageable pageable) {
        return eventLeadsRepository.searchWithFilters(
                eventId, searchTerm, temperatureCategory, leadStatus, 
                assignedTeamMemberId, minScore, maxScore, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    // Update operations - FIXED parameter names to match interface
    @Override
    public void updateTemperature(String recCode, String category, BigDecimal score, String userId) {
        eventLeadsRepository.updateTemperature(recCode, category, score, userId);
    }
    
    @Override
    public void markForReanalysis(String recCode) {
        eventLeadsRepository.markForReanalysis(recCode);
    }
    
    @Override
    public void updateAfterAnalysis(String recCode, LocalDateTime analyzedDate) {
        eventLeadsRepository.updateAfterAnalysis(recCode, analyzedDate);
    }
    
    @Override
    public void updateAssignment(String recCode, String teamMemberId, LocalDateTime assignmentDate, String userId) {
        eventLeadsRepository.updateAssignment(recCode, teamMemberId, assignmentDate, userId);
    }
    
    @Override
    public void updateLeadStatus(String recCode, String leadStatus, String userId) {
        eventLeadsRepository.updateLeadStatus(recCode, leadStatus, userId);
    }
    
    @Override
    public void updateFollowUp(String recCode, LocalDate followUpDate, String followUpNotes, String userId) {
        eventLeadsRepository.updateFollowUp(recCode, followUpDate, followUpNotes, userId);
    }
    
    // Validation
    @Override
    public boolean isLeadExistsInEvent(String eventId, String leadId) {
        return eventLeadsRepository.existsByEventIdAndLeadIdAndActiveFlag(eventId, leadId, true);
    }
    
    // Statistics - FIXED method name to match interface
    @Override
    public Object[] getEventLeadsSummary(String eventId) {
        return eventLeadsRepository.getEventLeadsSummary(eventId, true);
    }
    
    @Override
    public List<Object[]> getTemperatureDistribution(String eventId) {
        return eventLeadsRepository.getTemperatureDistribution(eventId, true);
    }
    
    // Helper methods
    
    private EventLeads getEventLeadEntityById(String recCode) {
        return eventLeadsRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("EventLead", recCode));
    }
    
    private void validateEventLead(EventLeadsDTO dto) {
        if (!eventsRepository.existsById(dto.getEventId())) {
            throw new ResourceNotFoundException("Event", dto.getEventId());
        }
        
        if (!leadsRepository.existsById(dto.getLeadId())) {
            throw new ResourceNotFoundException("Lead", dto.getLeadId());
        }
        
        if (dto.getAssignedTeamMemberId() != null) {
            if (!eventTeamsRepository.existsById(dto.getAssignedTeamMemberId())) {
                throw new ResourceNotFoundException("EventTeam", dto.getAssignedTeamMemberId());
            }
        }
    }
    
    /**
     * Create EventLead with default values for conversation-based creation
     * Used when a user sends their first message to create a new lead
     */
    @Override
    public EventLeadsDTO createWithDefaults(String eventId, String assignedTeamMemberId) {
        logger.info("Creating EventLead with defaults for eventId: {}, assignedTo: {}", 
                   eventId, assignedTeamMemberId);
        
        try {
            // Validate that event exists
            EventDTO event = eventsService.getEventById(eventId);
            if (event == null) {
                throw new ResourceNotFoundException("Event not found with ID: " + eventId, assignedTeamMemberId);
            }
            
            // Get default values from configuration
            String defaultTempCategory = leadConversationConfig.getDefault().getTemperatureCategory();
            String defaultLeadStatus = leadConversationConfig.getDefault().getLeadStatus();
            String defaultLeadPriority = leadConversationConfig.getDefault().getLeadPriority();
            Integer followupDays = leadConversationConfig.getDefault().getFollowupDays();
            
            // Create new EventLeads entity
            EventLeads eventLead = new EventLeads();
            
            // Set basic fields
            eventLead.setEventId(eventId);
            eventLead.setLeadId(null); // Don't use Leads table
            
            // Set temperature fields
            eventLead.setTemperatureCategory(defaultTempCategory); // "New"
            eventLead.setTemperatureScore(BigDecimal.ZERO); // 0
            
            // Set lead status and priority
            eventLead.setLeadStatus(defaultLeadStatus); // "New"
            eventLead.setLeadPriority(defaultLeadPriority); // "Medium"
            
            // Set assignment
            eventLead.setAssignedTeamMemberId(assignedTeamMemberId);
            eventLead.setAssignmentDate(LocalDateTime.now());
            
            // Set dates
            eventLead.setLastInteractionDate(LocalDateTime.now());
            eventLead.setFirstInteractionDate(LocalDateTime.now());
            eventLead.setLastInteractionDate(LocalDateTime.now());
            eventLead.setNextFollowUpDate(LocalDate.now().plusDays(followupDays)); // Now + 2 days (default)
            
            // Set counters
            eventLead.setTotalInteractions(0);
            eventLead.setTotalInteractions(0);
            eventLead.setChecklistCompletionPercentage(BigDecimal.ZERO);
            
            // Set flags
            eventLead.setRequiresReanalysis(false);
            eventLead.setActiveFlag(true);
            
            // Set audit fields
            eventLead.setInsertUser(assignedTeamMemberId);
            eventLead.setInsertDate(LocalDateTime.now());
            eventLead.setRecCode(UUID.randomUUID().toString());
            
            // Save to database
            EventLeads savedEventLead = eventLeadsRepository.save(eventLead);
            
            // Convert to DTO
            EventLeadsDTO dto = mapEntityToDto(savedEventLead);
            dto.setEventName(event.getEventName()); // Set event name for response
            
            logger.info("EventLead created successfully with ID: {}", savedEventLead.getRecCode());
            
            return dto;
            
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error creating EventLead with defaults: ", e);
            throw new ServerErrorException("Failed to create EventLead: " + e.getMessage());}
        }
    
    
    private boolean isExternalPerson() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserPrincipal) {
            CustomUserPrincipal principal = (CustomUserPrincipal) auth.getPrincipal();
            return principal.isExternalPerson(); // Uses the isExternalPerson() helper method
        }
        return false;
    }

    
    
    



    
    
    private EventLeadsDTO mapEntityToDto(EventLeads entity) {
        EventLeadsDTO dto = new EventLeadsDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventId(entity.getEventId());
        dto.setLeadId(entity.getLeadId());
        dto.setTemperatureCategory(entity.getTemperatureCategory());
        dto.setTemperatureScore(entity.getTemperatureScore());
        dto.setLeadStatus(entity.getLeadStatus());
        dto.setLeadPriority(entity.getLeadPriority());
        dto.setAssignedTeamMemberId(entity.getAssignedTeamMemberId());
        dto.setAssignmentDate(entity.getAssignmentDate());
        dto.setFirstInteractionDate(entity.getFirstInteractionDate());
        dto.setLastInteractionDate(entity.getLastInteractionDate());
        dto.setTotalInteractions(entity.getTotalInteractions());
        dto.setTotalDuration(entity.getTotalDuration());
        dto.setChecklistCompletionPercentage(entity.getChecklistCompletionPercentage());
        dto.setMandatoryQuestionsAnswered(entity.getMandatoryQuestionsAnswered());
        dto.setTotalQuestionsAnswered(entity.getTotalQuestionsAnswered());
        dto.setLastAnalyzedDate(entity.getLastAnalyzedDate());
        dto.setAnalysisVersion(entity.getAnalysisVersion());
        dto.setRequiresReanalysis(entity.getRequiresReanalysis());
        dto.setNextFollowUpDate(entity.getNextFollowUpDate());
        dto.setFollowUpNotes(entity.getFollowUpNotes());
        dto.setEventSpecificNotes(entity.getEventSpecificNotes());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        if (entity.getEvent() != null) {
            dto.setEventName(entity.getEvent().getEventName());
        }
        
        if (entity.getLead() != null) {
            dto.setLeadName(entity.getLead().getFullName());
            dto.setLeadEmail(entity.getLead().getEmail());
            dto.setLeadMobile(entity.getLead().getMobile());
            dto.setLeadCompany(entity.getLead().getCompanyName());
        }
        
        return dto;
    }
    
    private void mapDtoToEntity(EventLeadsDTO dto, EventLeads entity) {
        if (dto.getEventId() != null) entity.setEventId(dto.getEventId());
        if (dto.getLeadId() != null) entity.setLeadId(dto.getLeadId());
        if (dto.getTemperatureCategory() != null) entity.setTemperatureCategory(dto.getTemperatureCategory());
        if (dto.getTemperatureScore() != null) entity.setTemperatureScore(dto.getTemperatureScore());
        if (dto.getLeadStatus() != null) entity.setLeadStatus(dto.getLeadStatus());
        if (dto.getLeadPriority() != null) entity.setLeadPriority(dto.getLeadPriority());
        if (dto.getAssignedTeamMemberId() != null) entity.setAssignedTeamMemberId(dto.getAssignedTeamMemberId());
        if (dto.getAssignmentDate() != null) entity.setAssignmentDate(dto.getAssignmentDate());
        if (dto.getFirstInteractionDate() != null) entity.setFirstInteractionDate(dto.getFirstInteractionDate());
        if (dto.getLastInteractionDate() != null) entity.setLastInteractionDate(dto.getLastInteractionDate());
        if (dto.getTotalInteractions() != null) entity.setTotalInteractions(dto.getTotalInteractions());
        if (dto.getTotalDuration() != null) entity.setTotalDuration(dto.getTotalDuration());
        if (dto.getChecklistCompletionPercentage() != null) entity.setChecklistCompletionPercentage(dto.getChecklistCompletionPercentage());
        if (dto.getMandatoryQuestionsAnswered() != null) entity.setMandatoryQuestionsAnswered(dto.getMandatoryQuestionsAnswered());
        if (dto.getTotalQuestionsAnswered() != null) entity.setTotalQuestionsAnswered(dto.getTotalQuestionsAnswered());
        if (dto.getLastAnalyzedDate() != null) entity.setLastAnalyzedDate(dto.getLastAnalyzedDate());
        if (dto.getAnalysisVersion() != null) entity.setAnalysisVersion(dto.getAnalysisVersion());
        if (dto.getRequiresReanalysis() != null) entity.setRequiresReanalysis(dto.getRequiresReanalysis());
        if (dto.getNextFollowUpDate() != null) entity.setNextFollowUpDate(dto.getNextFollowUpDate());
        if (dto.getFollowUpNotes() != null) entity.setFollowUpNotes(dto.getFollowUpNotes());
        if (dto.getEventSpecificNotes() != null) entity.setEventSpecificNotes(dto.getEventSpecificNotes());
    }
}