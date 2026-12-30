package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.EventLeadsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface EventLeadsService {
    
    // Basic CRUD operations
    EventLeadsDTO createEventLead(EventLeadsDTO eventLeadsDTO);
    EventLeadsDTO updateEventLead(String recCode, EventLeadsDTO eventLeadsDTO);
    EventLeadsDTO getEventLeadById(String recCode);
    EventLeadsDTO getEventLeadByIdWithDetails(String recCode);
    Page<EventLeadsDTO> getAllEventLeads(Pageable pageable);
    void deleteEventLead(String recCode, String userId);
    
    // Event-based queries
    List<EventLeadsDTO> getLeadsByEvent(String eventId);
    Page<EventLeadsDTO> getLeadsByEvent(String eventId, Pageable pageable);
    EventLeadsDTO getEventLeadByEventAndLead(String eventId, String leadId);
    
    // Temperature-based queries (CRITICAL)
    List<EventLeadsDTO> getLeadsByEventAndTemperature(String eventId, String temperatureCategory);
    Page<EventLeadsDTO> getLeadsByEventAndTemperature(String eventId, String temperatureCategory, Pageable pageable);
    List<EventLeadsDTO> getHotLeads(String eventId);
    Page<EventLeadsDTO> getHotLeads(String eventId, Pageable pageable);
    List<EventLeadsDTO> getLeadsByTemperatureScoreRange(String eventId, BigDecimal minScore, BigDecimal maxScore);
    List<Object[]> getCountByTemperatureCategory(String eventId);
    
    // Status-based queries
    List<EventLeadsDTO> getLeadsByEventAndStatus(String eventId, String leadStatus);
    Page<EventLeadsDTO> getLeadsByEventAndStatus(String eventId, String leadStatus, Pageable pageable);
    List<Object[]> getCountByLeadStatus(String eventId);
    
    // Priority-based queries
    List<EventLeadsDTO> getLeadsByEventAndPriority(String eventId, String leadPriority);
    Page<EventLeadsDTO> getLeadsByEventAndPriority(String eventId, String leadPriority, Pageable pageable);
    List<EventLeadsDTO> getHighPriorityLeads(String eventId);
    
    // Assignment-based queries
    List<EventLeadsDTO> getLeadsByAssignedTeamMember(String teamMemberId);
    Page<EventLeadsDTO> getLeadsByAssignedTeamMember(String teamMemberId, Pageable pageable);
    List<EventLeadsDTO> getLeadsByEventAndAssignedTeamMember(String eventId, String teamMemberId);
    List<EventLeadsDTO> getUnassignedLeads(String eventId);
    List<Object[]> getCountByTeamMember(String eventId);
    
    // Checklist completion queries
    List<EventLeadsDTO> getLeadsByChecklistCompletionRange(String eventId, BigDecimal minCompletion, BigDecimal maxCompletion);
    List<EventLeadsDTO> getIncompleteChecklists(String eventId);
    
    // Interaction-based queries
    List<EventLeadsDTO> getLeadsWithNoInteractions(String eventId);
    List<EventLeadsDTO> getLeadsByInteractionCountRange(String eventId, Integer minInteractions, Integer maxInteractions);
    List<EventLeadsDTO> getRecentlyInteractedLeads(String eventId, LocalDateTime sinceDate);
    
    // AI analysis queries (IMPORTANT)
    List<EventLeadsDTO> getLeadsRequiringReanalysis(String eventId);
    Page<EventLeadsDTO> getLeadsRequiringReanalysis(String eventId, Pageable pageable);
    List<EventLeadsDTO> getLeadsNeverAnalyzed(String eventId);
    
    // Follow-up queries
    List<EventLeadsDTO> getLeadsNeedingFollowUp(String eventId, LocalDate date);
    List<EventLeadsDTO> getOverdueFollowUps(String eventId);
    
    // Advanced search & filters (UI)
    Page<EventLeadsDTO> searchLeadsWithFilters(
            String eventId,
            String searchTerm,
            String temperatureCategory,
            String leadStatus,
            String assignedTeamMemberId,
            BigDecimal minScore,
            BigDecimal maxScore,
            Pageable pageable
    );
    
    // Update operations
    void updateTemperature(String recCode, String category, BigDecimal score, String userId);
    void markForReanalysis(String recCode);
    void updateAfterAnalysis(String recCode, LocalDateTime analyzedDate);
    void updateAssignment(String recCode, String teamMemberId, LocalDateTime assignmentDate, String userId);
    void updateLeadStatus(String recCode, String leadStatus, String userId);
    void updateFollowUp(String recCode, LocalDate followUpDate, String followUpNotes, String userId);
    
    // Validation
    boolean isLeadExistsInEvent(String eventId, String leadId);
    
    // Statistics & Reporting
    Object[] getEventLeadsSummary(String eventId);
    List<Object[]> getTemperatureDistribution(String eventId);
    
    /**
     * Create EventLead with default values for conversation-based creation
     * Used when a user sends their first message to create a new lead
     * 
     * @param eventId The event ID
     * @param assignedTeamMemberId The team member ID to assign the lead to
     * @return Created EventLeads DTO with default values set
     */
    EventLeadsDTO createWithDefaults(String eventId, String assignedTeamMemberId);
}
