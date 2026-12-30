package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.config.LeadConversationConfig;
import com.heptanesia.gorealla.config.LeadTemperatureConfig;
import com.heptanesia.gorealla.dto.sales.*;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.exception.ServerErrorException;
import com.heptanesia.gorealla.exception.ValidationException;
import com.heptanesia.gorealla.service.sales.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.heptanesia.gorealla.dto.sales.ConversationSummaryResponse;
import com.heptanesia.gorealla.dto.sales.ConversationSummaryResponse.SummaryEntry;

/**
 * Lead Conversation Service Implementation
 * Orchestrates lead creation and management through conversational interactions
 */
@Service
@Transactional
public class LeadConversationServiceImpl implements LeadConversationService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadConversationServiceImpl.class);
    
    @Autowired
    private EventLeadsService eventLeadsService;
    
    @Autowired
    private LeadInteractionsService leadInteractionsService;
    
    @Autowired
    private LeadMessagesService leadMessagesService;
    
    @Autowired
    private GPTService gptService;
    
    @Autowired
    private WhisperService whisperService;
    
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;
    
    @Autowired
    private LeadConversationConfig conversationConfig;
    
    @Autowired
    private LeadTemperatureConfig temperatureConfig;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Store audio file locally
     * Returns the stored file path
     */
    private String storeAudioFile(MultipartFile file, String subfolder) throws IOException {
        if (file.isEmpty()) {
            throw new ValidationException("Cannot store empty file");
        }
        
        // Get file extension
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // Generate unique filename
        String fileName = UUID.randomUUID().toString() + extension;
        
        // Create directory structure: uploads/voice-notes/subfolder/yyyy/MM/
        LocalDateTime now = LocalDateTime.now();
        String relativePath = String.format("voice-notes/%s/%d/%02d/", 
                subfolder, now.getYear(), now.getMonthValue());
        
        Path uploadPath = Paths.get(uploadDir, relativePath);
        Files.createDirectories(uploadPath);
        
        // Save file
        Path destinationFile = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
        
        return destinationFile.toString();
    }
    
    /**
     * Create new lead with first message (text)
     */
    @Override
    public LeadConversationResponse createLeadWithMessage(CreateLeadWithMessageRequest request) {
        logger.info("Creating lead with message for eventId: {}", request.getEventId());
        
        try {
            // Step 1: Create EventLead with default values
            EventLeadsDTO eventLead = eventLeadsService.createWithDefaults(
                request.getEventId(),
                request.getSenderId()
            );
            logger.info("EventLead created: {}", eventLead.getRecCode());
            
            // Step 2: Create LeadInteraction for conversation
            LeadInteractionsDTO interaction = leadInteractionsService.createForConversation(
                eventLead.getRecCode(),
                request.getSenderType(),
                request.getSenderId()
            );
            logger.info("Interaction created: {}", interaction.getRecCode());
            
            // Step 3: Store user message
            LeadMessagesDTO userMessage = new LeadMessagesDTO();
            userMessage.setInteractionId(interaction.getRecCode());
            userMessage.setMessageType(request.getMessageType());
            userMessage.setMessageContent(request.getMessageContent());
            userMessage.setSenderType(request.getSenderType());
            userMessage.setSenderId(request.getSenderId());
            userMessage.setMessageTimestamp(LocalDateTime.now());
            userMessage.setIsProcessedByAI(false);
            
            LeadMessagesDTO savedUserMessage = leadMessagesService.createLeadMessage(userMessage);
            logger.info("User message saved: {}", savedUserMessage.getRecCode());
            
            // Step 4: Get AI response
            String aiResponseContent = gptService.getLeadConversationResponse(
                eventLead.getRecCode(),
                request.getMessageContent(),
                false // No history on first message
            );
            
            logger.info("AI response generated, length: {}", aiResponseContent.length());
            
            // Step 5: Generate summary
            String conversationText = request.getMessageContent() + "\n" + aiResponseContent;
            String summary = gptService.generateLeadSummary(conversationText);
            logger.info("Summary generated, length: {}", summary.length());
            
            // Step 6: Calculate temperature
            BigDecimal temperatureScore = gptService.calculateLeadTemperature(conversationText);
            String temperatureCategory = temperatureConfig.getTemperatureCategory(temperatureScore);
            logger.info("Temperature calculated: {} ({})", temperatureScore, temperatureCategory);
            
            // Step 7: Store AI response
            LeadMessagesDTO aiMessage = new LeadMessagesDTO();
            aiMessage.setInteractionId(interaction.getRecCode());
            aiMessage.setMessageType("Text");
            aiMessage.setMessageContent(aiResponseContent);
            aiMessage.setSenderType("ChatBot");
            aiMessage.setSenderId("GPT-AI");
            aiMessage.setMessageTimestamp(LocalDateTime.now());
            aiMessage.setIsProcessedByAI(true);
            
            LeadMessagesDTO savedAiMessage = leadMessagesService.createLeadMessage(aiMessage);
            logger.info("AI message saved: {}", savedAiMessage.getRecCode());
            
            // Step 8: Update EventLead with temperature
            eventLead.setTemperatureScore(temperatureScore);
            eventLead.setTemperatureCategory(temperatureCategory);
            eventLead.setLastInteractionDate(LocalDateTime.now());
            eventLead.setTotalInteractions(1);
            EventLeadsDTO updatedEventLead = eventLeadsService.updateEventLead(
                eventLead.getRecCode(), 
                eventLead
            );
            
            // Step 9: Update Interaction with summary
            interaction.setInteractionNotes(summary);
            LeadInteractionsDTO updatedInteraction = leadInteractionsService.updateSummary(
                interaction.getRecCode(),
                summary
            );
            
            // Step 10: Build response
            LeadConversationResponse response = new LeadConversationResponse();
            response.setEventLead(updatedEventLead);
            response.setInteraction(updatedInteraction);
            response.setUserMessage(savedUserMessage);
            response.setAiResponse(savedAiMessage);
            response.setSummary(summary);
            response.setTemperatureScore(temperatureScore);
            response.setTemperatureCategory(temperatureCategory);
            
            logger.info("Lead conversation created successfully");
            return response;
            
        } catch (ResourceNotFoundException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error creating lead with message: ", e);
            throw new ServerErrorException("Failed to create lead conversation: " + e.getMessage());
        }
    }
    
    
    
    /**
     * Create new lead with first message (voice)
     */
    @Override
    public LeadConversationResponse createLeadWithVoiceMessage(CreateLeadWithVoiceRequest request) {
        logger.info("Creating lead with voice message for eventId: {}", request.getEventId());
        
        try {
            // Step 1: Validate audio file
            if (request.getAudioFile() == null || request.getAudioFile().isEmpty()) {
                throw new ValidationException("Audio file is required");
            }
            
            // Step 2: Store audio file
            String storedFilePath = storeAudioFile(
                request.getAudioFile(),
                request.getEventId()
            );
            logger.info("Audio file stored: {}", storedFilePath);
            
            // Step 3: Transcribe audio
            Map<String, Object> transcriptionResult = whisperService.transcribeAudio(
                request.getAudioFile(),
                request.getModel(),
                request.getLanguage()
            );
            
            String transcription = (String) transcriptionResult.get("transcription");
            String detectedLanguage = (String) transcriptionResult.get("language");
            Double duration = (Double) transcriptionResult.get("durationSeconds");
            
            logger.info("Audio transcribed, language: {}, duration: {}s", detectedLanguage, duration);
            
            // Step 4: Create lead with transcribed text
            CreateLeadWithMessageRequest textRequest = new CreateLeadWithMessageRequest();
            textRequest.setEventId(request.getEventId());
            textRequest.setMessageContent(transcription);
            textRequest.setMessageType("Audio");
            textRequest.setSenderType(request.getSenderType());
            textRequest.setSenderId(request.getSenderId());
            
            LeadConversationResponse response = createLeadWithMessage(textRequest);
            
            // Step 5: Update user message with audio metadata
            LeadMessagesDTO userMessage = response.getUserMessage();
            userMessage.setMediaType(request.getAudioFile().getContentType());
            userMessage.setMediaPath(storedFilePath);
            userMessage.setMediaSize(request.getAudioFile().getSize());
            userMessage.setMediaDuration(duration != null ? duration.intValue() : null);
            
            LeadMessagesDTO updatedUserMessage = leadMessagesService.updateLeadMessage(
                userMessage.getRecCode(),
                userMessage
            );
            
            response.setUserMessage(updatedUserMessage);
            
            logger.info("Lead conversation created successfully with voice message");
            return response;
            
        } catch (ResourceNotFoundException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error creating lead with voice message: ", e);
            throw new ServerErrorException("Failed to create lead with voice: " + e.getMessage());
        }
    }
    
    /**
     * Send follow-up message on existing lead (text)
     */
    @Override
    public LeadConversationResponse sendFollowUpMessage(String eventLeadId, FollowUpMessageRequest request) {
        logger.info("Sending follow-up message for eventLeadId: {}", eventLeadId);
        
        try {
            // Step 1: Get existing EventLead
            EventLeadsDTO eventLead = eventLeadsService.getEventLeadById(eventLeadId);
            if (eventLead == null) {
                throw new ResourceNotFoundException("EventLead not found with ID: " + eventLeadId, eventLeadId);
            }
            
            // Step 2: Get existing interaction
            LeadInteractionsDTO interaction = leadInteractionsService.getByEventLeadId(eventLeadId);
            if (interaction == null) {
                throw new ResourceNotFoundException("No interaction found for EventLead: " + eventLeadId, eventLeadId);
            }
            
            // Step 3: Store user message
            LeadMessagesDTO userMessage = new LeadMessagesDTO();
            userMessage.setInteractionId(interaction.getRecCode());
            userMessage.setMessageType(request.getMessageType());
            userMessage.setMessageContent(request.getMessageContent());
            userMessage.setSenderType("TeamMember");
            userMessage.setSenderId(eventLead.getAssignedTeamMemberId());
            userMessage.setMessageTimestamp(LocalDateTime.now());
            userMessage.setIsProcessedByAI(false);
            
            LeadMessagesDTO savedUserMessage = leadMessagesService.createLeadMessage(userMessage);
            logger.info("Follow-up message saved: {}", savedUserMessage.getRecCode());
            
            // Step 4: Get conversation history (last N messages)
            int messageLimit = conversationConfig.getHistory().getMessageLimit();
            List<LeadMessagesDTO> recentMessages = leadMessagesService.getRecentMessages(
                interaction.getRecCode(),
                messageLimit
            );
            logger.info("Retrieved {} recent messages for context", recentMessages.size());
            
            // Step 5: Get AI response with history context
            String aiResponseContent = gptService.getLeadConversationResponse(
                eventLeadId,
                request.getMessageContent(),
                true // Include history
            );
            logger.info("AI response generated with history");
            
            // Step 6: Update summary from all messages
            String allMessagesText = leadMessagesService.getAllMessagesAsText(interaction.getRecCode());
            String summary = gptService.generateLeadSummary(allMessagesText);
            logger.info("Summary updated");
            
            // Step 7: Recalculate temperature
            BigDecimal temperatureScore = gptService.calculateLeadTemperature(allMessagesText);
            String temperatureCategory = temperatureConfig.getTemperatureCategory(temperatureScore);
            logger.info("Temperature recalculated: {} ({})", temperatureScore, temperatureCategory);
            
            // Step 8: Store AI response
            LeadMessagesDTO aiMessage = new LeadMessagesDTO();
            aiMessage.setInteractionId(interaction.getRecCode());
            aiMessage.setMessageType("Text");
            aiMessage.setMessageContent(aiResponseContent);
            aiMessage.setSenderType("ChatBot");
            aiMessage.setSenderId("GPT-AI");
            aiMessage.setMessageTimestamp(LocalDateTime.now());
            aiMessage.setIsProcessedByAI(true);
            
            LeadMessagesDTO savedAiMessage = leadMessagesService.createLeadMessage(aiMessage);
            logger.info("AI response saved");
            
            // Step 9: Update EventLead
            eventLead.setTemperatureScore(temperatureScore);
            eventLead.setTemperatureCategory(temperatureCategory);
            eventLead.setLastInteractionDate(LocalDateTime.now());
            eventLead.setLastInteractionDate(LocalDateTime.now());
            eventLead.setTotalInteractions(eventLead.getTotalInteractions() + 1);
            
            EventLeadsDTO updatedEventLead = eventLeadsService.updateEventLead(
                eventLeadId,
                eventLead
            );
            
            // Step 10: Update Interaction
            LeadInteractionsDTO updatedInteraction = leadInteractionsService.updateSummary(
                interaction.getRecCode(),
                summary
            );
            
            // Step 11: Build response
            LeadConversationResponse response = new LeadConversationResponse();
            response.setEventLead(updatedEventLead);
            response.setInteraction(updatedInteraction);
            response.setUserMessage(savedUserMessage);
            response.setAiResponse(savedAiMessage);
            response.setSummary(summary);
            response.setTemperatureScore(temperatureScore);
            response.setTemperatureCategory(temperatureCategory);
            
            logger.info("Follow-up message processed successfully");
            return response;
            
        } catch (ResourceNotFoundException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error sending follow-up message: ", e);
            throw new ServerErrorException("Failed to send follow-up message: " + e.getMessage());
        }
    }
    
    /**
     * Send follow-up message on existing lead (voice)
     */
    @Override
    public LeadConversationResponse sendFollowUpVoiceMessage(String eventLeadId, MultipartFile audioFile, String senderId) {
        logger.info("Sending follow-up voice message for eventLeadId: {}", eventLeadId);
        
        try {
            // Step 1: Validate audio file
            if (audioFile == null || audioFile.isEmpty()) {
                throw new ValidationException("Audio file is required");
            }
            
            // Step 2: Get EventLead to validate it exists
            EventLeadsDTO eventLead = eventLeadsService.getEventLeadById(eventLeadId);
            if (eventLead == null) {
                throw new ResourceNotFoundException("EventLead not found with ID: " + eventLeadId, senderId);
            }
            
            // Step 3: Store audio file
            String storedFilePath = storeAudioFile(
                audioFile,
                eventLeadId
            );
            logger.info("Audio file stored: {}", storedFilePath);
            
            // Step 4: Transcribe audio
            Map<String, Object> transcriptionResult = whisperService.transcribeAudio(
                audioFile,
                null, // Use default model
                null  // Auto-detect language
            );
            
            String transcription = (String) transcriptionResult.get("transcription");
            Double duration = (Double) transcriptionResult.get("durationSeconds");
            
            logger.info("Audio transcribed, duration: {}s", duration);
            
            // Step 5: Send follow-up with transcribed text
            FollowUpMessageRequest textRequest = new FollowUpMessageRequest();
            textRequest.setMessageContent(transcription);
            textRequest.setMessageType("Audio");
            
            LeadConversationResponse response = sendFollowUpMessage(eventLeadId, textRequest);
            
            // Step 6: Update user message with audio metadata
            LeadMessagesDTO userMessage = response.getUserMessage();
            userMessage.setMediaType(audioFile.getContentType());
            userMessage.setMediaPath(storedFilePath);
            userMessage.setMediaSize(audioFile.getSize());
            userMessage.setMediaDuration(duration != null ? duration.intValue() : null);
            
            LeadMessagesDTO updatedUserMessage = leadMessagesService.updateLeadMessage(
                userMessage.getRecCode(),
                userMessage
            );
            
            response.setUserMessage(updatedUserMessage);
            
            logger.info("Follow-up voice message processed successfully");
            return response;
            
        } catch (ResourceNotFoundException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error sending follow-up voice message: ", e);
            throw new ServerErrorException("Failed to send follow-up voice: " + e.getMessage());
        }
    }
    
    /**
     * Get conversation history for a lead
     */
    @Override
    public ConversationHistoryResponse getConversationHistory(String eventLeadId) {
        logger.info("Getting conversation history for eventLeadId: {}", eventLeadId);
        
        try {
            // Step 1: Get EventLead
            EventLeadsDTO eventLead = eventLeadsService.getEventLeadById(eventLeadId);
            if (eventLead == null) {
                throw new ResourceNotFoundException("EventLead not found with ID: " + eventLeadId, eventLeadId);
            }
            
            // Step 2: Get Interaction
            LeadInteractionsDTO interaction = leadInteractionsService.getByEventLeadId(eventLeadId);
            if (interaction == null) {
                throw new ResourceNotFoundException("No interaction found for EventLead: " + eventLeadId, eventLeadId);
            }
            
            // Step 3: Get all messages chronologically
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesByInteractionChronological(
                interaction.getRecCode()
            );
            logger.info("Retrieved {} messages", messages.size());
            
            // Step 4: Generate overall summary
//            String allMessagesText = leadMessagesService.getAllMessagesAsText(interaction.getRecCode());
//            String overallSummary = gptService.generateLeadSummary(allMessagesText);
            String overallSummary = "";
            logger.info("Overall summary generated");
            
            // Step 5: Build response
            ConversationHistoryResponse response = new ConversationHistoryResponse();
            response.setEventLead(eventLead);
            response.setInteraction(interaction);
            response.setMessages(messages);
            response.setOverallSummary(overallSummary);
            response.setTotalMessages(messages.size());
            
            logger.info("Conversation history retrieved successfully");
            return response;
            
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error getting conversation history: ", e);
            throw new ServerErrorException("Failed to get conversation history: " + e.getMessage());
        }
    }
    
    /**
     * Update EventLead with AI-extracted information
     * This can be called periodically or on-demand
     */
    @Override
    public void updateEventLeadFromConversation(String eventLeadId) {
        logger.info("Updating EventLead from conversation: {}", eventLeadId);
        
        try {
            // Step 1: Get EventLead
            EventLeadsDTO eventLead = eventLeadsService.getEventLeadById(eventLeadId);
            if (eventLead == null) {
                throw new ResourceNotFoundException("EventLead not found with ID: " + eventLeadId, eventLeadId);
            }
            
            // Step 2: Get Interaction
            LeadInteractionsDTO interaction = leadInteractionsService.getByEventLeadId(eventLeadId);
            if (interaction == null) {
                logger.warn("No interaction found for EventLead: {}", eventLeadId);
                return;
            }
            
            // Step 3: Get all messages
            String allMessagesText = leadMessagesService.getAllMessagesAsText(interaction.getRecCode());
            
            if (allMessagesText == null || allMessagesText.trim().isEmpty()) {
                logger.warn("No messages to extract information from");
                return;
            }
            
            // Step 4: Ask GPT to extract structured information
            @SuppressWarnings("unused")
			String extractionPrompt = "Extract the following information from this lead conversation:\n" +
                    "- Full name\n" +
                    "- Email\n" +
                    "- Phone number\n" +
                    "- Company name\n" +
                    "- Requirements/needs\n" +
                    "- Budget mentioned\n" +
                    "- Timeline\n\n" +
                    "Return ONLY the extracted information in a structured format. " +
                    "If information is not mentioned, write 'Not mentioned'.\n\n" +
                    "Conversation:\n" + allMessagesText;
            
            // Note: You would need to add a method to GPTService for structured extraction
            // For now, we'll log that this feature needs implementation
            logger.info("Information extraction would be performed here");
            logger.info("Extracted information would then update the EventLead fields");
            
            // TODO: Implement actual extraction and update logic when GPT service supports it
            // This would involve:
            // 1. Calling GPT with extraction prompt
            // 2. Parsing the response
            // 3. Updating EventLead fields (leadName, leadEmail, leadMobile, leadCompany, etc.)
            // 4. Saving the updated EventLead
            
            logger.info("EventLead update from conversation completed (placeholder)");
            
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error updating EventLead from conversation: ", e);
            throw new ServerErrorException("Failed to update EventLead: " + e.getMessage());
        }
    }
    
    /**
     * Generate incremental summary - returns structured data for AI
     */
    @Override
    public ConversationSummaryResponse generateIncrementalSummary(String eventLeadId) {
        logger.info("Generating incremental summary for eventLeadId: {}", eventLeadId);
        
        try {
            // Step 1: Get EventLead and Interaction
            EventLeadsDTO eventLead = eventLeadsService.getEventLeadById(eventLeadId);
            if (eventLead == null) {
                throw new ResourceNotFoundException("EventLead not found with ID: " + eventLeadId, eventLeadId);
            }
            
            LeadInteractionsDTO interaction = leadInteractionsService.getByEventLeadId(eventLeadId);
            if (interaction == null) {
                throw new ResourceNotFoundException("No interaction found for EventLead: " + eventLeadId, eventLeadId);
            }
            
            // Step 2: Parse existing summary history
            List<SummaryEntry> previousSummaries = new ArrayList<>();
            LocalDateTime lastSummaryTimestamp = null;
            
            if (interaction.getSummaryHistory() != null && !interaction.getSummaryHistory().trim().isEmpty()) {
                try {
                    previousSummaries = objectMapper.readValue(
                        interaction.getSummaryHistory(),
                        new TypeReference<List<SummaryEntry>>() {}
                    );
                    
                    // Get last summary timestamp
                    if (!previousSummaries.isEmpty()) {
                        lastSummaryTimestamp = previousSummaries.get(previousSummaries.size() - 1).getTimestamp();
                    }
                } catch (Exception e) {
                    logger.warn("Failed to parse summary history, treating as empty: {}", e.getMessage());
                }
            }
            
            // Step 3: Get messages
            List<LeadMessagesDTO> newMessages;
            if (lastSummaryTimestamp == null) {
                // No previous summary - get ALL messages
                logger.info("No previous summary found, getting all messages");
                newMessages = leadMessagesService.getMessagesByInteractionChronological(interaction.getRecCode());
            } else {
                // Get messages AFTER last summary
                logger.info("Getting messages after last summary timestamp: {}", lastSummaryTimestamp);
                newMessages = leadMessagesService.getMessagesAfterTimestamp(
                    interaction.getRecCode(),
                    lastSummaryTimestamp
                );
            }
            
            // Step 4: Build structured chat data for AI
            StringBuilder structuredData = new StringBuilder();
            
            // Add previous summaries context
            if (!previousSummaries.isEmpty()) {
                structuredData.append("=== PREVIOUS CONVERSATION SUMMARIES ===\n\n");
                for (int i = 0; i < previousSummaries.size(); i++) {
                    SummaryEntry entry = previousSummaries.get(i);
                    structuredData.append(String.format("Summary %d (Messages: %d, Time: %s):\n",
                        i + 1,
                        entry.getMessageCount(),
                        entry.getTimestamp()
                    ));
                    structuredData.append(entry.getSummary()).append("\n\n");
                }
                structuredData.append("=== NEW MESSAGES TO SUMMARIZE ===\n\n");
            } else {
                structuredData.append("=== ALL MESSAGES (First Summary) ===\n\n");
            }
            
            // Add new messages
            for (LeadMessagesDTO message : newMessages) {
                String sender = message.getSenderType().equals("ChatBot") ? "AI" : "User";
                structuredData.append(String.format("[%s] %s: %s\n",
                    message.getMessageTimestamp(),
                    sender,
                    message.getMessageContent()
                ));
            }
            
            // Step 5: Build response
            ConversationSummaryResponse response = new ConversationSummaryResponse();
            response.setEventLeadId(eventLeadId);
            response.setInteractionId(interaction.getRecCode());
            response.setPreviousSummaries(previousSummaries);
            response.setNewMessages(newMessages);
            response.setTotalMessages(interaction.getMessageCount());
            response.setNewMessageCount(newMessages.size());
            response.setLastSummaryTimestamp(lastSummaryTimestamp);
            
            if (!newMessages.isEmpty()) {
                response.setFirstNewMessageTimestamp(newMessages.get(0).getMessageTimestamp());
                response.setLastNewMessageTimestamp(newMessages.get(newMessages.size() - 1).getMessageTimestamp());
            }
            
            response.setStructuredChatData(structuredData.toString());
            
            logger.info("Summary data prepared: {} previous summaries, {} new messages",
                previousSummaries.size(), newMessages.size());
            
            return response;
            
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error generating incremental summary: ", e);
            throw new ServerErrorException("Failed to generate summary: " + e.getMessage());
        }
    }

    /**
     * Save summary generated by AI
     */
    @Override
    public LeadInteractionsDTO saveSummary(String eventLeadId, String summary) {
        logger.info("Saving summary for eventLeadId: {}", eventLeadId);
        
        try {
            // Get interaction
            LeadInteractionsDTO interaction = leadInteractionsService.getByEventLeadId(eventLeadId);
            if (interaction == null) {
                throw new ResourceNotFoundException("No interaction found for EventLead: " + eventLeadId, eventLeadId);
            }
            
            // Parse existing summaries
            List<SummaryEntry> summaries = new ArrayList<>();
            if (interaction.getSummaryHistory() != null && !interaction.getSummaryHistory().trim().isEmpty()) {
                try {
                    summaries = objectMapper.readValue(
                        interaction.getSummaryHistory(),
                        new TypeReference<List<SummaryEntry>>() {}
                    );
                } catch (Exception e) {
                    logger.warn("Failed to parse existing summaries, creating new list: {}", e.getMessage());
                }
            }
            
            // Get message count since last summary
            LocalDateTime lastSummaryTime = summaries.isEmpty() ? null : 
                summaries.get(summaries.size() - 1).getTimestamp();
            
            List<LeadMessagesDTO> newMessages;
            if (lastSummaryTime == null) {
                newMessages = leadMessagesService.getMessagesByInteractionChronological(interaction.getRecCode());
            } else {
                newMessages = leadMessagesService.getMessagesAfterTimestamp(
                    interaction.getRecCode(),
                    lastSummaryTime
                );
            }
            
            // Create message ID range
            String messageIdRange = "";
            if (!newMessages.isEmpty()) {
                String firstId = newMessages.get(0).getRecCode().substring(0, 8);
                String lastId = newMessages.get(newMessages.size() - 1).getRecCode().substring(0, 8);
                messageIdRange = firstId + " to " + lastId;
            }
            
            // Add new summary entry
            SummaryEntry newEntry = new SummaryEntry(
                summary,
                LocalDateTime.now(),
                newMessages.size(),
                messageIdRange
            );
            summaries.add(newEntry);
            
            // Convert to JSON
            String summaryHistoryJson = objectMapper.writeValueAsString(summaries);
            
            // Save to database
            interaction.setSummaryHistory(summaryHistoryJson);
            LeadInteractionsDTO updated = leadInteractionsService.updateLeadInteraction(
                interaction.getRecCode(),
                interaction
            );
            
            logger.info("Summary saved successfully with {} total summaries", summaries.size());
            return updated;
            
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error saving summary: ", e);
            throw new ServerErrorException("Failed to save summary: " + e.getMessage());
        }
    }

}