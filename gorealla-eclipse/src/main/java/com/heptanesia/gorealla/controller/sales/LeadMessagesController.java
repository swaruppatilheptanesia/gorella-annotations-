package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.sales.LeadMessagesDTO;
import com.heptanesia.gorealla.dto.sales.MessageSaveResponse;
import com.heptanesia.gorealla.dto.sales.SimpleSendMessageRequest;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.GPTService;
import com.heptanesia.gorealla.service.sales.LeadMessagesService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.heptanesia.gorealla.dto.sales.VoiceChatResponse;
import com.heptanesia.gorealla.service.sales.WhisperService;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sales/lead-messages")
public class LeadMessagesController {
	
	@Autowired
	private GPTService gptService;
	
    @Autowired
    private WhisperService whisperService;
    
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    
    
    private static final Logger logger = LoggerFactory.getLogger(LeadMessagesController.class);
    
    private final LeadMessagesService leadMessagesService;
    private final ApiResponseBuilder responseBuilder;
    
    public LeadMessagesController(LeadMessagesService leadMessagesService, ApiResponseBuilder responseBuilder) {
        this.leadMessagesService = leadMessagesService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CRUD OPERATIONS =====
    
    
    /**
     * AGENT 2: Simple Message Save (No AI Response)
     * 
     * POST /api/v1/sales/lead-messages/simple
     * 
     * Flow:
     * 1. Get authenticated user (senderId) from security context
     * 2. Determine team member type (User or ExternalPerson)
     * 3. Validate EventLead exists
     * 4. Get or create LeadInteraction
     * 5. Save message to database
     * 6. Update interaction message count
     * 7. Return simple acknowledgment
     * 
     * NO AI processing, NO response generation
     * 
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PostMapping("/simple")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<MessageSaveResponse>> saveSimpleMessage(
            @Valid @RequestBody SimpleSendMessageRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Received simple message save request for eventLeadId: {}", request.getEventLeadId());
        
        try {
            // Get authenticated user from security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            
            String senderId = userPrincipal.getId();
            String teamMemberType = userPrincipal.getUserType(); // "User" or "ExternalPerson"
            
            logger.info("Authenticated user - ID: {}, Type: {}", senderId, teamMemberType);
            
            // Call service to save message
            MessageSaveResponse response = leadMessagesService.saveSimpleMessage(
                request.getEventLeadId(),
                request.getMessage(),
                senderId,
                teamMemberType
            );
            
            logger.info("Simple message saved successfully. MessageId: {}", response.getMessageId());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success(response.getAcknowledgment(), response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error saving simple message: ", e);
            throw new ServerErrorException("Failed to save message");
        }
    }
    
    
    /**
     * Create lead message
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PostMapping
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadMessagesDTO>> createMessage(
            @Valid @RequestBody LeadMessagesDTO leadMessagesDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new lead message for interaction: {}", leadMessagesDTO.getInteractionId());
        
        try {
            LeadMessagesDTO createdMessage = leadMessagesService.createLeadMessage(leadMessagesDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Lead message created successfully", createdMessage)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Interaction not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating message: ", e);
            throw new ServerErrorException("Failed to create lead message");
        }
    }
    
    /**
     * Update lead message
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @PutMapping("/{recCode}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadMessagesDTO>> updateMessage(
            @PathVariable String recCode,
            @Valid @RequestBody LeadMessagesDTO leadMessagesDTO,
            HttpServletRequest request) {
        
        logger.info("Updating lead message: {}", recCode);
        
        try {
            LeadMessagesDTO updatedMessage = leadMessagesService.updateLeadMessage(recCode, leadMessagesDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Lead message updated successfully", updatedMessage)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating message: ", e);
            throw new ServerErrorException("Failed to update lead message");
        }
    }
    
    /**
     * Get message by ID
     * Authorization: All roles
     */
    @GetMapping("/{recCode}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadMessagesDTO>> getMessageById(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Fetching lead message with ID: {}", recCode);
        
        try {
            LeadMessagesDTO message = leadMessagesService.getLeadMessageById(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Lead message retrieved successfully", message)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching message: ", e);
            throw new ServerErrorException("Failed to retrieve lead message");
        }
    }
    
