package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadInteractionsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface LeadInteractionsService {
    
    // Basic CRUD operations
    LeadInteractionsDTO createLeadInteraction(LeadInteractionsDTO leadInteractionsDTO);
    LeadInteractionsDTO updateLeadInteraction(String recCode, LeadInteractionsDTO leadInteractionsDTO);
    LeadInteractionsDTO getLeadInteractionById(String recCode);
    LeadInteractionsDTO getLeadInteractionByIdWithDetails(String recCode);
    Page<LeadInteractionsDTO> getAllLeadInteractions(Pageable pageable);
    void deleteLeadInteraction(String recCode, String userId);
    
    // Event lead queries
    List<LeadInteractionsDTO> getInteractionsByEventLead(String eventLeadId);
    Page<LeadInteractionsDTO> getInteractionsByEventLead(String eventLeadId, Pageable pageable);
    
    // Status-based queries
    List<LeadInteractionsDTO> getInteractionsByEventLeadAndStatus(String eventLeadId, String interactionStatus);
    List<LeadInteractionsDTO> getActiveInteractions(String eventLeadId);
    List<LeadInteractionsDTO> getCompletedInteractions(String eventLeadId);
    
    // Team member queries (Unified)
    List<LeadInteractionsDTO> getInteractionsByTeamMember(String memberId);
    Page<LeadInteractionsDTO> getInteractionsByTeamMember(String memberId, Pageable pageable);
    List<LeadInteractionsDTO> getActiveInteractionsByTeamMember(String memberId);
    
    // Type-based queries
    List<LeadInteractionsDTO> getInteractionsByEventLeadAndType(String eventLeadId, String interactionType);
    
    // Time-based queries
    List<LeadInteractionsDTO> getInteractionsByDateRange(String eventLeadId, LocalDateTime startDate, LocalDateTime endDate);
    List<LeadInteractionsDTO> getRecentInteractions(String eventLeadId, LocalDateTime sinceDate);
    LeadInteractionsDTO getLatestInteraction(String eventLeadId, Pageable pageable);
    
    // Quality-based queries
    List<LeadInteractionsDTO> getInteractionsByEventLeadAndQuality(String eventLeadId, String completionQuality);
    List<LeadInteractionsDTO> getHighQualityInteractions(String eventLeadId);
    
    // Duration queries
    List<LeadInteractionsDTO> getLongInteractions(String eventLeadId, Integer minDuration);
    
    // Questions & checklist queries
    List<LeadInteractionsDTO> getInteractionsWithMissedQuestions(String eventLeadId);
    
    // Update operations
    void completeInteraction(String recCode, LocalDateTime endTime, Integer duration, String quality, String userId);
    void updateCounters(String recCode, Integer messageCount, Integer questionsAsked, 
                       Integer questionsAnswered, Integer mediaUploaded, Integer audioNotesCount);
    void incrementMessageCount(String recCode);
    
    // Statistics
    Object[] getInteractionSummary(String eventLeadId);
    List<Object[]> getCountByStatus(String eventLeadId);
    
    /**
     * Create LeadInteraction specifically for chat conversations
     * Sets appropriate defaults for conversation-based interactions
     * 
     * @param eventLeadId The EventLead ID
     * @param teamMemberType The type of team member (User, ExternalPerson)
     * @param teamMemberId The ID of the team member
     * @return Created LeadInteraction DTO
     */
    LeadInteractionsDTO createForConversation(String eventLeadId, String teamMemberType, String teamMemberId);
    
    /**
     * Update the summary field of an interaction
     * 
     * @param interactionId The interaction ID
     * @param summary The new summary text
     * @return Updated LeadInteraction DTO
     */
    LeadInteractionsDTO updateSummary(String interactionId, String summary);
    
    /**
     * Get the interaction for a specific EventLead
     * Returns the most recent or active interaction
     * 
     * @param eventLeadId The EventLead ID
     * @return LeadInteraction DTO or null if not found
     */
    LeadInteractionsDTO getByEventLeadId(String eventLeadId);
}
