package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Lead Conversation Service Interface
 * Handles lead creation and management through conversational interactions
 * 
 * This service orchestrates:
 * - Automatic EventLead creation on first message
 * - Text and voice message handling
 * - AI-powered responses and analysis
 * - Lead temperature scoring
 * - Conversation summarization
 */
public interface LeadConversationService {
    
    /**
     * Create new lead with first message (text)
     * 
     * Flow:
     * 1. Create EventLead with default values
     * 2. Create LeadInteraction for conversation
     * 3. Store user's text message
     * 4. Get AI response
     * 5. Generate summary
     * 6. Calculate temperature score
     * 7. Store AI response
     * 8. Update EventLead with temperature
     * 
     * @param request CreateLeadWithMessageRequest containing eventId, message content, sender info
     * @return LeadConversationResponse with all created entities and AI analysis
     */
    LeadConversationResponse createLeadWithMessage(CreateLeadWithMessageRequest request);
    
    /**
     * Create new lead with first message (voice)
     * 
     * Flow:
     * 1. Store audio file
     * 2. Transcribe using Whisper
     * 3. Create lead with transcribed text (calls createLeadWithMessage internally)
     * 4. Update message with audio metadata
     * 
     * @param request CreateLeadWithVoiceRequest containing eventId, audio file, sender info
     * @return LeadConversationResponse with transcription and AI analysis
     */
    LeadConversationResponse createLeadWithVoiceMessage(CreateLeadWithVoiceRequest request);
    
    /**
     * Send follow-up message on existing lead (text)
     * 
     * Flow:
     * 1. Validate EventLead exists
     * 2. Get existing interaction
     * 3. Store user's message
     * 4. Get conversation history (last N messages)
     * 5. Get AI response with history context
     * 6. Update summary from all messages
     * 7. Recalculate temperature
     * 8. Store AI response
     * 9. Update EventLead and Interaction
     * 
     * @param eventLeadId The EventLead ID
     * @param request FollowUpMessageRequest containing message content
     * @return LeadConversationResponse with updated information
     */
    LeadConversationResponse sendFollowUpMessage(String eventLeadId, FollowUpMessageRequest request);
    
    /**
     * Send follow-up message on existing lead (voice)
     * 
     * Flow:
     * 1. Store audio file
     * 2. Transcribe using Whisper
     * 3. Send follow-up with transcribed text (calls sendFollowUpMessage internally)
     * 4. Update message with audio metadata
     * 
     * @param eventLeadId The EventLead ID
     * @param audioFile The audio file
     * @param senderId The sender ID
     * @return LeadConversationResponse with transcription and updated information
     */
    LeadConversationResponse sendFollowUpVoiceMessage(String eventLeadId, MultipartFile audioFile, String senderId);
    
    /**
     * Get conversation history for a lead
     * 
     * Returns:
     * - EventLead details
     * - Interaction details
     * - All messages chronologically sorted
     * - Overall conversation summary
     * - Total message count
     * 
     * @param eventLeadId The EventLead ID
     * @return ConversationHistoryResponse with complete conversation data
     */
    ConversationHistoryResponse getConversationHistory(String eventLeadId);
    
    /**
     * Update EventLead with AI-extracted information
     * 
     * Extracts from conversation:
     * - Full name
     * - Email
     * - Phone
     * - Company name
     * - Requirements
     * - Budget information
     * - Timeline
     * 
     * This can be called:
     * - Periodically via scheduled job
     * - On-demand via API endpoint
     * - After specific conversation milestones
     * 
     * @param eventLeadId The EventLead ID
     */
    void updateEventLeadFromConversation(String eventLeadId);
    
    /**
     * ADD THIS METHOD TO LeadConversationService.java interface
     */

    /**
     * Generate incremental summary for conversation
     * 
     * Logic:
     * 1. Get interaction by eventLeadId
     * 2. Parse existing summaryHistory JSON
     * 3. If no previous summary: Get ALL messages
     * 4. If previous summary exists: Get messages AFTER last summary timestamp
     * 5. Build structured response with:
     *    - Previous summaries
     *    - New messages to summarize
     *    - Metadata
     * 6. Return data for AI to generate summary
     * 
     * NOTE: This method returns DATA for summarization
     * The actual AI summarization happens on the agent side
     * Agent will call saveSummary() to store the generated summary
     * 
     * @param eventLeadId The EventLead ID
     * @return ConversationSummaryResponse with structured data for AI
     */
    ConversationSummaryResponse generateIncrementalSummary(String eventLeadId);

    /**
     * Save generated summary to database
     * Called by agent after AI generates the summary
     * 
     * Logic:
     * 1. Parse existing summaryHistory JSON
     * 2. Add new summary entry
     * 3. Save back to database
     * 
     * @param eventLeadId The EventLead ID
     * @param summary The AI-generated summary text
     * @return Updated LeadInteractionsDTO
     */
    LeadInteractionsDTO saveSummary(String eventLeadId, String summary);
}