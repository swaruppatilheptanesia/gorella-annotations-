package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.ChecklistTemplates;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChecklistTemplatesRepository extends JpaRepository<ChecklistTemplates, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<ChecklistTemplates> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    Optional<ChecklistTemplates> findByTemplateNameAndActiveFlag(String templateName, Boolean activeFlag);
    
    // Find all active templates
    Page<ChecklistTemplates> findByActiveFlag(Boolean activeFlag, Pageable pageable);
    List<ChecklistTemplates> findByActiveFlag(Boolean activeFlag);
    
    // ===== SYSTEM vs USER TEMPLATES =====
    
    // Find system templates
    @Query("SELECT ct FROM ChecklistTemplates ct WHERE " +
           "ct.isSystemTemplate = true " +
           "AND ct.activeFlag = :activeFlag " +
           "ORDER BY ct.templateName")
    List<ChecklistTemplates> findSystemTemplates(@Param("activeFlag") Boolean activeFlag);
    
    // Find user-created templates
    @Query("SELECT ct FROM ChecklistTemplates ct WHERE " +
           "ct.isSystemTemplate = false " +
           "AND ct.activeFlag = :activeFlag " +
           "ORDER BY ct.usageCount DESC, ct.templateName")
    List<ChecklistTemplates> findUserTemplates(@Param("activeFlag") Boolean activeFlag);
    
    Page<ChecklistTemplates> findByIsSystemTemplateAndActiveFlag(
            Boolean isSystemTemplate,
            Boolean activeFlag,
            Pageable pageable);
    
    // ===== INDUSTRY-BASED QUERIES =====
    
    // Find by industry
    List<ChecklistTemplates> findByIndustryAndActiveFlag(String industry, Boolean activeFlag);
    
    Page<ChecklistTemplates> findByIndustryAndActiveFlag(String industry, Boolean activeFlag, Pageable pageable);
    
    // Get distinct industries
    @Query("SELECT DISTINCT ct.industry FROM ChecklistTemplates ct WHERE " +
           "ct.industry IS NOT NULL " +
           "AND ct.activeFlag = :activeFlag " +
           "ORDER BY ct.industry")
    List<String> findDistinctIndustries(@Param("activeFlag") Boolean activeFlag);
    
    // ===== EVENT TYPE QUERIES =====
    
    // Find by event type target
    List<ChecklistTemplates> findByEventTypeTargetAndActiveFlag(String eventTypeTarget, Boolean activeFlag);
    
    // ===== SEARCH QUERIES =====
    
    // Search templates
    @Query("SELECT ct FROM ChecklistTemplates ct WHERE " +
           "(LOWER(ct.templateName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ct.templateDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND ct.activeFlag = :activeFlag")
    Page<ChecklistTemplates> searchTemplates(
            @Param("searchTerm") String searchTerm,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Advanced search with filters
    @Query("SELECT ct FROM ChecklistTemplates ct WHERE " +
           "ct.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(ct.templateName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(ct.templateDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:industry IS NULL OR ct.industry = :industry) " +
           "AND (:eventTypeTarget IS NULL OR ct.eventTypeTarget = :eventTypeTarget) " +
           "AND (:isSystemTemplate IS NULL OR ct.isSystemTemplate = :isSystemTemplate)")
    Page<ChecklistTemplates> searchWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("industry") String industry,
            @Param("eventTypeTarget") String eventTypeTarget,
            @Param("isSystemTemplate") Boolean isSystemTemplate,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // ===== POPULAR TEMPLATES =====
    
    // Find most used templates
    @Query("SELECT ct FROM ChecklistTemplates ct WHERE " +
           "ct.activeFlag = :activeFlag " +
           "ORDER BY ct.usageCount DESC")
    List<ChecklistTemplates> findMostUsed(@Param("activeFlag") Boolean activeFlag, Pageable pageable);
    
    // Find templates by usage count range
    @Query("SELECT ct FROM ChecklistTemplates ct WHERE " +
           "ct.usageCount BETWEEN :minUsage AND :maxUsage " +
           "AND ct.activeFlag = :activeFlag " +
           "ORDER BY ct.usageCount DESC")
    List<ChecklistTemplates> findByUsageRange(
            @Param("minUsage") Integer minUsage,
            @Param("maxUsage") Integer maxUsage,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Increment usage count
    @Modifying
    @Query("UPDATE ChecklistTemplates ct SET " +
           "ct.usageCount = ct.usageCount + 1, " +
           "ct.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ct.recCode = :templateId")
    void incrementUsageCount(@Param("templateId") String templateId);
    
    // Update average completion time
    @Modifying
    @Query("UPDATE ChecklistTemplates ct SET " +
           "ct.averageCompletionTime = :avgTime, " +
           "ct.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ct.recCode = :templateId")
    void updateAverageCompletionTime(
            @Param("templateId") String templateId,
            @Param("avgTime") Integer avgTime);
    
    // ===== VALIDATION QUERIES =====
    
    // Check if template name exists
    @Query("SELECT CASE WHEN COUNT(ct) > 0 THEN true ELSE false END FROM ChecklistTemplates ct WHERE " +
           "LOWER(ct.templateName) = LOWER(:templateName) " +
           "AND ct.recCode != :excludeId " +
           "AND ct.activeFlag = true")
    boolean existsByTemplateName(
            @Param("templateName") String templateName,
            @Param("excludeId") String excludeId);
    
    // ===== STATISTICS =====
    
    // Get template summary
    @Query("SELECT " +
           "COUNT(ct) as totalTemplates, " +
           "COUNT(CASE WHEN ct.isSystemTemplate = true THEN 1 END) as systemTemplates, " +
           "COUNT(CASE WHEN ct.isSystemTemplate = false THEN 1 END) as userTemplates, " +
           "SUM(ct.usageCount) as totalUsage, " +
           "AVG(ct.usageCount) as avgUsage, " +
           "AVG(ct.averageCompletionTime) as avgCompletionTime " +
           "FROM ChecklistTemplates ct WHERE ct.activeFlag = :activeFlag")
    Object[] getTemplateSummary(@Param("activeFlag") Boolean activeFlag);
    
    // Count by industry
    @Query("SELECT ct.industry, COUNT(ct) FROM ChecklistTemplates ct WHERE " +
           "ct.activeFlag = :activeFlag " +
           "AND ct.industry IS NOT NULL " +
           "GROUP BY ct.industry")
    List<Object[]> countByIndustry(@Param("activeFlag") Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE ChecklistTemplates ct SET " +
           "ct.activeFlag = false, " +
           "ct.updateDate = CURRENT_TIMESTAMP, " +
           "ct.updateUser = :userId " +
           "WHERE ct.recCode = :templateId")
    void softDelete(
            @Param("templateId") String templateId,
            @Param("userId") String userId);
}