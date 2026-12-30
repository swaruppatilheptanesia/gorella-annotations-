package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.Chats;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatsRepository extends JpaRepository<Chats, String> {
    
    // Find by node - CORRECTED
    List<Chats> findByNodeRecCodeAndActiveFlag(String nodeId, Boolean activeFlag);
    
    // Find by project - CORRECTED
    List<Chats> findByProjectRecCodeAndActiveFlag(String projectId, Boolean activeFlag);
    
    // Find by chat type
    Page<Chats> findByChatTypeAndActiveFlag(String chatType, Boolean activeFlag, Pageable pageable);
    
    // Find by creator
    Page<Chats> findByCreatedByRecCodeAndActiveFlag(String createdById, Boolean activeFlag, Pageable pageable);
    
    // Find chats for user (participant or creator) - CORRECTED
    @Query("SELECT DISTINCT c FROM Chats c " +
           "LEFT JOIN ChatMessages cm ON cm.chat.recCode = c.recCode " +
           "WHERE (c.createdBy.recCode = :userId OR cm.insertUser = :userId) " +
           "AND c.activeFlag = :activeFlag " +
           "ORDER BY c.updateDate DESC")
    Page<Chats> findChatsForUser(@Param("userId") String userId,
                                 @Param("activeFlag") Boolean activeFlag,
                                 Pageable pageable);
    
    // Search chats
    @Query("SELECT c FROM Chats c WHERE " +
           "(LOWER(c.chatTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.chatDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND c.activeFlag = :activeFlag")
    Page<Chats> searchChats(@Param("searchTerm") String searchTerm,
                            @Param("activeFlag") Boolean activeFlag,
                            Pageable pageable);
    
    // Find group chats
    List<Chats> findByIsGroupChatAndActiveFlag(Boolean isGroupChat, Boolean activeFlag);
    
    // Find chats with recent activity - CORRECTED
    @Query("SELECT c FROM Chats c WHERE c.activeFlag = true " +
    	       "AND EXISTS (SELECT 1 FROM ChatMessages cm WHERE cm.chat.recCode = c.recCode " +
    	       "AND cm.insertDate >= :sinceDate) " +
    	       "ORDER BY c.updateDate DESC")
    	List<Chats> findChatsWithRecentActivity(@Param("sinceDate") LocalDateTime sinceDate, Pageable pageable);
    
    // Count messages in chat - CORRECTED
    @Query("SELECT COUNT(cm) FROM ChatMessages cm WHERE cm.chat.recCode = :chatId AND cm.activeFlag = true")
    long countMessagesInChat(@Param("chatId") String chatId);
}