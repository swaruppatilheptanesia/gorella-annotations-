package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.LeadMessages;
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
public interface LeadMessagesRepository extends JpaRepository<LeadMessages, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<LeadMessages> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    Page<LeadMessages> findByActiveFlag(Boolean activeFlag,Pageable pageable);
    
    // Find all messages for an interaction (ordered chronologically)
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findByInteractionId(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    Page<LeadMessages> findByInteractionIdAndActiveFlag(
            String interactionId,
            Boolean activeFlag,
            Pageable pageable);
    
    
    List<LeadMessages> findByInteractionIdAndMessageTypeAndActiveFlag(String interactionId, String messageType, Boolean activeFlag);
    
    // ===== MESSAGE TYPE QUERIES =====
    
    // Find by message type
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.messageType = :messageType " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findByMessageType(
            @Param("interactionId") String interactionId,
            @Param("messageType") String messageType,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find text messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.messageType = 'Text' " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findTextMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find audio messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.messageType = 'Audio' " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findAudioMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find image messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.messageType = 'Image' " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findImageMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count by message type
    @Query("SELECT lm.messageType, COUNT(lm) FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.activeFlag = :activeFlag " +
           "GROUP BY lm.messageType")
    List<Object[]> countByMessageType(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== SENDER QUERIES =====
    
    // Find by sender type
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.senderType = :senderType " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findBySenderType(
            @Param("interactionId") String interactionId,
            @Param("senderType") String senderType,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find team member messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.senderType = 'TeamMember' " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findTeamMemberMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find chatbot messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.senderType = 'ChatBot' " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findChatBotMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== TIME-BASED QUERIES =====
    
    // Find messages within time range
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.messageTimestamp BETWEEN :startTime AND :endTime " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findByTimeRange(
            @Param("interactionId") String interactionId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find recent messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.messageTimestamp >= :sinceTime " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp DESC")
    List<LeadMessages> findRecentMessages(
            @Param("interactionId") String interactionId,
            @Param("sinceTime") LocalDateTime sinceTime,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find latest message
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp DESC")
    Page<LeadMessages> findLatestMessage(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
//    @Query("SELECT lm FROM LeadMessages lm WHERE " +
//            "lm.interactionId = :interactionId " +
//            "AND lm.activeFlag = :activeFlag " +
//            "ORDER BY lm.messageTimestamp DESC")
//     Page<LeadMessages> findLatestMessage1(
//             @Param("interactionId") String interactionId,
//             @Param("activeFlag") Boolean activeFlag,
//             Pageable pageable);
    
    
    
    // ===== THREADING QUERIES =====
    
    // Find replies to a message
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.parentMessageId = :parentMessageId " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findReplies(
            @Param("parentMessageId") String parentMessageId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find thread (message and all replies)
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "(lm.recCode = :messageId OR lm.parentMessageId = :messageId) " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findThread(
            @Param("messageId") String messageId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== EDIT/DELETE STATUS QUERIES =====
    
    // Find edited messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.isEdited = true " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.editedTimestamp DESC")
    List<LeadMessages> findEditedMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find deleted messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.isDeleted = true " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.deletedTimestamp DESC")
    List<LeadMessages> findDeletedMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== AI PROCESSING QUERIES =====
    
    // Find unprocessed messages
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.isProcessedByAI = false " +
           "AND lm.messageType = 'Text' " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findUnprocessedMessages(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find processed messages with sentiment
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.isProcessedByAI = true " +
           "AND lm.aiSentimentScore IS NOT NULL " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findMessagesWithSentiment(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find messages by sentiment range
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.aiSentimentScore BETWEEN :minSentiment AND :maxSentiment " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.aiSentimentScore DESC")
    List<LeadMessages> findBySentimentRange(
            @Param("interactionId") String interactionId,
            @Param("minSentiment") java.math.BigDecimal minSentiment,
            @Param("maxSentiment") java.math.BigDecimal maxSentiment,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== SEARCH QUERIES =====
    
    // Search message content (fulltext)
    @Query(value = "SELECT * FROM LeadMessages lm WHERE " +
           "lm.InteractionId = :interactionId " +
           "AND MATCH(lm.MessageContent) AGAINST(:searchTerm IN NATURAL LANGUAGE MODE) " +
           "AND lm.ActiveFlag = :activeFlag " +
           "ORDER BY lm.MessageTimestamp ASC",
           nativeQuery = true)
    List<LeadMessages> searchMessageContent(
            @Param("interactionId") String interactionId,
            @Param("searchTerm") String searchTerm,
            @Param("activeFlag") Boolean activeFlag);
    
    // Simple search with LIKE
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND LOWER(lm.messageContent) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> searchMessages(
            @Param("interactionId") String interactionId,
            @Param("searchTerm") String searchTerm,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== MEDIA QUERIES =====
    
    // Find messages with media
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.mediaPath IS NOT NULL " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp DESC")
    List<LeadMessages> findMessagesWithMedia(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find by media type
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.mediaType = :mediaType " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp DESC")
    List<LeadMessages> findByMediaType(
            @Param("interactionId") String interactionId,
            @Param("mediaType") String mediaType,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Edit message
    @Modifying
    @Query("UPDATE LeadMessages lm SET " +
           "lm.messageContent = :newContent, " +
           "lm.isEdited = true, " +
           "lm.editedTimestamp = :editedTime, " +
           "lm.updateDate = CURRENT_TIMESTAMP, " +
           "lm.updateUser = :userId " +
           "WHERE lm.recCode = :messageId")
    void editMessage(
            @Param("messageId") String messageId,
            @Param("newContent") String newContent,
            @Param("editedTime") LocalDateTime editedTime,
            @Param("userId") String userId);
    
    // Mark as deleted (soft delete within message)
    @Modifying
    @Query("UPDATE LeadMessages lm SET " +
           "lm.isDeleted = true, " +
           "lm.deletedTimestamp = :deletedTime, " +
           "lm.updateDate = CURRENT_TIMESTAMP, " +
           "lm.updateUser = :userId " +
           "WHERE lm.recCode = :messageId")
    void markAsDeleted(
            @Param("messageId") String messageId,
            @Param("deletedTime") LocalDateTime deletedTime,
            @Param("userId") String userId);
    
    // Mark as processed by AI
    @Modifying
    @Query("UPDATE LeadMessages lm SET " +
           "lm.isProcessedByAI = true, " +
           "lm.aiSentimentScore = :sentimentScore, " +
           "lm.updateDate = CURRENT_TIMESTAMP " +
           "WHERE lm.recCode = :messageId")
    void markAsProcessed(
            @Param("messageId") String messageId,
            @Param("sentimentScore") java.math.BigDecimal sentimentScore);
    
    // ===== STATISTICS =====
    
    // Get message summary
    @Query("SELECT " +
           "COUNT(lm) as totalMessages, " +
           "COUNT(CASE WHEN lm.messageType = 'Text' THEN 1 END) as textMessages, " +
           "COUNT(CASE WHEN lm.messageType = 'Audio' THEN 1 END) as audioMessages, " +
           "COUNT(CASE WHEN lm.messageType = 'Image' THEN 1 END) as imageMessages, " +
           "COUNT(CASE WHEN lm.senderType = 'TeamMember' THEN 1 END) as teamMessages, " +
           "COUNT(CASE WHEN lm.senderType = 'ChatBot' THEN 1 END) as botMessages, " +
           "AVG(lm.aiSentimentScore) as avgSentiment " +
           "FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.activeFlag = :activeFlag")
    Object[] getMessageSummary(
            @Param("interactionId") String interactionId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count messages
    long countByInteractionIdAndActiveFlag(String interactionId, Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE LeadMessages lm SET " +
           "lm.activeFlag = false, " +
           "lm.updateDate = CURRENT_TIMESTAMP, " +
           "lm.updateUser = :userId " +
           "WHERE lm.recCode = :messageId")
    void softDelete(
            @Param("messageId") String messageId,
            @Param("userId") String userId);
    
    /**
     * Find messages after a specific timestamp
     * Used for incremental summary generation
     */
    @Query("SELECT lm FROM LeadMessages lm WHERE " +
           "lm.interactionId = :interactionId " +
           "AND lm.messageTimestamp > :afterTimestamp " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.messageTimestamp ASC")
    List<LeadMessages> findByInteractionIdAndMessageTimestampAfterAndActiveFlag(
            @Param("interactionId") String interactionId,
            @Param("afterTimestamp") LocalDateTime afterTimestamp,
            @Param("activeFlag") Boolean activeFlag);

}