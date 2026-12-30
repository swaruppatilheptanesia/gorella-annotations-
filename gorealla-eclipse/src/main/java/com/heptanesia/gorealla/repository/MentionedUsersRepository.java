package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.MentionedUsers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MentionedUsersRepository extends JpaRepository<MentionedUsers, String> {
    
    // EXISTING METHODS (from original file)
    // =====================================
    
    // Count mentions for a task
    long countByNodeTaskRecCodeAndActiveFlag(String nodeTaskId, Boolean activeFlag);
    
    // Find mentions by task
    List<MentionedUsers> findByNodeTaskRecCodeAndActiveFlag(String nodeTaskId, Boolean activeFlag);
    
    // Find by mentioned user
    Page<MentionedUsers> findByMentionedUserRecCodeAndActiveFlagOrderByInsertDateDesc(String mentionedUserId, Boolean activeFlag, Pageable pageable);
    
    // Find unread mentions
    Page<MentionedUsers> findByMentionedUserRecCodeAndIsReadAndActiveFlagOrderByInsertDateDesc(String mentionedUserId, Boolean isRead, Boolean activeFlag, Pageable pageable);
    
    // Find by mention type
    List<MentionedUsers> findByMentionedUserRecCodeAndMentionTypeAndActiveFlag(String mentionedUserId, String mentionType, Boolean activeFlag);
    
    // Find by source
    List<MentionedUsers> findByNodeNoteRecCodeAndActiveFlag(String nodeNoteId, Boolean activeFlag);
    List<MentionedUsers> findByChatMessageRecCodeAndActiveFlag(String chatMessageId, Boolean activeFlag);
    
    long countByMentionedUserRecCodeAndActiveFlag(String mentionedUserId, Boolean activeFlag);
    
    // Count unread mentions
    long countByMentionedUserRecCodeAndIsReadAndActiveFlag(String mentionedUserId, Boolean isRead, Boolean activeFlag);
    
    // Mark mentions as read
    @Modifying
    @Query("UPDATE MentionedUsers mu SET mu.isRead = true, mu.readDate = :readDate " +
           "WHERE mu.mentionedUser.recCode = :userId AND mu.recCode IN :mentionIds")
    void markAsRead(@Param("userId") String userId,
                   @Param("mentionIds") List<String> mentionIds,
                   @Param("readDate") LocalDateTime readDate);
    
    // Mark all mentions as read for user
    @Modifying
    @Query("UPDATE MentionedUsers mu SET mu.isRead = true, mu.readDate = :readDate " +
           "WHERE mu.mentionedUser.recCode = :userId AND mu.isRead = false")
    void markAllAsRead(@Param("userId") String userId,
                      @Param("readDate") LocalDateTime readDate);
    
    // Find mentions without notifications
    @Query("SELECT mu FROM MentionedUsers mu WHERE " +
           "mu.notificationSent = false " +
           "AND mu.insertDate < :cutoffTime " +
           "AND mu.activeFlag = true")
    List<MentionedUsers> findPendingNotifications(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    // Update notification status
    @Modifying
    @Query("UPDATE MentionedUsers mu SET mu.notificationSent = true, " +
           "mu.notificationSentDate = :sentDate WHERE mu.recCode = :mentionId")
    void updateNotificationStatus(@Param("mentionId") String mentionId,
                                 @Param("sentDate") LocalDateTime sentDate);
    
    // Find mentions with auto-tasks
    List<MentionedUsers> findByAutoTaskCreatedAndActiveFlag(Boolean autoTaskCreated, Boolean activeFlag);
    
    // Get mention summary
    @Query("SELECT mu.mentionType, COUNT(mu), " +
           "SUM(CASE WHEN mu.isRead = false THEN 1 ELSE 0 END) " +
           "FROM MentionedUsers mu " +
           "WHERE mu.mentionedUser.recCode = :userId AND mu.activeFlag = true " +
           "GROUP BY mu.mentionType")
    List<Object[]> getMentionSummary(@Param("userId") String userId);
    
    // Find recent mentions with context
    @Query("SELECT mu FROM MentionedUsers mu " +
           "LEFT JOIN FETCH mu.nodeNote nn " +
           "LEFT JOIN FETCH mu.nodeTask nt " +
           "LEFT JOIN FETCH mu.chatMessage cm " +
           "WHERE mu.mentionedUser.recCode = :userId " +
           "AND mu.activeFlag = true " +
           "ORDER BY mu.insertDate DESC")
    List<MentionedUsers> findRecentMentionsWithContext(@Param("userId") String userId, Pageable pageable);
    
    // NEW METHODS FOR ENHANCED MENTIONS FUNCTIONALITY
    // ==============================================
    
    // Find mentions by user type (User or Stakeholder)
    @Query("SELECT mu FROM MentionedUsers mu WHERE " +
           "mu.mentionedUserType = :userType AND mu.activeFlag = :activeFlag " +
           "ORDER BY mu.insertDate DESC")
    List<MentionedUsers> findByMentionedUserTypeAndActiveFlag(@Param("userType") String userType, 
                                                             @Param("activeFlag") Boolean activeFlag);
    
    // Find mentions for a note with user type filter
    @Query("SELECT mu FROM MentionedUsers mu WHERE " +
           "mu.nodeNote.recCode = :noteId AND mu.mentionedUserType = :userType " +
           "AND mu.activeFlag = :activeFlag " +
           "ORDER BY mu.mentionPosition ASC")
    List<MentionedUsers> findByNoteIdAndUserTypeAndActiveFlag(@Param("noteId") String noteId,
                                                             @Param("userType") String userType,
                                                             @Param("activeFlag") Boolean activeFlag);
    
    // Count mentions by user type for a user
    @Query("SELECT COUNT(mu) FROM MentionedUsers mu WHERE " +
           "mu.mentionedUser.recCode = :userId AND mu.mentionedUserType = :userType " +
           "AND mu.activeFlag = :activeFlag")
    long countByUserIdAndUserTypeAndActiveFlag(@Param("userId") String userId,
                                              @Param("userType") String userType,
                                              @Param("activeFlag") Boolean activeFlag);
    
    // Find mentions by position range (for content parsing)
    @Query("SELECT mu FROM MentionedUsers mu WHERE " +
           "mu.nodeNote.recCode = :noteId AND mu.mentionPosition >= :startPos " +
           "AND mu.mentionPosition <= :endPos AND mu.activeFlag = :activeFlag " +
           "ORDER BY mu.mentionPosition ASC")
    List<MentionedUsers> findByNoteIdAndPositionRange(@Param("noteId") String noteId,
                                                     @Param("startPos") Integer startPos,
                                                     @Param("endPos") Integer endPos,
                                                     @Param("activeFlag") Boolean activeFlag);
    
    // Bulk soft delete mentions for a note
    @Modifying
    @Query("UPDATE MentionedUsers mu SET mu.activeFlag = false, mu.updateDate = :updateDate " +
           "WHERE mu.nodeNote.recCode = :noteId AND mu.activeFlag = true")
    void softDeleteMentionsForNote(@Param("noteId") String noteId, 
                                   @Param("updateDate") LocalDateTime updateDate);
    
    // Bulk soft delete mentions for a task
    @Modifying
    @Query("UPDATE MentionedUsers mu SET mu.activeFlag = false, mu.updateDate = :updateDate " +
           "WHERE mu.nodeTask.recCode = :taskId AND mu.activeFlag = true")
    void softDeleteMentionsForTask(@Param("taskId") String taskId, 
                                   @Param("updateDate") LocalDateTime updateDate);
    
    // Bulk soft delete mentions for a chat message
    @Modifying
    @Query("UPDATE MentionedUsers mu SET mu.activeFlag = false, mu.updateDate = :updateDate " +
           "WHERE mu.chatMessage.recCode = :messageId AND mu.activeFlag = true")
    void softDeleteMentionsForMessage(@Param("messageId") String messageId, 
                                      @Param("updateDate") LocalDateTime updateDate);
    
    // Find mentions with specific context search
    @Query("SELECT mu FROM MentionedUsers mu WHERE " +
           "mu.mentionedUser.recCode = :userId " +
           "AND LOWER(mu.mentionContext) LIKE LOWER(CONCAT('%', :contextSearch, '%')) " +
           "AND mu.activeFlag = :activeFlag " +
           "ORDER BY mu.insertDate DESC")
    List<MentionedUsers> findByUserIdAndContextContaining(@Param("userId") String userId,
                                                         @Param("contextSearch") String contextSearch,
                                                         @Param("activeFlag") Boolean activeFlag);
    
    // Get mention statistics by type and user type
    @Query("SELECT mu.mentionType, mu.mentionedUserType, COUNT(mu), " +
           "SUM(CASE WHEN mu.isRead = false THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN mu.notificationSent = false THEN 1 ELSE 0 END) " +
           "FROM MentionedUsers mu " +
           "WHERE mu.mentionedUser.recCode = :userId AND mu.activeFlag = true " +
           "GROUP BY mu.mentionType, mu.mentionedUserType")
    List<Object[]> getDetailedMentionSummary(@Param("userId") String userId);
    
    // Find mentions that need notification processing
    @Query("SELECT mu FROM MentionedUsers mu WHERE " +
           "mu.notificationSent = false AND mu.activeFlag = true " +
           "AND mu.insertDate >= :afterDate " +
           "ORDER BY mu.insertDate ASC")
    List<MentionedUsers> findPendingNotificationsAfterDate(@Param("afterDate") LocalDateTime afterDate);
    
    // Find mentions with their related note/task/message data for efficient loading
    @Query("SELECT mu FROM MentionedUsers mu " +
           "LEFT JOIN FETCH mu.nodeNote nn " +
           "LEFT JOIN FETCH nn.node " +
           "LEFT JOIN FETCH mu.nodeTask nt " +
           "LEFT JOIN FETCH mu.chatMessage cm " +
           "LEFT JOIN FETCH mu.mentionedUser " +
           "WHERE mu.mentionedUser.recCode = :userId " +
           "AND mu.mentionType = :mentionType " +
           "AND mu.activeFlag = true " +
           "ORDER BY mu.insertDate DESC")
    Page<MentionedUsers> findMentionsWithRelatedDataByTypeAndUser(@Param("userId") String userId,
                                                                 @Param("mentionType") String mentionType,
                                                                 Pageable pageable);
    
    // Count total active mentions for system statistics
    @Query("SELECT COUNT(mu) FROM MentionedUsers mu WHERE mu.activeFlag = true")
    long countAllActiveMentions();
    
    // Count mentions by date range for analytics
    @Query("SELECT COUNT(mu) FROM MentionedUsers mu WHERE " +
           "mu.insertDate >= :startDate AND mu.insertDate <= :endDate " +
           "AND mu.activeFlag = true")
    long countMentionsInDateRange(@Param("startDate") LocalDateTime startDate,
                                 @Param("endDate") LocalDateTime endDate);
    
    // Find most mentioned users (for analytics)
    @Query("SELECT mu.mentionedUser.recCode, COUNT(mu) as mentionCount " +
           "FROM MentionedUsers mu " +
           "WHERE mu.activeFlag = true " +
           "GROUP BY mu.mentionedUser.recCode " +
           "ORDER BY mentionCount DESC")
    List<Object[]> findMostMentionedUsers(Pageable pageable);
    
    // Find users who mention others most frequently (for analytics)
    @Query("SELECT mu.insertUser, COUNT(mu) as mentionCount " +
           "FROM MentionedUsers mu " +
           "WHERE mu.activeFlag = true " +
           "GROUP BY mu.insertUser " +
           "ORDER BY mentionCount DESC")
    List<Object[]> findMostActiveMentioners(Pageable pageable);
    
    // Check if user has unread mentions of specific type
    @Query("SELECT CASE WHEN COUNT(mu) > 0 THEN true ELSE false END " +
           "FROM MentionedUsers mu " +
           "WHERE mu.mentionedUser.recCode = :userId " +
           "AND mu.mentionType = :mentionType " +
           "AND mu.isRead = false " +
           "AND mu.activeFlag = true")
    boolean hasUnreadMentionsOfType(@Param("userId") String userId, 
                                   @Param("mentionType") String mentionType);
    
    // Find duplicate mentions (same user mentioned multiple times in same note)
    @Query("SELECT mu.nodeNote.recCode, mu.mentionedUser.recCode, COUNT(mu) " +
           "FROM MentionedUsers mu " +
           "WHERE mu.nodeNote.recCode = :noteId AND mu.activeFlag = true " +
           "GROUP BY mu.nodeNote.recCode, mu.mentionedUser.recCode " +
           "HAVING COUNT(mu) > 1")
    List<Object[]> findDuplicateMentionsInNote(@Param("noteId") String noteId);
    
    // Clean up old processed mentions (for maintenance)
    @Modifying
    @Query("UPDATE MentionedUsers mu SET mu.activeFlag = false " +
           "WHERE mu.isRead = true AND mu.notificationSent = true " +
           "AND mu.insertDate < :cutoffDate")
    void archiveOldProcessedMentions(@Param("cutoffDate") LocalDateTime cutoffDate);
}