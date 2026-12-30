package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.dto.sales.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.sales.LeadConversationService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Lead Conversation Controller
 * Handles lead creation and management through conversational interactions
 * 
 * Base URL: /api/v1/sales/lead-conversations
 * 
 * Features:
 * - Auto-create EventLeads on first message
 * - Text and voice message support
 * - AI-powered responses and analysis
 * - Lead temperature scoring
 * - Conversation history
 */
@RestController
@RequestMapping("/api/v1/sales/lead-conversations")
public class LeadConversationController {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadConversationController.class);
    
    @Autowired
    private LeadConversationService leadConversationService;
    
    @Autowired
    private ApiResponseBuilder responseBuilder;
    
    /**
     * Endpoint 1: Create New Lead with Text Message
     * 
     * POST /api/v1/sales/lead-conversations/create
     * 
     * Creates a new EventLead automatically when a user sends their first text message.
     * Returns the created lead, interaction, messages, AI response, and temperature analysis.
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PostMapping("/create")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadConversationResponse>> createLeadWithMessage(
            @Valid @RequestBody CreateLeadWithMessageRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating lead with text message for eventId: {}", request.getEventId());
        
        try {
            LeadConversationResponse response = leadConversationService.createLeadWithMessage(request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Lead conversation created successfully", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Event not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating lead with message: ", e);
            throw new ServerErrorException("Failed to create lead conversation");
        }
    }
    
    /**
     * Endpoint 2: Create New Lead with Voice Message
     * 
     * POST /api/v1/sales/lead-conversations/create-voice
     * 
     * Creates a new EventLead when a user sends their first voice message.
     * Transcribes audio using Whisper, then processes like text message.
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PostMapping("/create-voice")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadConversationResponse>> createLeadWithVoiceMessage(
            @RequestParam("eventId") String eventId,
            @RequestParam("audioFile") MultipartFile audioFile,
            @RequestParam("senderType") String senderType,
            @RequestParam("senderId") String senderId,
            @RequestParam(value = "model", required = false) String model,
            @RequestParam(value = "language", required = false) String language,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating lead with voice message for eventId: {}", eventId);
        
        try {
            // Build request object
            CreateLeadWithVoiceRequest request = new CreateLeadWithVoiceRequest();
            request.setEventId(eventId);
            request.setAudioFile(audioFile);
            request.setSenderType(senderType);
            request.setSenderId(senderId);
            request.setModel(model);
            request.setLanguage(language);
            
            LeadConversationResponse response = leadConversationService.createLeadWithVoiceMessage(request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Lead conversation created with voice message", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Event not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating lead with voice message: ", e);
            throw new ServerErrorException("Failed to create lead with voice message");
        }
    }
    
    /**
     * Endpoint 3: Send Follow-up Text Message
     * 
     * POST /api/v1/sales/lead-conversations/{eventLeadId}/message
     * 
     * Sends a follow-up text message on an existing lead conversation.
     * Updates temperature score and summary based on full conversation history.
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PostMapping("/{eventLeadId}/message")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadConversationResponse>> sendFollowUpMessage(
            @PathVariable String eventLeadId,
            @Valid @RequestBody FollowUpMessageRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending follow-up message for eventLeadId: {}", eventLeadId);
        
        try {
            LeadConversationResponse response = leadConversationService.sendFollowUpMessage(
                eventLeadId, 
                request
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Follow-up message sent successfully", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending follow-up message: ", e);
            throw new ServerErrorException("Failed to send follow-up message");
        }
    }
    
    /**
     * Endpoint 4: Send Follow-up Voice Message
     * 
     * POST /api/v1/sales/lead-conversations/{eventLeadId}/voice-message
     * 
     * Sends a follow-up voice message on an existing lead conversation.
     * Transcribes audio, then processes like text follow-up.
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PostMapping("/{eventLeadId}/voice-message")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadConversationResponse>> sendFollowUpVoiceMessage(
            @PathVariable String eventLeadId,
            @RequestParam("audioFile") MultipartFile audioFile,
            @RequestParam("senderId") String senderId,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending follow-up voice message for eventLeadId: {}", eventLeadId);
        
        try {
            LeadConversationResponse response = leadConversationService.sendFollowUpVoiceMessage(
                eventLeadId,
                audioFile,
                senderId
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Follow-up voice message sent successfully", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending follow-up voice message: ", e);
            throw new ServerErrorException("Failed to send follow-up voice message");
        }
    }
    
    /**
     * Endpoint 5: Get Conversation History
     * 
     * GET /api/v1/sales/lead-conversations/{eventLeadId}/history
     * 
     * Retrieves complete conversation history for a lead including:
     * - EventLead details
     * - Interaction details
     * - All messages chronologically
     * - Overall conversation summary
     * - Total message count
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @GetMapping("/{eventLeadId}/history")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<ConversationHistoryResponse>> getConversationHistory(
            @PathVariable String eventLeadId,
            HttpServletRequest httpRequest) {
        
        logger.info("Getting conversation history for eventLeadId: {}", eventLeadId);
        
        try {
            ConversationHistoryResponse response = leadConversationService.getConversationHistory(eventLeadId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Conversation history retrieved successfully", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead or conversation not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error getting conversation history: ", e);
            throw new ServerErrorException("Failed to retrieve conversation history");
        }
    }
    
    /**
     * Endpoint 6: Update EventLead from Conversation
     * 
     * POST /api/v1/sales/lead-conversations/{eventLeadId}/extract-info
     * 
     * Extracts structured information from conversation and updates EventLead:
     * - Full name
     * - Email
     * - Phone
     * - Company
     * - Requirements
     * - Budget
     * - Timeline
     * 
     * This can be called:
     * - Periodically via scheduled job
     * - On-demand by supervisors
     * - After conversation milestones
     * 
     * Authorization: Admin, Head, Supervisor (only supervisors and above)
     */
    @PostMapping("/{eventLeadId}/extract-info")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> updateEventLeadFromConversation(
            @PathVariable String eventLeadId,
            HttpServletRequest httpRequest) {
        
        logger.info("Extracting information from conversation for eventLeadId: {}", eventLeadId);
        
        try {
            leadConversationService.updateEventLeadFromConversation(eventLeadId);
            
            return ResponseEntity.ok(
                responseBuilder.success("EventLead updated from conversation successfully")
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead or conversation not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating EventLead from conversation: ", e);
            throw new ServerErrorException("Failed to update EventLead from conversation");
        }
    }
    
    
    /** Endpoint 7: Generate Incremental Summary
    * 
    * POST /api/v1/sales/lead-conversations/{eventLeadId}/generate-summary
    * 
    * Generates incremental summary based on:
    * - If no previous summary exists: Summarize ALL messages
    * - If previous summary exists: Summarize only NEW messages since last summary
    * 
    * Returns structured chat data for AI summarization including:
    * - Previous summaries (if any)
    * - New messages since last summary
    * - Metadata (message count, timestamp range)
    * 
    * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
    */
    @PostMapping("/{eventLeadId}/generate-summary")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<ConversationSummaryResponse>> generateSummary(
            @PathVariable String eventLeadId,
            HttpServletRequest httpRequest) {
        
        logger.info("Generating summary for eventLeadId: {}", eventLeadId);
        
        try {
            ConversationSummaryResponse response = leadConversationService.generateIncrementalSummary(eventLeadId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Summary generated successfully", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error generating summary: ", e);
            throw new ServerErrorException("Failed to generate summary");
        }
    }
   
   /**
    * Endpoint 8: Save Generated Summary
    * 
    * POST /api/v1/sales/lead-conversations/{eventLeadId}/save-summary
    * 
    * Saves AI-generated summary to database
    * Appends to summaryHistory JSON array
    * 
    * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
    */
   @PostMapping("/{eventLeadId}/save-summary")
   @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
   public ResponseEntity<ApiResponse<LeadInteractionsDTO>> saveSummary(
           @PathVariable String eventLeadId,
           @RequestBody SaveSummaryRequest request,
           HttpServletRequest httpRequest) {
       
       logger.info("Saving summary for eventLeadId: {}", eventLeadId);
       
       try {
           LeadInteractionsDTO updated = leadConversationService.saveSummary(
               eventLeadId, 
               request.getSummary()
           );
           
           return ResponseEntity.ok(
               responseBuilder.success("Summary saved successfully", updated)
                   .withPath(httpRequest.getRequestURI())
           );
           
       } catch (ResourceNotFoundException e) {
           logger.error("EventLead not found: {}", e.getMessage());
           throw e;
       } catch (Exception e) {
           logger.error("Error saving summary: ", e);
           throw new ServerErrorException("Failed to save summary");
       }
   }

}