    /**
     * Get all messages with pagination
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Page<LeadMessagesDTO>>> getAllMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "messageTimestamp,desc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching all lead messages (page: {}, size: {})", page, size);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<LeadMessagesDTO> messages = leadMessagesService.getAllLeadMessages(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Lead messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages: ", e);
            throw new ServerErrorException("Failed to retrieve lead messages");
        }
    }
    
    /**
     * Delete message (soft delete)
     * Authorization: Admin, Head, Supervisor
     */
    @SuppressWarnings("unused")
	@DeleteMapping("/{recCode}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Deleting lead message: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            leadMessagesService.deleteLeadMessage(recCode, userId);
            return ResponseEntity.ok(
                responseBuilder.<Void>success("Lead message deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting message: ", e);
            throw new ServerErrorException("Failed to delete lead message");
        }
    }
    
    // ===== INTERACTION QUERIES =====
    
    /**
     * Get messages by interaction
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Page<LeadMessagesDTO>>> getMessagesByInteraction(
            @PathVariable String interactionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "messageTimestamp,asc") String[] sort,
            HttpServletRequest request) {
        
        logger.info("Fetching messages for interaction: {}", interactionId);
        
        try {
            Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
            
            Page<LeadMessagesDTO> messages = leadMessagesService.getMessagesByInteraction(interactionId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages by interaction: ", e);
            throw new ServerErrorException("Failed to retrieve messages by interaction");
        }
    }
    
    // ===== MESSAGE TYPE QUERIES =====
    
    /**
     * Get messages by type
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/type/{messageType}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getMessagesByType(
            @PathVariable String interactionId,
            @PathVariable String messageType,
            HttpServletRequest request) {
        
        logger.info("Fetching messages of type {} for interaction: {}", messageType, interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesByType(interactionId, messageType);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages by type: ", e);
            throw new ServerErrorException("Failed to retrieve messages by type");
        }
    }
    
    /**
     * Get text messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/text")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getTextMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching text messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getTextMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Text messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching text messages: ", e);
            throw new ServerErrorException("Failed to retrieve text messages");
        }
    }
    
    /**
     * Get audio messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/audio")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getAudioMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching audio messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getAudioMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Audio messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching audio messages: ", e);
            throw new ServerErrorException("Failed to retrieve audio messages");
        }
    }
    
    /**
     * Get image messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/images")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getImageMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching image messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getImageMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Image messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching image messages: ", e);
            throw new ServerErrorException("Failed to retrieve image messages");
        }
    }
    
    // ===== SENDER QUERIES =====
    
    /**
     * Get messages by sender type
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/sender/{senderType}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getMessagesBySenderType(
            @PathVariable String interactionId,
            @PathVariable String senderType,
            HttpServletRequest request) {
        
        logger.info("Fetching messages from sender type {} for interaction: {}", senderType, interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesBySenderType(interactionId, senderType);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages by sender type: ", e);
            throw new ServerErrorException("Failed to retrieve messages by sender type");
        }
    }
    
    /**
     * Get team member messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/team-member")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getTeamMemberMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching team member messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getTeamMemberMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Team member messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching team member messages: ", e);
            throw new ServerErrorException("Failed to retrieve team member messages");
        }
    }
    
    /**
     * Get chatbot messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/chatbot")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getChatBotMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching chatbot messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getChatBotMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Chatbot messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching chatbot messages: ", e);
            throw new ServerErrorException("Failed to retrieve chatbot messages");
        }
    }
    
    // ===== MEDIA QUERIES =====
    
    /**
     * Get messages with media
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/with-media")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getMessagesWithMedia(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching messages with media for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesWithMedia(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Messages with media retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages with media: ", e);
            throw new ServerErrorException("Failed to retrieve messages with media");
        }
    }
    
    /**
     * Get messages by media type
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/media-type/{mediaType}")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getMessagesByMediaType(
            @PathVariable String interactionId,
            @PathVariable String mediaType,
            HttpServletRequest request) {
        
        logger.info("Fetching messages with media type {} for interaction: {}", mediaType, interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesByMediaType(interactionId, mediaType);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages by media type: ", e);
            throw new ServerErrorException("Failed to retrieve messages by media type");
        }
    }
    
    // ===== TIME-BASED QUERIES =====
    
    /**
     * Get messages by time range
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/time-range")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getMessagesByTimeRange(
            @PathVariable String interactionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            HttpServletRequest request) {
        
        logger.info("Fetching messages between {} and {} for interaction: {}", startTime, endTime, interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesByTimeRange(interactionId, startTime, endTime);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages by time range: ", e);
            throw new ServerErrorException("Failed to retrieve messages by time range");
        }
    }
    
    /**
     * Get recent messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/recent")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getRecentMessages(
            @PathVariable String interactionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sinceTime,
            HttpServletRequest request) {
        
        logger.info("Fetching recent messages since {} for interaction: {}", sinceTime, interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getRecentMessages(interactionId, sinceTime);
            return ResponseEntity.ok(
                responseBuilder.success("Recent messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent messages: ", e);
            throw new ServerErrorException("Failed to retrieve recent messages");
        }
    }
    
    /**
     * Get latest message
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/latest")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadMessagesDTO>> getLatestMessage(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching latest message for interaction: {}", interactionId);
        
        try {
            Pageable pageable = PageRequest.of(0, 1);
            LeadMessagesDTO message = leadMessagesService.getLatestMessage(interactionId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Latest message retrieved successfully", message)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching latest message: ", e);
            throw new ServerErrorException("Failed to retrieve latest message");
        }
    }
    
    // ===== THREADING QUERIES =====
    
    /**
     * Get replies to a message
     * Authorization: All roles
     */
    @GetMapping("/{parentMessageId}/replies")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getReplies(
            @PathVariable String parentMessageId,
            HttpServletRequest request) {
        
        logger.info("Fetching replies for message: {}", parentMessageId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getReplies(parentMessageId);
            return ResponseEntity.ok(
                responseBuilder.success("Replies retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching replies: ", e);
            throw new ServerErrorException("Failed to retrieve replies");
        }
    }
    
    /**
     * Get message thread
     * Authorization: All roles
     */
    @GetMapping("/{messageId}/thread")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getThread(
            @PathVariable String messageId,
            HttpServletRequest request) {
        
        logger.info("Fetching thread for message: {}", messageId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getThread(messageId);
            return ResponseEntity.ok(
                responseBuilder.success("Thread retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching thread: ", e);
            throw new ServerErrorException("Failed to retrieve thread");
        }
    }
    
    // ===== EDIT/DELETE STATUS QUERIES =====
    
    /**
     * Get edited messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/edited")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getEditedMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching edited messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getEditedMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Edited messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching edited messages: ", e);
            throw new ServerErrorException("Failed to retrieve edited messages");
        }
    }
    
    /**
     * Get deleted messages
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/interaction/{interactionId}/deleted")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getDeletedMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching deleted messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getDeletedMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Deleted messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching deleted messages: ", e);
            throw new ServerErrorException("Failed to retrieve deleted messages");
        }
    }
    
    // ===== AI PROCESSING QUERIES =====
    
    /**
     * Get unprocessed messages
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/interaction/{interactionId}/unprocessed")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getUnprocessedMessages(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching unprocessed messages for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getUnprocessedMessages(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Unprocessed messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unprocessed messages: ", e);
            throw new ServerErrorException("Failed to retrieve unprocessed messages");
        }
    }
    
    /**
     * Get messages with sentiment
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/interaction/{interactionId}/with-sentiment")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getMessagesWithSentiment(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching messages with sentiment for interaction: {}", interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesWithSentiment(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Messages with sentiment retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages with sentiment: ", e);
            throw new ServerErrorException("Failed to retrieve messages with sentiment");
        }
    }
    
    /**
     * Get messages by sentiment range
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/interaction/{interactionId}/sentiment-range")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> getMessagesBySentimentRange(
            @PathVariable String interactionId,
            @RequestParam BigDecimal minSentiment,
            @RequestParam BigDecimal maxSentiment,
            HttpServletRequest request) {
        
        logger.info("Fetching messages with sentiment between {} and {} for interaction: {}", 
                    minSentiment, maxSentiment, interactionId);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.getMessagesBySentimentRange(
                interactionId, minSentiment, maxSentiment);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages by sentiment range: ", e);
            throw new ServerErrorException("Failed to retrieve messages by sentiment range");
        }
    }
    
    // ===== SEARCH OPERATIONS =====
    
    /**
     * Search messages
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/search")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<LeadMessagesDTO>>> searchMessages(
            @PathVariable String interactionId,
            @RequestParam String searchTerm,
            HttpServletRequest request) {
        
        logger.info("Searching messages for interaction {} with term: {}", interactionId, searchTerm);
        
        try {
            List<LeadMessagesDTO> messages = leadMessagesService.searchMessages(interactionId, searchTerm);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching messages: ", e);
            throw new ServerErrorException("Failed to search messages");
        }
    }
    
    // ===== UPDATE OPERATIONS =====
    
    /**
     * Edit message
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @SuppressWarnings("unused")
	@PutMapping("/{recCode}/edit")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Void>> editMessage(
            @PathVariable String recCode,
            @RequestParam String newContent,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime editedTime,
            HttpServletRequest request) {
        
        logger.info("Editing message: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            LocalDateTime editTime = editedTime != null ? editedTime : LocalDateTime.now();
            leadMessagesService.editMessage(recCode, newContent, editTime, userId);
            return ResponseEntity.ok(
                responseBuilder.<Void>success("Message edited successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error editing message: ", e);
            throw new ServerErrorException("Failed to edit message");
        }
    }
    
    /**
     * Mark message as deleted
     * Authorization: Admin, Head, Supervisor, Team, ExternalPerson
     */
    @SuppressWarnings("unused")
	@PutMapping("/{recCode}/mark-deleted")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Void>> markAsDeleted(
            @PathVariable String recCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime deletedTime,
            HttpServletRequest request) {
        
        logger.info("Marking message as deleted: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            LocalDateTime deleteTime = deletedTime != null ? deletedTime : LocalDateTime.now();
            leadMessagesService.markAsDeleted(recCode, deleteTime, userId);
            return ResponseEntity.ok(
                responseBuilder.<Void>success("Message marked as deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error marking message as deleted: ", e);
            throw new ServerErrorException("Failed to mark message as deleted");
        }
    }
    
    /**
     * Mark message as processed by AI
     * Authorization: Admin, Head, Supervisor
     */
    @SuppressWarnings("unused")
	@PutMapping("/{recCode}/mark-processed")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> markAsProcessed(
            @PathVariable String recCode,
            @RequestParam(required = false) BigDecimal sentimentScore,
            HttpServletRequest request) {
        
        logger.info("Marking message as AI processed: {}", recCode);
        
        try {
            leadMessagesService.markAsProcessed(recCode, sentimentScore);
            return ResponseEntity.ok(
                responseBuilder.<Void>success("Message marked as processed successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error marking message as processed: ", e);
            throw new ServerErrorException("Failed to mark message as processed");
        }
    }
    
    // ===== STATISTICS =====
    
    /**
     * Get message summary statistics
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/interaction/{interactionId}/statistics/summary")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getMessageSummary(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching message summary for interaction: {}", interactionId);
        
        try {
            Object[] summary = leadMessagesService.getMessageSummary(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Message summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching message summary: ", e);
            throw new ServerErrorException("Failed to retrieve message summary");
        }
    }
    
    /**
     * Get message count by type
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/interaction/{interactionId}/statistics/by-type")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCountByMessageType(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Fetching message count by type for interaction: {}", interactionId);
        
        try {
            List<Object[]> counts = leadMessagesService.getCountByMessageType(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Message counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching message count by type: ", e);
            throw new ServerErrorException("Failed to retrieve message count by type");
        }
    }
    
    /**
     * Count messages by interaction
     * Authorization: All roles
     */
    @GetMapping("/interaction/{interactionId}/count")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Long>> countMessagesByInteraction(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Counting messages for interaction: {}", interactionId);
        
        try {
            long count = leadMessagesService.countMessagesByInteraction(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Message count retrieved successfully", count)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error counting messages: ", e);
            throw new ServerErrorException("Failed to count messages");
        }
    }
    
    // ===== HELPER METHODS =====
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "SYSTEM";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "SYSTEM";
        }
    }
    
    /**
     * Send chat message and get AI response
     */
    @PostMapping("/interaction/{interactionId}/chat")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Map<String, LeadMessagesDTO>>> sendChatMessage(
            @PathVariable String interactionId,
            @Valid @RequestBody LeadMessagesDTO userMessageDTO,
            HttpServletRequest request) {
        
        logger.info("Processing chat message for interaction: {}", interactionId);
        
        try {
            // 1. Validate and store user message
            userMessageDTO.setInteractionId(interactionId);
            userMessageDTO.setMessageTimestamp(LocalDateTime.now());
            
            LeadMessagesDTO savedUserMessage = leadMessagesService.createLeadMessage(userMessageDTO);
            logger.info("User message stored with ID: {}", savedUserMessage.getRecCode());
            
            // 2. Get GPT response with conversation context
            String aiResponseContent = gptService.getChatResponse(
                interactionId, 
                userMessageDTO.getMessageContent(), 
                true  // Include conversation history
            );
            
            // 3. Analyze sentiment of user message (async in production)
            Double sentiment = gptService.analyzeSentiment(userMessageDTO.getMessageContent());
            
            // 4. Extract keywords (async in production)
            String keywords = gptService.extractKeywords(userMessageDTO.getMessageContent());
            
            // 5. Store AI response
            LeadMessagesDTO aiMessageDTO = new LeadMessagesDTO();
            aiMessageDTO.setInteractionId(interactionId);
            aiMessageDTO.setMessageType("Text");
            aiMessageDTO.setMessageContent(aiResponseContent);
            aiMessageDTO.setSenderType("ChatBot");
            aiMessageDTO.setSenderId("GPT-AI");
            aiMessageDTO.setMessageTimestamp(LocalDateTime.now());
            aiMessageDTO.setIsProcessedByAI(true);
            
            LeadMessagesDTO savedAiMessage = leadMessagesService.createLeadMessage(aiMessageDTO);
            logger.info("AI response stored with ID: {}", savedAiMessage.getRecCode());
            
            // 6. Update user message with AI analysis
            savedUserMessage.setIsProcessedByAI(true);
            savedUserMessage.setAiSentimentScore(BigDecimal.valueOf(sentiment));
            savedUserMessage.setAiExtractedKeywords(keywords);
            leadMessagesService.updateLeadMessage(savedUserMessage.getRecCode(), savedUserMessage);
            
            // 7. Return both messages
            @SuppressWarnings({ "rawtypes", "unchecked" })
			Map<String, LeadMessagesDTO> chatResponse = new HashMap();
            chatResponse.put("userMessage", savedUserMessage);
            chatResponse.put("aiResponse", savedAiMessage);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Chat messages exchanged successfully", chatResponse)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Interaction not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error processing chat message: ", e);
            throw new ServerErrorException("Failed to process chat message");
        }
    }
    
    /**
     * Get conversation summary
     */
    @GetMapping("/interaction/{interactionId}/summary")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<String>> getSummary(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Getting conversation summary for interaction: {}", interactionId);
        
        try {
            String summary = gptService.summarizeConversation(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Summary generated successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating summary: ", e);
            throw new ServerErrorException("Failed to generate summary");
        }
    }
    
    /**
     * Get GPT usage statistics
     */
    @GetMapping("/interaction/{interactionId}/gpt-usage")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGPTUsage(
            @PathVariable String interactionId,
            HttpServletRequest request) {
        
        logger.info("Getting GPT usage for interaction: {}", interactionId);
        
        try {
            Map<String, Object> stats = gptService.getUsageStatistics(interactionId);
            return ResponseEntity.ok(
                responseBuilder.success("Usage statistics retrieved successfully", stats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error getting GPT usage: ", e);
            throw new ServerErrorException("Failed to retrieve usage statistics");
        }
    }
    
// ===== VOICE NOTE ENDPOINTS =====
    
    
    private String storeAudioFile(MultipartFile file, String interactionId) throws IOException {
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
        
        // Create directory structure: uploads/voice-notes/interactionId/yyyy/MM/
        LocalDateTime now = LocalDateTime.now();
        String relativePath = String.format("voice-notes/%s/%d/%02d/", 
                interactionId, now.getYear(), now.getMonthValue());
        
        Path uploadPath = Paths.get(uploadDir, relativePath);
        Files.createDirectories(uploadPath);
        
        // Save file
        Path destinationFile = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
        
        return destinationFile.toString();
    }
    
    
    
    /**
     * Upload voice note only (without transcription)
     * Use this to just store the audio file
     * 
     * Authorization: All roles
     */
    @PostMapping("/interaction/{interactionId}/voice-note-upload")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<LeadMessagesDTO>> uploadVoiceNote(
            @PathVariable String interactionId,
            @RequestParam("audioFile") MultipartFile audioFile,
            @RequestParam("senderType") String senderType,
            @RequestParam("senderId") String senderId,
            HttpServletRequest request) {
        
        logger.info("Uploading voice note for interaction: {}", interactionId);
        
        try {
            // Validate file
            if (audioFile.isEmpty()) {
                throw new ValidationException("Audio file is required");
            }
            
            // Get file info
            String originalFilename = audioFile.getOriginalFilename();
            long fileSize = audioFile.getSize();
            String contentType = audioFile.getContentType();
            
            logger.info("Audio file: {}, size: {} bytes, type: {}", originalFilename, fileSize, contentType);
            
            // Store audio file
            String storedFilePath = storeAudioFile(audioFile, interactionId);

            
            logger.info("Audio file stored at: {}", storedFilePath);
            
            // Create message DTO
            LeadMessagesDTO messageDTO = new LeadMessagesDTO();
            messageDTO.setInteractionId(interactionId);
            messageDTO.setMessageType("Audio");
            messageDTO.setSenderType(senderType);
            messageDTO.setSenderId(senderId);
            messageDTO.setMediaType(contentType);
            messageDTO.setMediaPath(storedFilePath);
            messageDTO.setMediaSize(fileSize);
            messageDTO.setMessageTimestamp(LocalDateTime.now());
            messageDTO.setMessageContent("[Voice Note]");
            
            // Save message
            LeadMessagesDTO savedMessage = leadMessagesService.createLeadMessage(messageDTO);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Voice note uploaded successfully", savedMessage)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error uploading voice note: ", e);
            throw new ServerErrorException("Failed to upload voice note");
        }
    }
    
    /**
     * Transcribe existing voice message
     * Use this to transcribe a previously uploaded voice note
     * 
     * Authorization: All roles
     */
    @PostMapping("/{messageId}/transcribe")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> transcribeMessage(
            @PathVariable String messageId,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) String language,
            HttpServletRequest request) {
        
        logger.info("Transcribing message: {}", messageId);
        
        try {
            // Get the message
            LeadMessagesDTO message = leadMessagesService.getLeadMessageById(messageId);
            
            // Verify it's an audio message
            if (!"Audio".equals(message.getMessageType())) {
                throw new ValidationException("Message is not an audio message");
            }
            
            // Check if already transcribed
            if (message.getMessageContent() != null && 
                !message.getMessageContent().equals("[Voice Note]")) {
                logger.warn("Message already transcribed");
            }
            
            // Get file path
            String filePath = message.getMediaPath();
            if (filePath == null || filePath.isEmpty()) {
                throw new ValidationException("Audio file path not found");
            }
            
            // Transcribe audio
            Map<String, Object> transcriptionResult = whisperService.transcribeFromPath(filePath);
            
            String transcription = (String) transcriptionResult.get("transcription");
            String detectedLanguage = (String) transcriptionResult.get("language");
            
            // Update message with transcription
            message.setMessageContent(transcription);
            leadMessagesService.updateLeadMessage(messageId, message);
            
            // Prepare response
            Map<String, Object> result = new HashMap<>();
            result.put("messageId", messageId);
            result.put("transcription", transcription);
            result.put("language", detectedLanguage);
            result.put("duration", transcriptionResult.get("durationSeconds"));
            
            return ResponseEntity.ok(
                responseBuilder.success("Message transcribed successfully", result)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error transcribing message: ", e);
            throw new ServerErrorException("Failed to transcribe message");
        }
    }
    
    /**
     * Complete voice chat flow: Upload → Transcribe → Get AI Response
     * This is the main endpoint for voice chat
     * 
     * Authorization: All roles
     */
    @PostMapping("/interaction/{interactionId}/voice-chat")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<VoiceChatResponse>> sendVoiceChat(
            @PathVariable String interactionId,
            @RequestParam("audioFile") MultipartFile audioFile,
            @RequestParam("senderType") String senderType,
            @RequestParam("senderId") String senderId,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) String language,
            @RequestParam(required = false, defaultValue = "false") Boolean transcribeOnly,
            HttpServletRequest request) {
        
        logger.info("Processing voice chat for interaction: {}", interactionId);
        
        try {
            VoiceChatResponse response = new VoiceChatResponse(true);
            
            // Step 1: Validate file
            if (audioFile.isEmpty()) {
                throw new ValidationException("Audio file is required");
            }
            
            String originalFilename = audioFile.getOriginalFilename();
            long fileSize = audioFile.getSize();
            String contentType = audioFile.getContentType();
            
            logger.info("Processing audio: {}, size: {} bytes", originalFilename, fileSize);
            
            // Step 2: Store audio file
            String storedFilePath = storeAudioFile(audioFile, interactionId);

            
            logger.info("Audio stored at: {}", storedFilePath);
            
            // Step 3: Transcribe audio
            Map<String, Object> transcriptionResult = whisperService.transcribeAudio(
                audioFile, 
                model, 
                language
            );
            
            String transcription = (String) transcriptionResult.get("transcription");
            String detectedLanguage = (String) transcriptionResult.get("language");
            Double duration = (Double) transcriptionResult.get("durationSeconds");
            
            logger.info("Transcription completed: {} (language: {})", 
                       transcription.substring(0, Math.min(50, transcription.length())), 
                       detectedLanguage);
            
            response.setTranscription(transcription);
            response.setDetectedLanguage(detectedLanguage);
            response.setTranscriptionDuration(duration);
            
            // Step 4: Create voice message with transcription
            LeadMessagesDTO voiceMessageDTO = new LeadMessagesDTO();
            voiceMessageDTO.setInteractionId(interactionId);
            voiceMessageDTO.setMessageType("Audio");
            voiceMessageDTO.setMessageContent(transcription); // Store transcription
            voiceMessageDTO.setSenderType(senderType);
            voiceMessageDTO.setSenderId(senderId);
            voiceMessageDTO.setMediaType(contentType);
            voiceMessageDTO.setMediaPath(storedFilePath);
            voiceMessageDTO.setMediaSize(fileSize);
            voiceMessageDTO.setMessageTimestamp(LocalDateTime.now());
            
            LeadMessagesDTO savedVoiceMessage = leadMessagesService.createLeadMessage(voiceMessageDTO);
            response.setVoiceMessage(savedVoiceMessage);
            
            logger.info("Voice message saved with ID: {}", savedVoiceMessage.getRecCode());
            
            // Step 5: Get AI response (unless transcribeOnly is true)
            if (!transcribeOnly) {
                logger.info("Getting AI response for transcription");
                
                String aiResponseContent = gptService.getChatResponse(
                    interactionId, 
                    transcription, 
                    true // Include conversation history
                );
                
                // Analyze sentiment
                Double sentiment = gptService.analyzeSentiment(transcription);
                
                // Extract keywords
                String keywords = gptService.extractKeywords(transcription);
                
                // Update voice message with AI analysis
                savedVoiceMessage.setIsProcessedByAI(true);
                savedVoiceMessage.setAiSentimentScore(BigDecimal.valueOf(sentiment));
                savedVoiceMessage.setAiExtractedKeywords(keywords);
                leadMessagesService.updateLeadMessage(savedVoiceMessage.getRecCode(), savedVoiceMessage);
                
                // Store AI response
                LeadMessagesDTO aiMessageDTO = new LeadMessagesDTO();
                aiMessageDTO.setInteractionId(interactionId);
                aiMessageDTO.setMessageType("Text");
                aiMessageDTO.setMessageContent(aiResponseContent);
                aiMessageDTO.setSenderType("ChatBot");
                aiMessageDTO.setSenderId("GPT-AI");
                aiMessageDTO.setMessageTimestamp(LocalDateTime.now());
                aiMessageDTO.setIsProcessedByAI(true);
                
                LeadMessagesDTO savedAiMessage = leadMessagesService.createLeadMessage(aiMessageDTO);
                response.setAiResponse(savedAiMessage);
                
                logger.info("AI response saved with ID: {}", savedAiMessage.getRecCode());
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Voice chat processed successfully", response)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error processing voice chat: ", e);
            throw new ServerErrorException("Failed to process voice chat: " + e.getMessage());
        }
    }
    
    /**
     * Check Whisper service health
     * 
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/whisper/health")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkWhisperHealth(
            HttpServletRequest request) {
        
        logger.info("Checking Whisper service health");
        
        try {
            boolean isAvailable = whisperService.isServiceAvailable();
            
            Map<String, Object> health = new HashMap<>();
            health.put("available", isAvailable);
            health.put("status", isAvailable ? "healthy" : "unavailable");
            health.put("timestamp", LocalDateTime.now());
            
            if (isAvailable) {
                Map<String, Object> models = whisperService.getAvailableModels();
                health.put("models", models);
            }
            
            return ResponseEntity.ok(
                responseBuilder.success("Whisper service health check completed", health)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error checking Whisper health: ", e);
            throw new ServerErrorException("Failed to check Whisper service health");
        }
    }
    
    @PostMapping("/batch")
    // @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<com.heptanesia.gorealla.dto.sales.BatchMessageResponse>> createMessagesInBatch(
            @Valid @RequestBody com.heptanesia.gorealla.dto.sales.BatchMessageRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Saving {} messages in batch for eventLeadId: {}", 
                   request.getMessages() != null ? request.getMessages().size() : 0, 
                   request.getEventLeadId());
        
        try {
        	Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            
            
            String teamMemberType = userPrincipal.getUserType(); // "User" or "ExternalPerson"
            List<String> savedMessageIds = leadMessagesService.createMessagesInBatch(
                request.getEventLeadId(), 
                request.getMessages(),
                teamMemberType
            );
            
            // Get interaction ID for response (fetch from first saved message if needed)
            String interactionId = null;
            if (!savedMessageIds.isEmpty()) {
                LeadMessagesDTO firstMessage = leadMessagesService.getLeadMessageById(savedMessageIds.get(0));
                interactionId = firstMessage.getInteractionId();
            }
            
            com.heptanesia.gorealla.dto.sales.BatchMessageResponse response = 
                new com.heptanesia.gorealla.dto.sales.BatchMessageResponse(
                    request.getEventLeadId(),
                    interactionId,
                    savedMessageIds.size(),
                    savedMessageIds,
                    "Messages saved successfully in batch"
                );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Batch messages saved successfully", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("EventLead or Interaction not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error saving messages in batch: ", e);
            throw new ServerErrorException("Failed to save messages in batch: " + e.getMessage());
        }
    }
}