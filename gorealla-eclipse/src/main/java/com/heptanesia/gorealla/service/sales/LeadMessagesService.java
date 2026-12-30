package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadMessagesDTO;
import com.heptanesia.gorealla.dto.sales.MessageSaveResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface LeadMessagesService {
    
    // Basic CRUD operations
    LeadMessagesDTO createLeadMessage(LeadMessagesDTO leadMessagesDTO);
    LeadMessagesDTO updateLeadMessage(String recCode, LeadMessagesDTO leadMessagesDTO);
    LeadMessagesDTO getLeadMessageById(String recCode);
    Page<LeadMessagesDTO> getAllLeadMessages(Pageable pageable);
    void deleteLeadMessage(String recCode, String userId);
    
    // Interaction queries
    List<LeadMessagesDTO> getMessagesByInteraction(String interactionId);
    Page<LeadMessagesDTO> getMessagesByInteraction(String interactionId, Pageable pageable);
    
    // Message type queries
    List<LeadMessagesDTO> getMessagesByType(String interactionId, String messageType);
    List<LeadMessagesDTO> getTextMessages(String interactionId);
    List<LeadMessagesDTO> getAudioMessages(String interactionId);
    List<LeadMessagesDTO> getImageMessages(String interactionId);
    List<Object[]> getCountByMessageType(String interactionId);
    
    // Sender queries
    List<LeadMessagesDTO> getMessagesBySenderType(String interactionId, String senderType);
    List<LeadMessagesDTO> getTeamMemberMessages(String interactionId);
    List<LeadMessagesDTO> getChatBotMessages(String interactionId);
    
    // Time-based queries
    List<LeadMessagesDTO> getMessagesByTimeRange(String interactionId, LocalDateTime startTime, LocalDateTime endTime);
    List<LeadMessagesDTO> getRecentMessages(String interactionId, LocalDateTime sinceTime);
    LeadMessagesDTO getLatestMessage(String interactionId, Pageable pageable);
    
    // Threading queries
    List<LeadMessagesDTO> getReplies(String parentMessageId);
    List<LeadMessagesDTO> getThread(String messageId);
    
    // Edit/Delete status queries
    List<LeadMessagesDTO> getEditedMessages(String interactionId);
    List<LeadMessagesDTO> getDeletedMessages(String interactionId);
    
    // AI processing queries
    List<LeadMessagesDTO> getUnprocessedMessages(String interactionId);
    List<LeadMessagesDTO> getMessagesWithSentiment(String interactionId);
    List<LeadMessagesDTO> getMessagesBySentimentRange(String interactionId, BigDecimal minSentiment, BigDecimal maxSentiment);
    
    // Search queries
    List<LeadMessagesDTO> searchMessageContent(String interactionId, String searchTerm);
    List<LeadMessagesDTO> searchMessages(String interactionId, String searchTerm);
    
    // Media queries
    List<LeadMessagesDTO> getMessagesWithMedia(String interactionId);
    List<LeadMessagesDTO> getMessagesByMediaType(String interactionId, String mediaType);
    
    // Update operations
    void editMessage(String recCode, String newContent, LocalDateTime editedTime, String userId);
    void markAsDeleted(String recCode, LocalDateTime deletedTime, String userId);
    void markAsProcessed(String recCode, BigDecimal sentimentScore);
    
    // Statistics
    Object[] getMessageSummary(String interactionId);
    long countMessagesByInteraction(String interactionId);
    
    /**
     * Get messages sorted chronologically (ASC) for conversation display
     * 
     * @param interactionId The interaction ID
     * @return List of messages sorted by timestamp ASC
     */
    List<LeadMessagesDTO> getMessagesByInteractionChronological(String interactionId);
    
    /**
     * Get all messages concatenated as text for AI processing
     * Format: "User: [message]\nAI: [response]\n..."
     * 
     * @param interactionId The interaction ID
     * @return Concatenated messages as text
     */
    String getAllMessagesAsText(String interactionId);
    
    /**
     * Get recent messages (limited by count) for conversation context
     * 
     * @param interactionId The interaction ID
     * @param limit Maximum number of messages to retrieve
     * @return List of recent messages sorted by timestamp DESC
     */
    List<LeadMessagesDTO> getRecentMessages(String interactionId, int limit);
    
    /**
     * Get messages after a specific timestamp (for incremental summary)
     * 
     * @param interactionId The interaction ID
     * @param afterTimestamp Get messages AFTER this timestamp
     * @return List of messages sorted by timestamp ASC
     */
    List<LeadMessagesDTO> getMessagesAfterTimestamp(String interactionId, LocalDateTime afterTimestamp);
    
    /**
     * Save messages in batch for conversation history
     * Used when EventLead is created to store all conversation messages up to that point
     * 
     * @param eventLeadId The EventLead ID
     * @param messages List of message items (User and AI messages)
     * @return List of saved message IDs
     */
    List<String> createMessagesInBatch(String eventLeadId, List<com.heptanesia.gorealla.dto.sales.BatchMessageItem> messages, String teamMemberType);
    
    /**
     * NEW METHOD FOR AGENT 2: Simple message save without AI response
     * 
     * Flow:
     * 1. Validate EventLead exists
     * 2. Get or create LeadInteraction for this EventLead
     * 3. Create LeadMessages record
     * 4. Update interaction message count
     * 5. Return simple acknowledgment
     * 
     * @param eventLeadId The EventLead ID
     * @param messageContent The message text
     * @param senderId The sender ID (from authenticated user)
     * @param teamMemberType Type of team member (User or ExternalPerson)
     * @return MessageSaveResponse with messageId and timestamp
     */
    MessageSaveResponse saveSimpleMessage(String eventLeadId, String messageContent, String senderId, String teamMemberType);
}