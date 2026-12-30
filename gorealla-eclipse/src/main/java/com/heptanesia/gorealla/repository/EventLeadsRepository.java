package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.EventLeads;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventLeadsRepository extends JpaRepository<EventLeads, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<EventLeads> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find all leads for an event
    List<EventLeads> findByEventIdAndActiveFlag(String eventId, Boolean activeFlag);
    
    Page<EventLeads> findByEventIdAndActiveFlag(String eventId, Boolean activeFlag, Pageable pageable);
    
    // Find specific lead in specific event
    Optional<EventLeads> findByEventIdAndLeadIdAndActiveFlag(
            String eventId,
            String leadId,
            Boolean activeFlag);
    
    // Check if lead exists in event (for deduplication)
    boolean existsByEventIdAndLeadIdAndActiveFlag(String eventId, String leadId, Boolean activeFlag);
    
    // ===== TEMPERATURE-BASED QUERIES (CRITICAL FOR UI) =====
    
    // Find by temperature category
    List<EventLeads> findByEventIdAndTemperatureCategoryAndActiveFlag(
            String eventId,
            String temperatureCategory,
            Boolean activeFlag);
    
    Page<EventLeads> findByEventIdAndTemperatureCategoryAndActiveFlag(
            String eventId,
            String temperatureCategory,
            Boolean activeFlag,
            Pageable pageable);
    
    // Find Hot leads
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.temperatureCategory = 'Hot' " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.temperatureScore DESC, el.lastInteractionDate DESC")
    List<EventLeads> findHotLeads(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT el FROM EventLeads el WHERE " +
            "el.eventId = :eventId " +
            "AND el.temperatureCategory = 'Hot' " +
            "AND el.activeFlag = :activeFlag " +
            "ORDER BY el.temperatureScore DESC, el.lastInteractionDate DESC")
    Page<EventLeads> findHotLeads(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Find by temperature score range
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.temperatureScore BETWEEN :minScore AND :maxScore " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.temperatureScore DESC")
    List<EventLeads> findByTemperatureScoreRange(
            @Param("eventId") String eventId,
            @Param("minScore") BigDecimal minScore,
            @Param("maxScore") BigDecimal maxScore,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count by temperature category
    @Query("SELECT el.temperatureCategory, COUNT(el) FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.activeFlag = :activeFlag " +
           "GROUP BY el.temperatureCategory")
    List<Object[]> countByTemperatureCategory(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== STATUS-BASED QUERIES =====
    
    // Find by lead status
    List<EventLeads> findByEventIdAndLeadStatusAndActiveFlag(
            String eventId,
            String leadStatus,
            Boolean activeFlag);
    
    Page<EventLeads> findByEventIdAndLeadStatusAndActiveFlag(
            String eventId,
            String leadStatus,
            Boolean activeFlag,
            Pageable pageable);
    
    // Count by status
    @Query("SELECT el.leadStatus, COUNT(el) FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.activeFlag = :activeFlag " +
           "GROUP BY el.leadStatus")
    List<Object[]> countByLeadStatus(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== PRIORITY-BASED QUERIES =====
    
    // Find by priority
    List<EventLeads> findByEventIdAndLeadPriorityAndActiveFlag(
            String eventId,
            String leadPriority,
            Boolean activeFlag);
    
    Page<EventLeads> findByEventIdAndLeadPriorityAndActiveFlag(
            String eventId,
            String leadPriority,
            Boolean activeFlag,
            Pageable pageable);
    
    // Find high priority leads
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.leadPriority = 'High' " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.temperatureScore DESC")
    List<EventLeads> findHighPriorityLeads(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== ASSIGNMENT-BASED QUERIES =====
    
    // Find leads assigned to team member
    List<EventLeads> findByAssignedTeamMemberIdAndActiveFlag(
            String teamMemberId,
            Boolean activeFlag);
    
    Page<EventLeads> findByAssignedTeamMemberIdAndActiveFlag(
            String teamMemberId,
            Boolean activeFlag,
            Pageable pageable);
    
    // Find leads assigned to team member in specific event
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.assignedTeamMemberId = :teamMemberId " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.temperatureScore DESC, el.lastInteractionDate DESC")
    List<EventLeads> findByEventIdAndAssignedTeamMemberId(
            @Param("eventId") String eventId,
            @Param("teamMemberId") String teamMemberId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find unassigned leads
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.assignedTeamMemberId IS NULL " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.insertDate DESC")
    List<EventLeads> findUnassignedLeads(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count leads by team member
    @Query("SELECT el.assignedTeamMemberId, COUNT(el) FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.assignedTeamMemberId IS NOT NULL " +
           "AND el.activeFlag = :activeFlag " +
           "GROUP BY el.assignedTeamMemberId")
    List<Object[]> countByTeamMember(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== CHECKLIST COMPLETION QUERIES =====
    
    // Find by checklist completion range
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.checklistCompletionPercentage BETWEEN :minCompletion AND :maxCompletion " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.checklistCompletionPercentage DESC")
    List<EventLeads> findByChecklistCompletionRange(
            @Param("eventId") String eventId,
            @Param("minCompletion") BigDecimal minCompletion,
            @Param("maxCompletion") BigDecimal maxCompletion,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find incomplete checklists
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.checklistCompletionPercentage < 100 " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.checklistCompletionPercentage ASC")
    List<EventLeads> findIncompleteChecklists(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== INTERACTION-BASED QUERIES =====
    
    // Find leads with no interactions
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.totalInteractions = 0 " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.insertDate DESC")
    List<EventLeads> findLeadsWithNoInteractions(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find leads by interaction count range
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.totalInteractions BETWEEN :minInteractions AND :maxInteractions " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.totalInteractions DESC")
    List<EventLeads> findByInteractionCountRange(
            @Param("eventId") String eventId,
            @Param("minInteractions") Integer minInteractions,
            @Param("maxInteractions") Integer maxInteractions,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find recently interacted leads
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.lastInteractionDate >= :sinceDate " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.lastInteractionDate DESC")
    List<EventLeads> findRecentlyInteracted(
            @Param("eventId") String eventId,
            @Param("sinceDate") LocalDateTime sinceDate,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== AI ANALYSIS QUERIES (IMPORTANT) =====
    
    // Find leads requiring reanalysis
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.requiresReanalysis = true " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.lastAnalyzedDate ASC NULLS FIRST")
    List<EventLeads> findRequiringReanalysis(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    
    @Query("SELECT el FROM EventLeads el WHERE " +
            "el.eventId = :eventId " +
            "AND el.requiresReanalysis = true " +
            "AND el.activeFlag = :activeFlag " +
            "ORDER BY el.lastAnalyzedDate ASC NULLS FIRST")    
    Page<EventLeads> findRequiringReanalysis(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Find leads never analyzed
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.lastAnalyzedDate IS NULL " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.insertDate ASC")
    List<EventLeads> findNeverAnalyzed(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== FOLLOW-UP QUERIES =====
    
    // Find leads needing follow-up
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.nextFollowUpDate IS NOT NULL " +
           "AND el.nextFollowUpDate <= :date " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.nextFollowUpDate ASC")
    List<EventLeads> findNeedingFollowUp(
            @Param("eventId") String eventId,
            @Param("date") LocalDate date,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find overdue follow-ups
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.nextFollowUpDate < CURRENT_DATE " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.nextFollowUpDate ASC")
    List<EventLeads> findOverdueFollowUps(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== ADVANCED SEARCH & FILTERS =====
    
    // Search with multiple filters (for UI)
    @Query("SELECT el FROM EventLeads el " +
           "LEFT JOIN el.lead l " +
           "WHERE el.eventId = :eventId " +
           "AND el.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(l.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(l.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(l.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:temperatureCategory IS NULL OR el.temperatureCategory = :temperatureCategory) " +
           "AND (:leadStatus IS NULL OR el.leadStatus = :leadStatus) " +
           "AND (:assignedTeamMemberId IS NULL OR el.assignedTeamMemberId = :assignedTeamMemberId) " +
           "AND (:minScore IS NULL OR el.temperatureScore >= :minScore) " +
           "AND (:maxScore IS NULL OR el.temperatureScore <= :maxScore)")
    Page<EventLeads> searchWithFilters(
            @Param("eventId") String eventId,
            @Param("searchTerm") String searchTerm,
            @Param("temperatureCategory") String temperatureCategory,
            @Param("leadStatus") String leadStatus,
            @Param("assignedTeamMemberId") String assignedTeamMemberId,
            @Param("minScore") BigDecimal minScore,
            @Param("maxScore") BigDecimal maxScore,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // ===== QUERIES WITH JOINS (For detail views) =====
    
    // Find with lead details
    @Query("SELECT el FROM EventLeads el " +
           "LEFT JOIN FETCH el.lead l " +
           "WHERE el.recCode = :eventLeadId " +
           "AND el.activeFlag = :activeFlag")
    Optional<EventLeads> findByIdWithLeadDetails(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find with all details (lead, event, team member)
    @Query("SELECT el FROM EventLeads el " +
           "LEFT JOIN FETCH el.lead l " +
           "LEFT JOIN FETCH el.event e " +
           "LEFT JOIN FETCH el.assignedTeamMember tm " +
           "WHERE el.recCode = :eventLeadId " +
           "AND el.activeFlag = :activeFlag")
    Optional<EventLeads> findByIdWithAllDetails(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Update temperature
    @Modifying
    @Query("UPDATE EventLeads el SET " +
           "el.temperatureCategory = :category, " +
           "el.temperatureScore = :score, " +
           "el.updateDate = CURRENT_TIMESTAMP, " +
           "el.updateUser = :userId " +
           "WHERE el.recCode = :eventLeadId")
    void updateTemperature(
            @Param("eventLeadId") String eventLeadId,
            @Param("category") String category,
            @Param("score") BigDecimal score,
            @Param("userId") String userId);
    
    // Mark for reanalysis
    @Modifying
    @Query("UPDATE EventLeads el SET " +
           "el.requiresReanalysis = true, " +
           "el.updateDate = CURRENT_TIMESTAMP " +
           "WHERE el.recCode = :eventLeadId")
    void markForReanalysis(@Param("eventLeadId") String eventLeadId);
    
    // Update after analysis
    @Modifying
    @Query("UPDATE EventLeads el SET " +
           "el.requiresReanalysis = false, " +
           "el.lastAnalyzedDate = :analyzedDate, " +
           "el.analysisVersion = el.analysisVersion + 1, " +
           "el.updateDate = CURRENT_TIMESTAMP " +
           "WHERE el.recCode = :eventLeadId")
    void updateAfterAnalysis(
            @Param("eventLeadId") String eventLeadId,
            @Param("analyzedDate") LocalDateTime analyzedDate);
    
    // Update assignment
    @Modifying
    @Query("UPDATE EventLeads el SET " +
           "el.assignedTeamMemberId = :teamMemberId, " +
           "el.assignmentDate = :assignmentDate, " +
           "el.updateDate = CURRENT_TIMESTAMP, " +
           "el.updateUser = :userId " +
           "WHERE el.recCode = :eventLeadId")
    void updateAssignment(
            @Param("eventLeadId") String eventLeadId,
            @Param("teamMemberId") String teamMemberId,
            @Param("assignmentDate") LocalDateTime assignmentDate,
            @Param("userId") String userId);
    
    // Update lead status
    @Modifying
    @Query("UPDATE EventLeads el SET " +
           "el.leadStatus = :leadStatus, " +
           "el.updateDate = CURRENT_TIMESTAMP, " +
           "el.updateUser = :userId " +
           "WHERE el.recCode = :eventLeadId")
    void updateLeadStatus(
            @Param("eventLeadId") String eventLeadId,
            @Param("leadStatus") String leadStatus,
            @Param("userId") String userId);
    
    // Update follow-up date
    @Modifying
    @Query("UPDATE EventLeads el SET " +
           "el.nextFollowUpDate = :followUpDate, " +
           "el.followUpNotes = :followUpNotes, " +
           "el.updateDate = CURRENT_TIMESTAMP, " +
           "el.updateUser = :userId " +
           "WHERE el.recCode = :eventLeadId")
    void updateFollowUp(
            @Param("eventLeadId") String eventLeadId,
            @Param("followUpDate") LocalDate followUpDate,
            @Param("followUpNotes") String followUpNotes,
            @Param("userId") String userId);
    
    // ===== STATISTICS & REPORTING =====
    
    // Get event leads summary
    @Query("SELECT " +
           "COUNT(el) as totalLeads, " +
           "COUNT(CASE WHEN el.temperatureCategory = 'Hot' THEN 1 END) as hotLeads, " +
           "COUNT(CASE WHEN el.temperatureCategory = 'Warm' THEN 1 END) as warmLeads, " +
           "COUNT(CASE WHEN el.temperatureCategory = 'Cold' THEN 1 END) as coldLeads, " +
           "AVG(el.temperatureScore) as avgScore, " +
           "AVG(el.checklistCompletionPercentage) as avgCompletion, " +
           "COUNT(CASE WHEN el.totalInteractions > 0 THEN 1 END) as leadsWithInteractions " +
           "FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.activeFlag = :activeFlag")
    Object[] getEventLeadsSummary(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Get temperature distribution with avg scores
    @Query("SELECT el.temperatureCategory, COUNT(el), AVG(el.temperatureScore) " +
           "FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.activeFlag = :activeFlag " +
           "GROUP BY el.temperatureCategory")
    List<Object[]> getTemperatureDistribution(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE EventLeads el SET " +
           "el.activeFlag = false, " +
           "el.updateDate = CURRENT_TIMESTAMP, " +
           "el.updateUser = :userId " +
           "WHERE el.recCode = :eventLeadId")
    void softDelete(
            @Param("eventLeadId") String eventLeadId,
            @Param("userId") String userId);
    
    /**
     * EXTERNAL PEOPLE FILTERING IMPLEMENTATION
     * 
     * Requirement: External People should only see EventLeads they created (where InsertUser = their ID)
     * 
     * IMPLEMENTATION APPROACH:
     * 
     * 1. Modify EventLeadsServiceImpl methods to check user role:
     *    - If user role is "ExternalPerson" → Filter by InsertUser
     *    - If user role is Admin/Head/Supervisor/Team → Show all
     * 
     * 2. Add new repository methods for External People filtering:
     */

    /**
     * ADD TO EventLeadsRepository.java
     */

    // Get EventLeads created by specific external person
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.eventId = :eventId " +
           "AND el.insertUser = :externalPersonId " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.insertDate DESC")
    Page<EventLeads> findByEventIdAndCreatedByExternalPerson(
            @Param("eventId") String eventId,
            @Param("externalPersonId") String externalPersonId,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);

    // Get all EventLeads created by external person (across all events)
    @Query("SELECT el FROM EventLeads el WHERE " +
           "el.insertUser = :externalPersonId " +
           "AND el.activeFlag = :activeFlag " +
           "ORDER BY el.insertDate DESC")
    Page<EventLeads> findAllCreatedByExternalPerson(
            @Param("externalPersonId") String externalPersonId,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    @Query("SELECT el FROM EventLeads el WHERE " +
    	       "el.eventId = :eventId " +
    	       "AND el.temperatureCategory = :temperatureCategory " +
    	       "AND el.insertUser = :externalPersonId " +
    	       "AND el.activeFlag = :activeFlag " +
    	       "ORDER BY el.temperatureScore DESC, el.insertDate DESC")
    	Page<EventLeads> findByEventIdAndTemperatureCategoryAndInsertUser(
    	        @Param("eventId") String eventId,
    	        @Param("temperatureCategory") String temperatureCategory,
    	        @Param("externalPersonId") String externalPersonId,
    	        @Param("activeFlag") Boolean activeFlag,
    	        Pageable pageable);

    	@Query("SELECT el FROM EventLeads el WHERE " +
    	       "el.eventId = :eventId " +
    	       "AND el.leadStatus = :leadStatus " +
    	       "AND el.insertUser = :externalPersonId " +
    	       "AND el.activeFlag = :activeFlag " +
    	       "ORDER BY el.insertDate DESC")
    	Page<EventLeads> findByEventIdAndLeadStatusAndInsertUser(
    	        @Param("eventId") String eventId,
    	        @Param("leadStatus") String leadStatus,
    	        @Param("externalPersonId") String externalPersonId,
    	        @Param("activeFlag") Boolean activeFlag,
    	        Pageable pageable);

}