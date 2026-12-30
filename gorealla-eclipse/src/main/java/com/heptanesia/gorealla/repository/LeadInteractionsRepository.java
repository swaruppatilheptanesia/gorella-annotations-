package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.LeadInteractions;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeadInteractionsRepository extends JpaRepository<LeadInteractions, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<LeadInteractions> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    Page<LeadInteractions> findByActiveFlag(Boolean activeFlag,Pageable pageable);
    
    // Find all interactions for a lead
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findByEventLeadId(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    Page<LeadInteractions> findByEventLeadIdAndActiveFlag(
            String eventLeadId,
            Boolean activeFlag,
            Pageable pageable);
    
    // ===== STATUS-BASED QUERIES =====
    
    // Find by interaction status
    List<LeadInteractions> findByEventLeadIdAndInteractionStatusAndActiveFlag(
            String eventLeadId,
            String interactionStatus,
            Boolean activeFlag);
    
    // Find active interactions
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.interactionStatus = 'Active' " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findActiveInteractions(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find completed interactions
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.interactionStatus = 'Completed' " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findCompletedInteractions(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== TEAM MEMBER QUERIES (Unified approach) =====
    
    // Find interactions by team member (User or ExternalPerson)
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "((li.teamMemberType = 'User' AND li.userId = :memberId) OR " +
           "(li.teamMemberType = 'ExternalPerson' AND li.externalPersonId = :memberId)) " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findByTeamMemberId(
            @Param("memberId") String memberId,
            @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT li FROM LeadInteractions li WHERE " +
            "((li.teamMemberType = 'User' AND li.userId = :memberId) OR " +
            "(li.teamMemberType = 'ExternalPerson' AND li.externalPersonId = :memberId)) " +
            "AND li.activeFlag = :activeFlag " +
            "ORDER BY li.startTime DESC")
    Page<LeadInteractions> findByTeamMemberId(
            @Param("memberId") String memberId,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Find active interactions by team member
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "((li.teamMemberType = 'User' AND li.userId = :memberId) OR " +
           "(li.teamMemberType = 'ExternalPerson' AND li.externalPersonId = :memberId)) " +
           "AND li.interactionStatus = 'Active' " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findActiveByTeamMemberId(
            @Param("memberId") String memberId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== TYPE-BASED QUERIES =====
    
    // Find by interaction type
    List<LeadInteractions> findByEventLeadIdAndInteractionTypeAndActiveFlag(
            String eventLeadId,
            String interactionType,
            Boolean activeFlag);
    
    // ===== TIME-BASED QUERIES =====
    
    // Find interactions within date range
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.startTime BETWEEN :startDate AND :endDate " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findByDateRange(
            @Param("eventLeadId") String eventLeadId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find recent interactions
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.startTime >= :sinceDate " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findRecentInteractions(
            @Param("eventLeadId") String eventLeadId,
            @Param("sinceDate") LocalDateTime sinceDate,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find latest interaction
//    @Query("SELECT li FROM LeadInteractions li WHERE " +
//           "li.eventLeadId = :eventLeadId " +
//           "AND li.activeFlag = :activeFlag " +
//           "ORDER BY li.startTime DESC")
//    Optional<LeadInteractions> findLatestInteraction(
//            @Param("eventLeadId") String eventLeadId,
//            @Param("activeFlag") Boolean activeFlag,
//            Pageable pageable);
    
    // ===== QUALITY-BASED QUERIES =====
    
    // Find by completion quality
    List<LeadInteractions> findByEventLeadIdAndCompletionQualityAndActiveFlag(
            String eventLeadId,
            String completionQuality,
            Boolean activeFlag);
    
    // Find high quality interactions
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.completionQuality IN ('Excellent', 'Good') " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.startTime DESC")
    List<LeadInteractions> findHighQualityInteractions(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== DURATION QUERIES =====
    
    // Find long interactions
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.duration >= :minDuration " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.duration DESC")
    List<LeadInteractions> findLongInteractions(
            @Param("eventLeadId") String eventLeadId,
            @Param("minDuration") Integer minDuration,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== QUESTIONS & CHECKLIST QUERIES =====
    
    // Find interactions with missed mandatory questions
    @Query("SELECT li FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.missedMandatoryQuestions > 0 " +
           "AND li.activeFlag = :activeFlag " +
           "ORDER BY li.missedMandatoryQuestions DESC, li.startTime DESC")
    List<LeadInteractions> findWithMissedQuestions(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== DETAILED QUERIES WITH JOINS =====
    
    // Find with event lead details
    @Query("SELECT li FROM LeadInteractions li " +
           "LEFT JOIN FETCH li.eventLead el " +
           "LEFT JOIN FETCH el.lead l " +
           "WHERE li.recCode = :interactionId " +
           "AND li.activeFlag = :activeFlag")
    Optional<LeadInteractions> findByIdWithDetails(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Complete interaction
    @Modifying
    @Query("UPDATE LeadInteractions li SET " +
           "li.interactionStatus = 'Completed', " +
           "li.endTime = :endTime, " +
           "li.duration = :duration, " +
           "li.completionQuality = :quality, " +
           "li.updateDate = CURRENT_TIMESTAMP, " +
           "li.updateUser = :userId " +
           "WHERE li.recCode = :interactionId")
    void completeInteraction(
            @Param("interactionId") String interactionId,
            @Param("endTime") LocalDateTime endTime,
            @Param("duration") Integer duration,
            @Param("quality") String quality,
            @Param("userId") String userId);
    
    // Update counters
    @Modifying
    @Query("UPDATE LeadInteractions li SET " +
           "li.messageCount = :messageCount, " +
           "li.questionsAsked = :questionsAsked, " +
           "li.questionsAnswered = :questionsAnswered, " +
           "li.mediaUploaded = :mediaUploaded, " +
           "li.audioNotesCount = :audioNotesCount, " +
           "li.updateDate = CURRENT_TIMESTAMP " +
           "WHERE li.recCode = :interactionId")
    void updateCounters(
            @Param("interactionId") String interactionId,
            @Param("messageCount") Integer messageCount,
            @Param("questionsAsked") Integer questionsAsked,
            @Param("questionsAnswered") Integer questionsAnswered,
            @Param("mediaUploaded") Integer mediaUploaded,
            @Param("audioNotesCount") Integer audioNotesCount);
    
    // Increment message count
    @Modifying
    @Query("UPDATE LeadInteractions li SET " +
           "li.messageCount = li.messageCount + 1, " +
           "li.updateDate = CURRENT_TIMESTAMP " +
           "WHERE li.recCode = :interactionId")
    void incrementMessageCount(@Param("interactionId") String interactionId);
    
    // ===== STATISTICS =====
    
    // Get interaction summary for lead
    @Query("SELECT " +
           "COUNT(li) as totalInteractions, " +
           "COUNT(CASE WHEN li.interactionStatus = 'Completed' THEN 1 END) as completedInteractions, " +
           "COUNT(CASE WHEN li.interactionStatus = 'Active' THEN 1 END) as activeInteractions, " +
           "AVG(li.duration) as avgDuration, " +
           "SUM(li.messageCount) as totalMessages, " +
           "AVG(li.questionsAnswered) as avgQuestionsAnswered " +
           "FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.activeFlag = :activeFlag")
    Object[] getInteractionSummary(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count by status
    @Query("SELECT li.interactionStatus, COUNT(li) FROM LeadInteractions li WHERE " +
           "li.eventLeadId = :eventLeadId " +
           "AND li.activeFlag = :activeFlag " +
           "GROUP BY li.interactionStatus")
    List<Object[]> countByStatus(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE LeadInteractions li SET " +
           "li.activeFlag = false, " +
           "li.updateDate = CURRENT_TIMESTAMP, " +
           "li.updateUser = :userId " +
           "WHERE li.recCode = :interactionId")
    void softDelete(
            @Param("interactionId") String interactionId,
            @Param("userId") String userId);
}