package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NotificationTemplates;
import com.heptanesia.gorealla.model.NotificationEnums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationTemplatesRepository extends JpaRepository<NotificationTemplates, String> {
    
    // Basic CRUD operations using recCode (Primary Key)
    Optional<NotificationTemplates> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find by template name and notification channel (unique constraint)
    Optional<NotificationTemplates> findByTemplateNameAndNotificationChannelAndActiveFlag(
            String templateName, 
            NotificationEnums.NotificationChannel notificationChannel, 
            Boolean activeFlag);
    
    // Check if template name exists for a specific channel
    boolean existsByTemplateNameAndNotificationChannelAndActiveFlag(
            String templateName, 
            NotificationEnums.NotificationChannel notificationChannel, 
            Boolean activeFlag);
    
    // Find all active templates with pagination
    Page<NotificationTemplates> findByActiveFlagOrderByTemplateName(Boolean activeFlag, Pageable pageable);
    
    // Find templates by type and channel with pagination
    Page<NotificationTemplates> findByTemplateTypeAndNotificationChannelAndActiveFlagOrderByTemplateName(
            String templateType,
            NotificationEnums.NotificationChannel notificationChannel,
            Boolean activeFlag,
            Pageable pageable);
    
    // Find templates by type only
    List<NotificationTemplates> findByTemplateTypeAndActiveFlagOrderByTemplateName(
            String templateType, Boolean activeFlag);
    
    // Find templates by notification channel
    List<NotificationTemplates> findByNotificationChannelAndActiveFlagOrderByTemplateName(
            NotificationEnums.NotificationChannel notificationChannel, Boolean activeFlag);
    
    // Find active/inactive templates
    List<NotificationTemplates> findByIsActiveAndActiveFlagOrderByTemplateName(
            Boolean isActive, Boolean activeFlag);
    
    // Find system templates
    List<NotificationTemplates> findByIsSystemTemplateAndActiveFlagOrderByTemplateName(
            Boolean isSystemTemplate, Boolean activeFlag);
    
    // Search templates by name or type
    @Query("SELECT nt FROM NotificationTemplates nt WHERE " +
           "(LOWER(nt.templateName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(nt.templateType) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND nt.activeFlag = :activeFlag " +
           "ORDER BY nt.templateName")
    Page<NotificationTemplates> searchByNameOrType(@Param("searchTerm") String searchTerm, 
                                                  @Param("activeFlag") Boolean activeFlag,
                                                  Pageable pageable);
    
    // Find templates by type and system flag
    List<NotificationTemplates> findByTemplateTypeAndIsSystemTemplateAndActiveFlagOrderByTemplateName(
            String templateType, Boolean isSystemTemplate, Boolean activeFlag);
    
    // Find most used templates
    @Query("SELECT nt FROM NotificationTemplates nt WHERE nt.activeFlag = true " +
           "ORDER BY nt.usageCount DESC, nt.templateName ASC")
    List<NotificationTemplates> findMostUsedTemplates(Pageable pageable);
    
    // Find templates by channel and active status
    Page<NotificationTemplates> findByNotificationChannelAndIsActiveAndActiveFlagOrderByTemplateName(
            NotificationEnums.NotificationChannel notificationChannel,
            Boolean isActive,
            Boolean activeFlag,
            Pageable pageable);
    
    // Find templates containing specific content
    @Query("SELECT nt FROM NotificationTemplates nt WHERE " +
           "LOWER(nt.contentTemplate) LIKE LOWER(CONCAT('%', :content, '%')) " +
           "AND nt.activeFlag = :activeFlag " +
           "ORDER BY nt.templateName")
    List<NotificationTemplates> findByContentContaining(@Param("content") String content,
                                                       @Param("activeFlag") Boolean activeFlag);
    
    // Count templates by type
    @Query("SELECT nt.templateType, COUNT(nt) FROM NotificationTemplates nt " +
           "WHERE nt.activeFlag = true " +
           "GROUP BY nt.templateType " +
           "ORDER BY nt.templateType")
    List<Object[]> countTemplatesByType();
    
    // Count templates by channel
    @Query("SELECT nt.notificationChannel, COUNT(nt) FROM NotificationTemplates nt " +
           "WHERE nt.activeFlag = true " +
           "GROUP BY nt.notificationChannel " +
           "ORDER BY nt.notificationChannel")
    List<Object[]> countTemplatesByChannel();
    
    // Find templates by usage count range
    @Query("SELECT nt FROM NotificationTemplates nt WHERE " +
           "nt.usageCount >= :minUsage AND nt.usageCount <= :maxUsage " +
           "AND nt.activeFlag = true " +
           "ORDER BY nt.usageCount DESC, nt.templateName ASC")
    List<NotificationTemplates> findByUsageCountRange(@Param("minUsage") Integer minUsage,
                                                     @Param("maxUsage") Integer maxUsage);
    
    // Find HTML templates
    List<NotificationTemplates> findByIsHTMLAndActiveFlagOrderByTemplateName(
            Boolean isHTML, Boolean activeFlag);
    
    // Find templates with style configuration
    @Query("SELECT nt FROM NotificationTemplates nt WHERE " +
           "nt.styleConfiguration IS NOT NULL " +
           "AND nt.activeFlag = :activeFlag " +
           "ORDER BY nt.templateName")
    List<NotificationTemplates> findTemplatesWithStyleConfiguration(@Param("activeFlag") Boolean activeFlag);
    
    // Update usage count
    @Query("UPDATE NotificationTemplates nt SET nt.usageCount = nt.usageCount + 1, " +
           "nt.updateDate = CURRENT_TIMESTAMP, nt.updateUser = :updateUser " +
           "WHERE nt.recCode = :recCode")
    void incrementUsageCount(@Param("recCode") String recCode, @Param("updateUser") String updateUser);
    
    // Find recently created templates
    @Query("SELECT nt FROM NotificationTemplates nt WHERE " +
           "nt.insertDate >= :fromDate " +
           "AND nt.activeFlag = true " +
           "ORDER BY nt.insertDate DESC")
    List<NotificationTemplates> findRecentlyCreated(@Param("fromDate") java.time.LocalDateTime fromDate);
    
    // Find recently updated templates
    @Query("SELECT nt FROM NotificationTemplates nt WHERE " +
           "nt.updateDate >= :fromDate " +
           "AND nt.activeFlag = true " +
           "ORDER BY nt.updateDate DESC")
    List<NotificationTemplates> findRecentlyUpdated(@Param("fromDate") java.time.LocalDateTime fromDate);
    
    // Additional count methods for statistics
    long countByActiveFlag(Boolean activeFlag);
    long countByIsActiveAndActiveFlag(Boolean isActive, Boolean activeFlag);
    long countByIsSystemTemplateAndActiveFlag(Boolean isSystemTemplate, Boolean activeFlag);
}