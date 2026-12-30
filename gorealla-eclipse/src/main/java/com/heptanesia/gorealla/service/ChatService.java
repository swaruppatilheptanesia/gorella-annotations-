package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.chat.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ChatService {
    
    // Chat Management
    ChatDTO createChat(ChatDTO chatDTO);
    ChatDTO updateChat(String chatId, ChatDTO chatDTO);
    ChatDTO getChatById(String chatId);
    void deleteChat(String chatId);
    
    // Chat Queries
    List<ChatDTO> getNodeChats(String nodeId);
    List<ChatDTO> getProjectChats(String projectId);
    Page<ChatDTO> getChatsByType(String chatType, Pageable pageable);
    Page<ChatDTO> getUserChats(String userId, Pageable pageable);
    Page<ChatDTO> searchChats(String searchTerm, Pageable pageable);
    List<ChatDTO> getChatsWithRecentActivity(int limit);
    
    // Message Management
    ChatMessageDTO sendMessage(String chatId, ChatMessageDTO messageDTO);
    ChatMessageDTO updateMessage(String messageId, String newContent);
    void deleteMessage(String messageId);
    ChatMessageDTO getMessageById(String messageId);
    
    // Message Queries
    Page<ChatMessageDTO> getChatMessages(String chatId, Pageable pageable);
    Page<ChatMessageDTO> getUndeletedMessages(String chatId, Pageable pageable);
    List<ChatMessageDTO> getThreadReplies(String parentMessageId);
    Page<ChatMessageDTO> searchMessages(String chatId, String searchTerm, Pageable pageable);
    Page<ChatMessageDTO> getMessagesWithAttachments(String chatId, Pageable pageable);
    
    // Message Actions
    void markMessageAsDeleted(String messageId);
    void addReplyToMessage(String parentMessageId, ChatMessageDTO replyDTO);
    
    // Chat Participants
    List<String> getChatParticipants(String chatId);
    void addParticipantToChat(String chatId, String userId);
    void removeParticipantFromChat(String chatId, String userId);
    
    // Chat Statistics
    Map<String, Object> getChatStatistics(String chatId);
    long getMessageCount(String chatId);
    ChatMessageDTO getLatestMessage(String chatId);
    Map<String, Long> getMessageCountByType(String chatId);
    
    // Mention Processing
    void processMentionsInMessage(String messageId, String messageContent);
    List<String> extractMentions(String content);
    
    // Real-time Support
    void markChatAsRead(String chatId, String userId);
    int getUnreadMessageCount(String chatId, String userId);
    List<ChatDTO> getUnreadChats(String userId);
    
    // Chat Summary
    Map<String, Object> getUserChatSummary(String userId);
    List<ChatDTO> getActiveChatsForProject(String projectId);
    Map<String, Object> getChatActivityReport(String projectId, int days);
}