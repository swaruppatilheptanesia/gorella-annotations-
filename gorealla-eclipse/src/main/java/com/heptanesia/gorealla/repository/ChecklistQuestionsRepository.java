package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.ChecklistQuestions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChecklistQuestionsRepository extends JpaRepository<ChecklistQuestions, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<ChecklistQuestions> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // ===== TEMPLATE QUESTIONS =====
    
    // Find all questions for a template
    @Query("SELECT cq FROM ChecklistQuestions cq WHERE " +
           "cq.sourceType = 'Template' " +
           "AND cq.checklistTemplateId = :templateId " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.displayOrder ASC")
    List<ChecklistQuestions> findByTemplateId(
            @Param("templateId") String templateId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count questions in template
    @Query("SELECT COUNT(cq) FROM ChecklistQuestions cq WHERE " +
           "cq.sourceType = 'Template' " +
           "AND cq.checklistTemplateId = :templateId " +
           "AND cq.activeFlag = :activeFlag")
    long countByTemplateId(
            @Param("templateId") String templateId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== EVENT QUESTIONS =====
    
    // Find all questions for an event
    @Query("SELECT cq FROM ChecklistQuestions cq WHERE " +
           "cq.sourceType = 'Event' " +
           "AND cq.eventId = :eventId " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.displayOrder ASC")
    List<ChecklistQuestions> findByEventId(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find required questions for event
    @Query("SELECT cq FROM ChecklistQuestions cq WHERE " +
           "cq.sourceType = 'Event' " +
           "AND cq.eventId = :eventId " +
           "AND cq.isRequired = true " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.displayOrder ASC")
    List<ChecklistQuestions> findRequiredByEventId(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count questions in event
    @Query("SELECT COUNT(cq) FROM ChecklistQuestions cq WHERE " +
           "cq.sourceType = 'Event' " +
           "AND cq.eventId = :eventId " +
           "AND cq.activeFlag = :activeFlag")
    long countByEventId(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count required questions in event
    @Query("SELECT COUNT(cq) FROM ChecklistQuestions cq WHERE " +
           "cq.sourceType = 'Event' " +
           "AND cq.eventId = :eventId " +
           "AND cq.isRequired = true " +
           "AND cq.activeFlag = :activeFlag")
    long countRequiredByEventId(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== QUESTION TYPE QUERIES =====
    
    // Find by question type
    List<ChecklistQuestions> findByEventIdAndQuestionTypeAndActiveFlag(
            String eventId,
            String questionType,
            Boolean activeFlag);
    
    // Count by question type
    @Query("SELECT cq.questionType, COUNT(cq) FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.activeFlag = :activeFlag " +
           "GROUP BY cq.questionType")
    List<Object[]> countByQuestionType(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== REQUIRED/OPTIONAL QUERIES =====
    
    // Find required questions
    List<ChecklistQuestions> findByEventIdAndIsRequiredAndActiveFlag(
            String eventId,
            Boolean isRequired,
            Boolean activeFlag);
    
    // ===== AI ANALYSIS QUERIES =====
    
    // Find questions to be analyzed by AI
    @Query("SELECT cq FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.isAIAnalyzed = true " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.questionWeight DESC, cq.displayOrder ASC")
    List<ChecklistQuestions> findAIAnalyzedByEventId(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find highly weighted questions for AI
    @Query("SELECT cq FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.isAIAnalyzed = true " +
           "AND cq.questionWeight >= :minWeight " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.questionWeight DESC")
    List<ChecklistQuestions> findHighWeightedQuestions(
            @Param("eventId") String eventId,
            @Param("minWeight") BigDecimal minWeight,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== CATEGORY-BASED QUERIES =====
    
    // Find by question category
    List<ChecklistQuestions> findByEventIdAndQuestionCategoryAndActiveFlag(
            String eventId,
            String questionCategory,
            Boolean activeFlag);
    
    // Get distinct categories for event
    @Query("SELECT DISTINCT cq.questionCategory FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.questionCategory IS NOT NULL " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.questionCategory")
    List<String> findDistinctCategories(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count by category
    @Query("SELECT cq.questionCategory, COUNT(cq) FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.activeFlag = :activeFlag " +
           "GROUP BY cq.questionCategory")
    List<Object[]> countByCategory(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== VERSION TRACKING (for event checklists) =====
    
    // Find questions modified after event start
    @Query("SELECT cq FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.modifiedAfterEventStart = true " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.questionVersion DESC, cq.displayOrder ASC")
    List<ChecklistQuestions> findModifiedAfterEventStart(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find by version
    @Query("SELECT cq FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.questionVersion = :version " +
           "AND cq.activeFlag = :activeFlag " +
           "ORDER BY cq.displayOrder ASC")
    List<ChecklistQuestions> findByVersion(
            @Param("eventId") String eventId,
            @Param("version") Integer version,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== DISPLAY ORDER QUERIES =====
    
    // Get max display order for event (for adding new questions)
    @Query("SELECT COALESCE(MAX(cq.displayOrder), 0) FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.activeFlag = :activeFlag")
    Integer getMaxDisplayOrder(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Get max display order for template
    @Query("SELECT COALESCE(MAX(cq.displayOrder), 0) FROM ChecklistQuestions cq WHERE " +
           "cq.checklistTemplateId = :templateId " +
           "AND cq.activeFlag = :activeFlag")
    Integer getMaxDisplayOrderForTemplate(
            @Param("templateId") String templateId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Update display order
    @Modifying
    @Query("UPDATE ChecklistQuestions cq SET " +
           "cq.displayOrder = :displayOrder, " +
           "cq.updateDate = CURRENT_TIMESTAMP, " +
           "cq.updateUser = :userId " +
           "WHERE cq.recCode = :questionId")
    void updateDisplayOrder(
            @Param("questionId") String questionId,
            @Param("displayOrder") Integer displayOrder,
            @Param("userId") String userId);
    
    // Reorder questions (shift orders)
    @Modifying
    @Query("UPDATE ChecklistQuestions cq SET " +
           "cq.displayOrder = cq.displayOrder + 1, " +
           "cq.updateDate = CURRENT_TIMESTAMP " +
           "WHERE cq.eventId = :eventId " +
           "AND cq.displayOrder >= :fromOrder " +
           "AND cq.activeFlag = true")
    void shiftDisplayOrders(
            @Param("eventId") String eventId,
            @Param("fromOrder") Integer fromOrder);
    
    // Update question weight
    @Modifying
    @Query("UPDATE ChecklistQuestions cq SET " +
           "cq.questionWeight = :weight, " +
           "cq.updateDate = CURRENT_TIMESTAMP, " +
           "cq.updateUser = :userId " +
           "WHERE cq.recCode = :questionId")
    void updateQuestionWeight(
            @Param("questionId") String questionId,
            @Param("weight") BigDecimal weight,
            @Param("userId") String userId);
    
    // Mark as modified after event start
    @Modifying
    @Query("UPDATE ChecklistQuestions cq SET " +
           "cq.modifiedAfterEventStart = true, " +
           "cq.questionVersion = cq.questionVersion + 1, " +
           "cq.updateDate = CURRENT_TIMESTAMP, " +
           "cq.updateUser = :userId " +
           "WHERE cq.recCode = :questionId")
    void markAsModifiedAfterEventStart(
            @Param("questionId") String questionId,
            @Param("userId") String userId);
    
    // ===== STATISTICS =====
    
    // Get question summary for event
    @Query("SELECT " +
           "COUNT(cq) as totalQuestions, " +
           "COUNT(CASE WHEN cq.isRequired = true THEN 1 END) as requiredQuestions, " +
           "COUNT(CASE WHEN cq.isAIAnalyzed = true THEN 1 END) as aiAnalyzedQuestions, " +
           "AVG(cq.questionWeight) as avgWeight " +
           "FROM ChecklistQuestions cq WHERE " +
           "cq.eventId = :eventId " +
           "AND cq.activeFlag = :activeFlag")
    Object[] getQuestionSummary(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE ChecklistQuestions cq SET " +
           "cq.activeFlag = false, " +
           "cq.updateDate = CURRENT_TIMESTAMP, " +
           "cq.updateUser = :userId " +
           "WHERE cq.recCode = :questionId")
    void softDelete(
            @Param("questionId") String questionId,
            @Param("userId") String userId);
    
    // Soft delete all questions for event
    @Modifying
    @Query("UPDATE ChecklistQuestions cq SET " +
           "cq.activeFlag = false, " +
           "cq.updateDate = CURRENT_TIMESTAMP, " +
           "cq.updateUser = :userId " +
           "WHERE cq.eventId = :eventId")
    void softDeleteByEventId(
            @Param("eventId") String eventId,
            @Param("userId") String userId);
    
    // Soft delete all questions for template
    @Modifying
    @Query("UPDATE ChecklistQuestions cq SET " +
           "cq.activeFlag = false, " +
           "cq.updateDate = CURRENT_TIMESTAMP, " +
           "cq.updateUser = :userId " +
           "WHERE cq.checklistTemplateId = :templateId")
    void softDeleteByTemplateId(
            @Param("templateId") String templateId,
            @Param("userId") String userId);
}