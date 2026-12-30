package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.ChatMessages;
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
public interface ChatMessagesRepository extends JpaRepository<ChatMessages, String> {
    
    // Find by chat - CORRECTED
    Page<ChatMessages> findByChatRecCodeAndActiveFlagOrderByInsertDateDesc(String chatId, Boolean activeFlag, Pageable pageable);
    
    // Find by parent message (thread) - CORRECTED
    List<ChatMessages> findByParentMessageRecCodeAndActiveFlagOrderByInsertDateAsc(String parentMessageId, Boolean activeFlag);
    
    // Find by message type - CORRECTED
    Page<ChatMessages> findByChatRecCodeAndMessageTypeAndActiveFlag(String chatId, String messageType, Boolean activeFlag, Pageable pageable);
    
    // Find undeleted messages - CORRECTED
    @Query("SELECT cm FROM ChatMessages cm WHERE cm.chat.recCode = :chatId " +
           "AND cm.isDeleted = false AND cm.activeFlag = :activeFlag " +
           "ORDER BY cm.insertDate DESC")
    Page<ChatMessages> findUndeletedMessages(@Param("chatId") String chatId,
                                            @Param("activeFlag") Boolean activeFlag,
                                            Pageable pageable);
    
    // Mark message as deleted
    @Modifying
    @Query("UPDATE ChatMessages cm SET cm.isDeleted = true, cm.deletedDate = :deletedDate " +
           "WHERE cm.recCode = :messageId")
    void markAsDeleted(@Param("messageId") String messageId,
                      @Param("deletedDate") LocalDateTime deletedDate);
    
    // Mark message as edited
    @Modifying
    @Query("UPDATE ChatMessages cm SET cm.isEdited = true, cm.editedDate = :editedDate, " +
           "cm.messageContent = :newContent WHERE cm.recCode = :messageId")
    void updateMessage(@Param("messageId") String messageId,
                      @Param("newContent") String newContent,
                      @Param("editedDate") LocalDateTime editedDate);
    
    // Find messages with attachments - CORRECTED
    @Query("SELECT cm FROM ChatMessages cm WHERE cm.chat.recCode = :chatId " +
           "AND cm.attachmentCount > 0 AND cm.activeFlag = :activeFlag " +
           "ORDER BY cm.insertDate DESC")
    Page<ChatMessages> findMessagesWithAttachments(@Param("chatId") String chatId,
                                                  @Param("activeFlag") Boolean activeFlag,
                                                  Pageable pageable);
    
    // Search messages - CORRECTED
    @Query("SELECT cm FROM ChatMessages cm WHERE cm.chat.recCode = :chatId " +
           "AND LOWER(cm.messageContent) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND cm.activeFlag = :activeFlag " +
           "ORDER BY cm.insertDate DESC")
    Page<ChatMessages> searchMessages(@Param("chatId") String chatId,
                                     @Param("searchTerm") String searchTerm,
                                     @Param("activeFlag") Boolean activeFlag,
                                     Pageable pageable);
    
    // Get latest message for chat - CORRECTED
    @Query("SELECT cm FROM ChatMessages cm WHERE cm.chat.recCode = :chatId " +
           "AND cm.activeFlag = true ORDER BY cm.insertDate DESC")
    List<ChatMessages> findLatestMessage(@Param("chatId") String chatId, Pageable pageable);
    
    // Count replies - CORRECTED
    long countByParentMessageRecCodeAndActiveFlag(String parentMessageId, Boolean activeFlag);
}