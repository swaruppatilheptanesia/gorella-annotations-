package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadInteractionsDTO;
import com.heptanesia.gorealla.dto.sales.LeadMessagesDTO;
import com.heptanesia.gorealla.dto.sales.MessageSaveResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.LeadMessages;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadInteractionsService;
import com.heptanesia.gorealla.service.sales.LeadMessagesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeadMessagesServiceImpl implements LeadMessagesService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadMessagesServiceImpl.class);
    
    @Autowired
    private LeadMessagesRepository leadMessagesRepository;
    
    @Autowired
    private LeadInteractionsRepository leadInteractionsRepository;
    
    @Autowired
    private EventLeadsRepository eventLeadsRepository;
    
    @Autowired
    private LeadInteractionsService leadInteractionsService;
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    @Override
    public LeadMessagesDTO createLeadMessage(LeadMessagesDTO leadMessagesDTO) {
        logger.info("Creating new lead message for interaction: {}", leadMessagesDTO.getInteractionId());
        
        if (!leadInteractionsRepository.existsById(leadMessagesDTO.getInteractionId())) {
            throw new ResourceNotFoundException("LeadInteraction", leadMessagesDTO.getInteractionId());
        }
        
        LeadMessages message = new LeadMessages();
        mapDtoToEntity(leadMessagesDTO, message);
        message.setInsertUser(getCurrentUserId());
        
        LeadMessages savedMessage = leadMessagesRepository.save(message);
        
        return mapEntityToDto(savedMessage);
    }
    
    @Override
    public LeadMessagesDTO updateLeadMessage(String recCode, LeadMessagesDTO leadMessagesDTO) {
        logger.info("Updating lead message: {}", recCode);
        
        LeadMessages message = getLeadMessageEntityById(recCode);
        
        mapDtoToEntity(leadMessagesDTO, message);
        message.setUpdateUser(getCurrentUserId());
        
        LeadMessages updatedMessage = leadMessagesRepository.save(message);
        
        return mapEntityToDto(updatedMessage);
    }
    
    @Override
    public LeadMessagesDTO getLeadMessageById(String recCode) {
        LeadMessages message = getLeadMessageEntityById(recCode);
        return mapEntityToDto(message);
    }
    
    @Override
    public Page<LeadMessagesDTO> getAllLeadMessages(Pageable pageable) {
        return leadMessagesRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteLeadMessage(String recCode, String userId) {
        logger.info("Deleting lead message: {}", recCode);
        
        LeadMessages message = getLeadMessageEntityById(recCode);
        message.setActiveFlag(false);
        message.setUpdateUser(userId);
        leadMessagesRepository.save(message);
    }
    
    @Override
    public List<LeadMessagesDTO> getMessagesByInteraction(String interactionId) {
        return leadMessagesRepository.findByInteractionId(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadMessagesDTO> getMessagesByInteraction(String interactionId, Pageable pageable) {
        return leadMessagesRepository.findByInteractionIdAndActiveFlag(interactionId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<LeadMessagesDTO> getMessagesByType(String interactionId, String messageType) {
        return leadMessagesRepository.findByInteractionIdAndMessageTypeAndActiveFlag(interactionId, messageType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    
    @Override
    public long countMessagesByInteraction(String interactionId) {
        return leadMessagesRepository.countByInteractionIdAndActiveFlag(interactionId, true);
    }
    
    
    // Helper methods
    
    private LeadMessages getLeadMessageEntityById(String recCode) {
        return leadMessagesRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadMessage", recCode));
    }
    
    private LeadMessagesDTO mapEntityToDto(LeadMessages entity) {
        LeadMessagesDTO dto = new LeadMessagesDTO();
        
        // Basic fields
        dto.setRecCode(entity.getRecCode());
        dto.setInteractionId(entity.getInteractionId());
        dto.setMessageType(entity.getMessageType());
        dto.setMessageContent(entity.getMessageContent());
        dto.setSenderType(entity.getSenderType());
        dto.setSenderId(entity.getSenderId());
        dto.setMessageTimestamp(entity.getMessageTimestamp());
        
        // Media fields - CORRECTED: entity has mediaPath, not mediaUrl
        dto.setMediaType(entity.getMediaType());
        dto.setMediaPath(entity.getMediaPath());  // CHANGED from getMediaUrl()
        dto.setMediaSize(entity.getMediaSize());
        dto.setMediaDuration(entity.getMediaDuration());
        dto.setMediaThumbnailPath(entity.getMediaThumbnailPath());
        
        // Transcription fields - REMOVED: No getIsTranscribed(), getTranscriptionText(), getTranscriptionConfidence()
        // These fields don't exist in LeadMessages entity
        
        // Edit/Delete tracking
        dto.setIsEdited(entity.getIsEdited());
        dto.setEditedTimestamp(entity.getEditedTimestamp());
        dto.setIsDeleted(entity.getIsDeleted());
        dto.setDeletedTimestamp(entity.getDeletedTimestamp());
        
        // Threading
        dto.setParentMessageId(entity.getParentMessageId());
        
        // AI Processing
        dto.setIsProcessedByAI(entity.getIsProcessedByAI());
        dto.setAiSentimentScore(entity.getAiSentimentScore());
        dto.setAiExtractedKeywords(entity.getAiExtractedKeywords());
        
        // Metadata
        dto.setMessageMetadata(entity.getMessageMetadata());
        
        // Audit fields
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadMessagesDTO dto, LeadMessages entity) {
        if (dto.getInteractionId() != null) {
            entity.setInteractionId(dto.getInteractionId());
        }
        if (dto.getMessageType() != null) {
            entity.setMessageType(dto.getMessageType());
        }
        if (dto.getMessageContent() != null) {
            entity.setMessageContent(dto.getMessageContent());
        }
        if (dto.getSenderType() != null) {
            entity.setSenderType(dto.getSenderType());
        }
        if (dto.getSenderId() != null) {
            entity.setSenderId(dto.getSenderId());
        }
        if (dto.getMessageTimestamp() != null) {
            entity.setMessageTimestamp(dto.getMessageTimestamp());
        }
        
        // Media fields - CORRECTED
        if (dto.getMediaType() != null) {
            entity.setMediaType(dto.getMediaType());
        }
        if (dto.getMediaPath() != null) {
            entity.setMediaPath(dto.getMediaPath());  // CHANGED from setMediaUrl()
        }
        if (dto.getMediaSize() != null) {
            entity.setMediaSize(dto.getMediaSize());
        }
        if (dto.getMediaDuration() != null) {
            entity.setMediaDuration(dto.getMediaDuration());
        }
        if (dto.getMediaThumbnailPath() != null) {
            entity.setMediaThumbnailPath(dto.getMediaThumbnailPath());
        }
        
        // REMOVED: Transcription fields don't exist in entity
        
        // Edit/Delete tracking
        if (dto.getIsEdited() != null) {
            entity.setIsEdited(dto.getIsEdited());
        }
        if (dto.getEditedTimestamp() != null) {
            entity.setEditedTimestamp(dto.getEditedTimestamp());
        }
        if (dto.getIsDeleted() != null) {
            entity.setIsDeleted(dto.getIsDeleted());
        }
        if (dto.getDeletedTimestamp() != null) {
            entity.setDeletedTimestamp(dto.getDeletedTimestamp());
        }
        
        // Threading
        if (dto.getParentMessageId() != null) {
            entity.setParentMessageId(dto.getParentMessageId());
        }
        
        // AI Processing
        if (dto.getIsProcessedByAI() != null) {
            entity.setIsProcessedByAI(dto.getIsProcessedByAI());
        }
        if (dto.getAiSentimentScore() != null) {
            entity.setAiSentimentScore(dto.getAiSentimentScore());
        }
        if (dto.getAiExtractedKeywords() != null) {
            entity.setAiExtractedKeywords(dto.getAiExtractedKeywords());
        }
        
        // Metadata
        if (dto.getMessageMetadata() != null) {
            entity.setMessageMetadata(dto.getMessageMetadata());
        }
    }

    
    @Override
    public List<LeadMessagesDTO> getTextMessages(String interactionId) {
        return leadMessagesRepository.findTextMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getAudioMessages(String interactionId) {
        return leadMessagesRepository.findAudioMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getImageMessages(String interactionId) {
        return leadMessagesRepository.findImageMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<Object[]> getCountByMessageType(String interactionId) {
        return leadMessagesRepository.countByMessageType(interactionId, true);
    }

    // Sender queries
    @Override
    public List<LeadMessagesDTO> getMessagesBySenderType(String interactionId, String senderType) {
        return leadMessagesRepository.findBySenderType(interactionId, senderType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getTeamMemberMessages(String interactionId) {
        return leadMessagesRepository.findTeamMemberMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getChatBotMessages(String interactionId) {
        return leadMessagesRepository.findChatBotMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    // Time-based queries
    @Override
    public List<LeadMessagesDTO> getMessagesByTimeRange(String interactionId, LocalDateTime startTime, LocalDateTime endTime) {
        return leadMessagesRepository.findByTimeRange(interactionId, startTime, endTime, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getRecentMessages(String interactionId, LocalDateTime sinceTime) {
        return leadMessagesRepository.findRecentMessages(interactionId, sinceTime, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public LeadMessagesDTO getLatestMessage(String interactionId, Pageable pageable) {
        Page<LeadMessages> messages = leadMessagesRepository.findLatestMessage(interactionId, true, pageable);
        return messages.hasContent() ? mapEntityToDto(messages.getContent().get(0)) : null;
    }

    // Threading queries
    @Override
    public List<LeadMessagesDTO> getReplies(String parentMessageId) {
        return leadMessagesRepository.findReplies(parentMessageId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getThread(String messageId) {
        return leadMessagesRepository.findThread(messageId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    // Edit/Delete status queries
    @Override
    public List<LeadMessagesDTO> getEditedMessages(String interactionId) {
        return leadMessagesRepository.findEditedMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getDeletedMessages(String interactionId) {
        return leadMessagesRepository.findDeletedMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    // AI processing queries
    @Override
    public List<LeadMessagesDTO> getUnprocessedMessages(String interactionId) {
        return leadMessagesRepository.findUnprocessedMessages(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getMessagesWithSentiment(String interactionId) {
        return leadMessagesRepository.findMessagesWithSentiment(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getMessagesBySentimentRange(String interactionId, BigDecimal minSentiment, BigDecimal maxSentiment) {
        return leadMessagesRepository.findBySentimentRange(interactionId, minSentiment, maxSentiment, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    // Search queries
    @Override
    public List<LeadMessagesDTO> searchMessageContent(String interactionId, String searchTerm) {
        return leadMessagesRepository.searchMessageContent(interactionId, searchTerm, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> searchMessages(String interactionId, String searchTerm) {
        return leadMessagesRepository.searchMessages(interactionId, searchTerm, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    // Media queries
    @Override
    public List<LeadMessagesDTO> getMessagesWithMedia(String interactionId) {
        return leadMessagesRepository.findMessagesWithMedia(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMessagesDTO> getMessagesByMediaType(String interactionId, String mediaType) {
        return leadMessagesRepository.findByMediaType(interactionId, mediaType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    // Update operations
    @Override
    public void editMessage(String recCode, String newContent, LocalDateTime editedTime, String userId) {
        LeadMessages message = getLeadMessageEntityById(recCode);
        message.setMessageContent(newContent);
//        message.setIsProcessedByAI(true);
        message.setUpdateDate(editedTime);
        message.setUpdateUser(userId);
        leadMessagesRepository.save(message);
        logger.info("Message edited: {}", recCode);
    }

    @Override
    public void markAsDeleted(String recCode, LocalDateTime deletedTime, String userId) {
        LeadMessages message = getLeadMessageEntityById(recCode);
//        message.setIsDeleted(true);
        message.setUpdateDate(deletedTime);
        message.setUpdateUser(userId);
        leadMessagesRepository.save(message);
        logger.info("Message marked as deleted: {}", recCode);
    }

    @Override
    public void markAsProcessed(String recCode, BigDecimal sentimentScore) {
        LeadMessages message = getLeadMessageEntityById(recCode);
        message.setIsProcessedByAI(true);
//        message.setAiSentimentScore(sentimentScore);
        message.setUpdateUser(getCurrentUserId());
        leadMessagesRepository.save(message);
        logger.info("Message marked as AI processed: {}", recCode);
    }

    // Statistics
    @Override
    public Object[] getMessageSummary(String interactionId) {
        return leadMessagesRepository.getMessageSummary(interactionId, true);
    }
    
    
    /**
     * Get messages sorted chronologically (ASC) for conversation display
     */
    @Override
    public List<LeadMessagesDTO> getMessagesByInteractionChronological(String interactionId) {
        logger.info("Getting chronological messages for interaction: {}", interactionId);
        
        try {
            // Get messages sorted by timestamp ASC
        	List<LeadMessages> messages = leadMessagesRepository.findByInteractionId(interactionId, true)
        		    .stream()
        		    .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
        		        Collections.reverse(list);
        		        return list;
        		    }));
            
            // Convert to DTOs
            List<LeadMessagesDTO> dtos = messages.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
            
            logger.info("Retrieved {} chronological messages", dtos.size());
            
            return dtos;
            
        } catch (Exception e) {
            logger.error("Error getting chronological messages: ", e);
            throw new ServerErrorException("Failed to retrieve messages: " + e.getMessage());
        }
    }

    
    /**
     * Get all messages concatenated as text for AI processing
     * Format: "User: [message]\nAI: [response]\n..."
     */
    @Override
    public String getAllMessagesAsText(String interactionId) {
        logger.info("Getting all messages as text for interaction: {}", interactionId);
        
        try {
            // Get messages chronologically
            List<LeadMessages> messages = leadMessagesRepository.findByInteractionId(
                interactionId, true
            );
            
            if (messages == null || messages.isEmpty()) {
                return "";
            }
            
            // Build concatenated text
            StringBuilder sb = new StringBuilder();
            
            for (LeadMessages message : messages) {
                // Determine sender label
                String senderLabel;
                if ("ChatBot".equals(message.getSenderType())) {
                    senderLabel = "AI";
                } else if ("TeamMember".equals(message.getSenderType())) {
                    senderLabel = "User";
                } else {
                    senderLabel = message.getSenderType();
                }
                
                // Get message content
                String content = message.getMessageContent();
                if (content != null && !content.trim().isEmpty()) {
                    sb.append(senderLabel)
                      .append(": ")
                      .append(content.trim())
                      .append("\n");
                }
            }
            
            String result = sb.toString().trim();
            
            logger.info("Generated text from {} messages, length: {}", messages.size(), result.length());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error getting messages as text: ", e);
            throw new ServerErrorException("Failed to retrieve messages as text: " + e.getMessage());
        }
    }

    /**
     * Get recent messages (limited by count) for conversation context
     */
    @Override
    public List<LeadMessagesDTO> getRecentMessages(String interactionId, int limit) {
        logger.info("Getting {} recent messages for interaction: {}", limit, interactionId);
        
        try {
            // Get messages sorted by timestamp DESC and limit the results
//            Pageable pageable = PageRequest.of(0, limit);
            
            List<LeadMessages> messages = leadMessagesRepository.findByInteractionId(
                interactionId, true
            );
            
//            List<LeadMessages> messages = messagesPage.getContent();
            
            // Reverse the list to get chronological order (oldest first)
            logger.info("deinf mesg", messages);
            Collections.reverse(messages);
            
            // Convert to DTOs
            List<LeadMessagesDTO> dtos = messages.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
            
            logger.info("Retrieved {} recent messages", dtos.size());
            
            return dtos;
            
        } catch (Exception e) {
            logger.error("Error getting recent messages: ", e);
            throw new ServerErrorException("Failed to retrieve recent messages: " + e.getMessage());
        }
    
    }
    
    @Override
    public List<LeadMessagesDTO> getMessagesAfterTimestamp(String interactionId, LocalDateTime afterTimestamp) {
        logger.info("Getting messages for interaction {} after timestamp: {}", interactionId, afterTimestamp);
        
        try {
            List<LeadMessages> messages = leadMessagesRepository.findByInteractionIdAndMessageTimestampAfterAndActiveFlag(
                interactionId,
                afterTimestamp,
                true
            );
            
            return messages.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting messages after timestamp: ", e);
            throw new ServerErrorException("Failed to get messages");
        }
    }
    
    /**
     * NEW METHOD FOR AGENT 2: Simple message save without AI response
     * 
     * This method is used by Agent 2 to simply record user messages without generating AI responses.
     * It handles the complete flow of message creation and interaction management.
     */
    @Override
    public MessageSaveResponse saveSimpleMessage(String eventLeadId, String messageContent, String senderId, String teamMemberType) {
        logger.info("Saving simple message for eventLeadId: {}, senderId: {}", eventLeadId, senderId);
        
        try {
            // Step 1: Validate EventLead exists
            if (!eventLeadsRepository.existsById(eventLeadId)) {
                throw new ResourceNotFoundException("EventLead not found with ID: " + eventLeadId, eventLeadId);
            }
            
            // Step 2: Get or create LeadInteraction for this EventLead
            LeadInteractionsDTO interaction = leadInteractionsService.getByEventLeadId(eventLeadId);
            
            if (interaction == null) {
                // No interaction exists, create one
                logger.info("No existing interaction found, creating new one for eventLeadId: {}", eventLeadId);
                interaction = leadInteractionsService.createForConversation(eventLeadId, teamMemberType, senderId);
                logger.info("Created new interaction with ID: {}", interaction.getRecCode());
            }
            
            // Step 3: Create LeadMessages entity
            LeadMessages message = new LeadMessages();
            
            // Set message fields
            message.setRecCode(UUID.randomUUID().toString());
            message.setInteractionId(interaction.getRecCode());
            message.setMessageType("Text");
            message.setMessageContent(messageContent);
            message.setSenderType("TeamMember"); // User or ExternalPerson sending the message
            message.setSenderId(senderId);
            message.setMessageTimestamp(LocalDateTime.now());
            
            // Set flags
            message.setIsEdited(false);
            message.setIsDeleted(false);
            message.setIsProcessedByAI(false);
            message.setActiveFlag(true);
            
            // Set audit fields
            message.setInsertUser(senderId);
            message.setInsertDate(LocalDateTime.now());
            
            // Step 4: Save message to database
            LeadMessages savedMessage = leadMessagesRepository.save(message);
            logger.info("Message saved successfully with ID: {}", savedMessage.getRecCode());
            
            // Step 5: Update interaction message count
            interaction.setMessageCount(
                interaction.getMessageCount() != null ? interaction.getMessageCount() + 1 : 1
            );
            interaction.setUpdateUser(senderId);
            interaction.setUpdateDate(LocalDateTime.now());
            leadInteractionsService.updateLeadInteraction(interaction.getRecCode(), interaction);
            
            logger.info("Interaction message count updated. Total messages: {}", interaction.getMessageCount());
            
            // Step 6: Return simple acknowledgment
            MessageSaveResponse response = new MessageSaveResponse(
                savedMessage.getRecCode(),
                savedMessage.getMessageTimestamp(),
                "Your response has been recorded"
            );
            
            logger.info("Simple message save completed successfully");
            return response;
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead not found: {}", eventLeadId);
            throw e;
        } catch (Exception e) {
            logger.error("Error saving simple message: ", e);
            throw new ServerErrorException("Failed to save message: " + e.getMessage());
        }
    }

    
    /**
     * Save messages in batch for conversation history
     * This is called after EventLead creation to save all conversation messages
     */
    @Override
    public List<String> createMessagesInBatch(String eventLeadId, List<com.heptanesia.gorealla.dto.sales.BatchMessageItem> messages,String teamMemberType) {
        logger.info("Saving {} messages in batch for eventLeadId: {}", messages.size(), eventLeadId);
        
        try {
            // Get the interaction for this eventLeadId
//            com.heptanesia.gorealla.model.sales.LeadInteractions interaction = 
//                leadInteractionsRepository.findByEventLeadId(eventLeadId, true)
//                    .stream()
//                    .findFirst()
//                    .orElseThrow(() -> new ResourceNotFoundException("No interaction found for EventLead: " + eventLeadId, eventLeadId));
        	
        	LeadInteractionsDTO interaction = leadInteractionsService.getByEventLeadId(eventLeadId);

        	if (interaction == null) {
        	   
        	    logger.info("No existing interaction found, creating new one for eventLeadId: {}", eventLeadId);
        	    interaction = leadInteractionsService.createForConversation(eventLeadId, teamMemberType, getCurrentUserId());
        	    logger.info("Created new interaction with ID: {}", interaction.getRecCode());
        	}
            
            String interactionId = interaction.getRecCode();
            String currentUserId = getCurrentUserId();
            
            List<String> savedMessageIds = new java.util.ArrayList<>();
            
            // Create and save each message
            for (com.heptanesia.gorealla.dto.sales.BatchMessageItem item : messages) {
                LeadMessages message = new LeadMessages();
                
                // Set required fields
                message.setInteractionId(interactionId);
                message.setMessageType("Text");  // Batch messages are text-based
                message.setMessageContent(item.getMessageContent());
                message.setMessageTimestamp(item.getMessageTimestamp());
                
                // Map sender type: "User" -> "TeamMember", "AI" -> "ChatBot"
                if ("User".equalsIgnoreCase(item.getSenderType())) {
                    message.setSenderType("TeamMember");
                    message.setSenderId(interaction.getInsertUser());  // Use team member from interaction
                } else if ("AI".equalsIgnoreCase(item.getSenderType())) {
                    message.setSenderType("ChatBot");
                    message.setSenderId("AI_ASSISTANT");
                } else {
                    // Default to the provided sender type
                    message.setSenderType(item.getSenderType());
                }
                
                // Set audit fields
                message.setInsertUser(currentUserId);
                message.setActiveFlag(true);
                message.setIsProcessedByAI(false);
                message.setIsEdited(false);
                message.setIsDeleted(false);
                
                // Save message
                LeadMessages savedMessage = leadMessagesRepository.save(message);
                savedMessageIds.add(savedMessage.getRecCode());
                
                logger.debug("Saved message {} with ID: {}", item.getSenderType(), savedMessage.getRecCode());
            }
            
            logger.info("Successfully saved {} messages in batch for eventLeadId: {}", savedMessageIds.size(), eventLeadId);
            
            return savedMessageIds;
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead or Interaction not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error saving messages in batch: ", e);
            throw new ServerErrorException("Failed to save messages in batch: " + e.getMessage());
        }
    }
}