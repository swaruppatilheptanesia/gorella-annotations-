package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.LeadResponses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadResponsesRepository extends JpaRepository<LeadResponses, String> {
    
    Optional<LeadResponses> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find all responses for a lead
    @Query("SELECT lr FROM LeadResponses lr WHERE " +
           "lr.eventLeadId = :eventLeadId " +
           "AND lr.activeFlag = :activeFlag " +
           "ORDER BY lr.responseTimestamp ASC")
    List<LeadResponses> findByEventLeadId(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find responses for an interaction
    @Query("SELECT lr FROM LeadResponses lr WHERE " +
           "lr.interactionId = :interactionId " +
           "AND lr.activeFlag = :activeFlag " +
           "ORDER BY lr.responseTimestamp ASC")
    List<LeadResponses> findByInteractionId(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find response for specific question
    Optional<LeadResponses> findByEventLeadIdAndQuestionIdAndActiveFlag(
            String eventLeadId,
            String questionId,
            Boolean activeFlag);
    
    // Find responses by question
    List<LeadResponses> findByQuestionIdAndActiveFlag(String questionId, Boolean activeFlag);
    
    // Find by response type
    List<LeadResponses> findByEventLeadIdAndResponseTypeAndActiveFlag(
            String eventLeadId,
            String responseType,
            Boolean activeFlag);
    
    // Find edited responses
    @Query("SELECT lr FROM LeadResponses lr WHERE " +
           "lr.eventLeadId = :eventLeadId " +
           "AND lr.isEdited = true " +
           "AND lr.activeFlag = :activeFlag")
    List<LeadResponses> findEditedResponses(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find by response source (Manual, Voice, OCR)
    List<LeadResponses> findByEventLeadIdAndResponseSourceAndActiveFlag(
            String eventLeadId,
            String responseSource,
            Boolean activeFlag);
    
    // Find by quality
    List<LeadResponses> findByEventLeadIdAndResponseQualityAndActiveFlag(
            String eventLeadId,
            String responseQuality,
            Boolean activeFlag);
    
    // Count responses for lead
    long countByEventLeadIdAndActiveFlag(String eventLeadId, Boolean activeFlag);
    
    // Count answered questions for lead
    @Query("SELECT COUNT(DISTINCT lr.questionId) FROM LeadResponses lr WHERE " +
           "lr.eventLeadId = :eventLeadId " +
           "AND lr.activeFlag = :activeFlag")
    long countDistinctQuestionsAnswered(@Param("eventLeadId") String eventLeadId,
                                       @Param("activeFlag") Boolean activeFlag);
    
    @Modifying
    @Query("UPDATE LeadResponses lr SET " +
           "lr.activeFlag = false, " +
           "lr.updateDate = CURRENT_TIMESTAMP, " +
           "lr.updateUser = :userId " +
           "WHERE lr.recCode = :responseId")
    void softDelete(@Param("responseId") String responseId, @Param("userId") String userId);
}
