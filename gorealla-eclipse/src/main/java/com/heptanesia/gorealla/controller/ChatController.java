package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.chat.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.ChatService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chats")
public class ChatController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    
    private final ChatService chatService;
    private final ApiResponseBuilder responseBuilder;
    
    public ChatController(ChatService chatService, ApiResponseBuilder responseBuilder) {
        this.chatService = chatService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== Chat Management =====
    
    /**
     * Create chat
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChatDTO>> createChat(
            @Valid @RequestBody ChatDTO chatDTO,
            HttpServletRequest request) {
        
        logger.info("Creating chat: {}", chatDTO.getChatTitle());
        
        try {
            ChatDTO createdChat = chatService.createChat(chatDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Chat created successfully", createdChat)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate chat: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating chat: ", e);
            throw new ServerErrorException("Failed to create chat");
        }
    }
    
    /**
     * Get chat by ID
     */
    @GetMapping("/{chatId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChatDTO>> getChatById(
            @PathVariable String chatId,
            HttpServletRequest request) {
        
        logger.info("Fetching chat: {}", chatId);
        
        try {
            ChatDTO chat = chatService.getChatById(chatId);
            return ResponseEntity.ok(
                responseBuilder.success("Chat retrieved successfully", chat)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Chat not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching chat: ", e);
            throw new ServerErrorException("Failed to fetch chat");
        }
    }
    
    /**
     * Update chat
     */
    @PutMapping("/{chatId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<ChatDTO>> updateChat(
            @PathVariable String chatId,
            @Valid @RequestBody ChatDTO chatDTO,
            HttpServletRequest request) {
        
        logger.info("Updating chat: {}", chatId);
        
        try {
            ChatDTO updatedChat = chatService.updateChat(chatId, chatDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Chat updated successfully", updatedChat)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Chat not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating chat: ", e);
            throw new ServerErrorException("Failed to update chat");
        }
    }
    
    /**
     * Delete chat
     */
    @DeleteMapping("/{chatId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteChat(
            @PathVariable String chatId,
            HttpServletRequest request) {
        
        logger.info("Deleting chat: {}", chatId);
        
        try {
            chatService.deleteChat(chatId);
            return ResponseEntity.ok(
                responseBuilder.success("Chat deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Chat not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting chat: ", e);
            throw new ServerErrorException("Failed to delete chat");
        }
    }
    
    // ===== Chat Queries =====
    
    /**
     * Get node chats
     */
    @GetMapping("/nodes/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ChatDTO>>> getNodeChats(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching chats for node: {}", nodeId);
        
        try {
            List<ChatDTO> chats = chatService.getNodeChats(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node chats retrieved successfully", chats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node chats: ", e);
            throw new ServerErrorException("Failed to fetch chats");
        }
    }
    
    /**
     * Get project chats
     */
    @GetMapping("/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ChatDTO>>> getProjectChats(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching chats for project: {}", projectId);
        
        try {
            List<ChatDTO> chats = chatService.getProjectChats(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Project chats retrieved successfully", chats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project chats: ", e);
            throw new ServerErrorException("Failed to fetch chats");
        }
    }
    
    /**
     * Get chats by type
     */
    @GetMapping("/type/{chatType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ChatDTO>>> getChatsByType(
            @PathVariable String chatType,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching chats of type: {}", chatType);
        
        try {
            Page<ChatDTO> chats = chatService.getChatsByType(chatType, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Chats retrieved successfully", chats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching chats by type: ", e);
            throw new ServerErrorException("Failed to fetch chats");
        }
    }
    
    /**
     * Get user chats
     */
    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<Page<ChatDTO>>> getUserChats(
            @PathVariable String userId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching chats for user: {}", userId);
        
        try {
            Page<ChatDTO> chats = chatService.getUserChats(userId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("User chats retrieved successfully", chats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user chats: ", e);
            throw new ServerErrorException("Failed to fetch chats");
        }
    }
    
    /**
     * Search chats
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ChatDTO>>> searchChats(
            @RequestParam String searchTerm,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching chats with term: {}", searchTerm);
        
        try {
            Page<ChatDTO> chats = chatService.searchChats(searchTerm, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", chats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching chats: ", e);
            throw new ServerErrorException("Failed to search chats");
        }
    }
    
    /**
     * Get chats with recent activity
     */
    @GetMapping("/recent-activity")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ChatDTO>>> getChatsWithRecentActivity(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching {} chats with recent activity", limit);
        
        try {
            List<ChatDTO> chats = chatService.getChatsWithRecentActivity(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Recent chats retrieved successfully", chats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent chats: ", e);
            throw new ServerErrorException("Failed to fetch chats");
        }
    }
    
    // ===== Message Management =====
    
    /**
     * Send message
     */
    @PostMapping("/{chatId}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChatMessageDTO>> sendMessage(
            @PathVariable String chatId,
            @Valid @RequestBody ChatMessageDTO messageDTO,
            HttpServletRequest request) {
        
        logger.info("Sending message to chat: {}", chatId);
        
        try {
            ChatMessageDTO sentMessage = chatService.sendMessage(chatId, messageDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Message sent successfully", sentMessage)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Chat not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending message: ", e);
            throw new ServerErrorException("Failed to send message");
        }
    }
    
    /**
     * Update message
     */
    @PutMapping("/messages/{messageId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChatMessageDTO>> updateMessage(
            @PathVariable String messageId,
            @RequestParam String newContent,
            HttpServletRequest request) {
        
        logger.info("Updating message: {}", messageId);
        
        try {
            ChatMessageDTO updatedMessage = chatService.updateMessage(messageId, newContent);
            return ResponseEntity.ok(
                responseBuilder.success("Message updated successfully", updatedMessage)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating message: ", e);
            throw new ServerErrorException("Failed to update message");
        }
    }
    
    /**
     * Delete message
     */
    @DeleteMapping("/messages/{messageId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(
            @PathVariable String messageId,
            HttpServletRequest request) {
        
        logger.info("Deleting message: {}", messageId);
        
        try {
            chatService.deleteMessage(messageId);
            return ResponseEntity.ok(
                responseBuilder.success("Message deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting message: ", e);
            throw new ServerErrorException("Failed to delete message");
        }
    }
    
    /**
     * Mark message as deleted
     */
    @PostMapping("/messages/{messageId}/mark-deleted")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> markMessageAsDeleted(
            @PathVariable String messageId,
            HttpServletRequest request) {
        
        logger.info("Marking message as deleted: {}", messageId);
        
        try {
            chatService.markMessageAsDeleted(messageId);
            return ResponseEntity.ok(
                responseBuilder.success("Message marked as deleted")
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error marking message as deleted: ", e);
            throw new ServerErrorException("Failed to mark message as deleted");
        }
    }
    
    /**
     * Get message by ID
     */
    @GetMapping("/messages/{messageId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChatMessageDTO>> getMessageById(
            @PathVariable String messageId,
            HttpServletRequest request) {
        
        logger.info("Fetching message: {}", messageId);
        
        try {
            ChatMessageDTO message = chatService.getMessageById(messageId);
            return ResponseEntity.ok(
                responseBuilder.success("Message retrieved successfully", message)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching message: ", e);
            throw new ServerErrorException("Failed to fetch message");
        }
    }
    
    // ===== Message Queries =====
    
    /**
     * Get chat messages
     */
    @GetMapping("/{chatId}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ChatMessageDTO>>> getChatMessages(
            @PathVariable String chatId,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching messages for chat: {}", chatId);
        
        try {
            Page<ChatMessageDTO> messages = chatService.getChatMessages(chatId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages: ", e);
            throw new ServerErrorException("Failed to fetch messages");
        }
    }
    
    /**
     * Get undeleted messages
     */
    @GetMapping("/{chatId}/messages/undeleted")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ChatMessageDTO>>> getUndeletedMessages(
            @PathVariable String chatId,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching undeleted messages for chat: {}", chatId);
        
        try {
            Page<ChatMessageDTO> messages = chatService.getUndeletedMessages(chatId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Undeleted messages retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching undeleted messages: ", e);
            throw new ServerErrorException("Failed to fetch messages");
        }
    }
    
    /**
     * Get thread replies
     */
    @GetMapping("/messages/{parentMessageId}/replies")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ChatMessageDTO>>> getThreadReplies(
            @PathVariable String parentMessageId,
            HttpServletRequest request) {
        
        logger.info("Fetching replies for message: {}", parentMessageId);
        
        try {
            List<ChatMessageDTO> replies = chatService.getThreadReplies(parentMessageId);
            return ResponseEntity.ok(
                responseBuilder.success("Thread replies retrieved successfully", replies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching thread replies: ", e);
            throw new ServerErrorException("Failed to fetch replies");
        }
    }
    
    /**
     * Add reply to message
     */
    @PostMapping("/messages/{parentMessageId}/reply")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> addReplyToMessage(
            @PathVariable String parentMessageId,
            @Valid @RequestBody ChatMessageDTO replyDTO,
            HttpServletRequest request) {
        
        logger.info("Adding reply to message: {}", parentMessageId);
        
        try {
            chatService.addReplyToMessage(parentMessageId, replyDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Reply added successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Parent message not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error adding reply: ", e);
            throw new ServerErrorException("Failed to add reply");
        }
    }
    
    /**
     * Search messages in chat
     */
    @GetMapping("/{chatId}/messages/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ChatMessageDTO>>> searchMessages(
            @PathVariable String chatId,
            @RequestParam String searchTerm,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching messages in chat {} with term: {}", chatId, searchTerm);
        
        try {
            Page<ChatMessageDTO> messages = chatService.searchMessages(chatId, searchTerm, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching messages: ", e);
            throw new ServerErrorException("Failed to search messages");
        }
    }
    
    /**
     * Get messages with attachments
     */
    @GetMapping("/{chatId}/messages/with-attachments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ChatMessageDTO>>> getMessagesWithAttachments(
            @PathVariable String chatId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching messages with attachments for chat: {}", chatId);
        
        try {
            Page<ChatMessageDTO> messages = chatService.getMessagesWithAttachments(chatId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Messages with attachments retrieved successfully", messages)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching messages with attachments: ", e);
            throw new ServerErrorException("Failed to fetch messages");
        }
    }
    
    // ===== Chat Participants =====
    
    /**
     * Get chat participants
     */
    @GetMapping("/{chatId}/participants")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getChatParticipants(
            @PathVariable String chatId,
            HttpServletRequest request) {
        
        logger.info("Fetching participants for chat: {}", chatId);
        
        try {
            List<String> participants = chatService.getChatParticipants(chatId);
            return ResponseEntity.ok(
                responseBuilder.success("Chat participants retrieved successfully", participants)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching participants: ", e);
            throw new ServerErrorException("Failed to fetch participants");
        }
    }
    
    /**
     * Add participant to chat
     */
    @PostMapping("/{chatId}/participants")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> addParticipantToChat(
            @PathVariable String chatId,
            @RequestParam String userId,
            HttpServletRequest request) {
        
        logger.info("Adding participant {} to chat: {}", userId, chatId);
        
        try {
            chatService.addParticipantToChat(chatId, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Participant added successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error adding participant: ", e);
            throw new ServerErrorException("Failed to add participant");
        }
    }
    
    /**
     * Remove participant from chat
     */
    @DeleteMapping("/{chatId}/participants/{userId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> removeParticipantFromChat(
            @PathVariable String chatId,
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Removing participant {} from chat: {}", userId, chatId);
        
        try {
            chatService.removeParticipantFromChat(chatId, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Participant removed successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error removing participant: ", e);
            throw new ServerErrorException("Failed to remove participant");
        }
    }
    
    // ===== Chat Statistics =====
    
    /**
     * Get chat statistics
     */
    @GetMapping("/{chatId}/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getChatStatistics(
            @PathVariable String chatId,
            HttpServletRequest request) {
        
        logger.info("Fetching statistics for chat: {}", chatId);
        
        try {
            Map<String, Object> statistics = chatService.getChatStatistics(chatId);
            return ResponseEntity.ok(
                responseBuilder.success("Chat statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching chat statistics: ", e);
            throw new ServerErrorException("Failed to fetch statistics");
        }
    }
    
    /**
     * Get message count
     */
    @GetMapping("/{chatId}/message-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> getMessageCount(
            @PathVariable String chatId,
            HttpServletRequest request) {
        
        logger.info("Fetching message count for chat: {}", chatId);
        
        try {
            long count = chatService.getMessageCount(chatId);
            return ResponseEntity.ok(
                responseBuilder.success("Message count retrieved successfully", count)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching message count: ", e);
            throw new ServerErrorException("Failed to fetch count");
        }
    }
    
    /**
     * Get latest message
     */
    @GetMapping("/{chatId}/latest-message")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChatMessageDTO>> getLatestMessage(
            @PathVariable String chatId,
            HttpServletRequest request) {
        
        logger.info("Fetching latest message for chat: {}", chatId);
        
        try {
            ChatMessageDTO latestMessage = chatService.getLatestMessage(chatId);
            return ResponseEntity.ok(
                responseBuilder.success("Latest message retrieved successfully", latestMessage)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching latest message: ", e);
            throw new ServerErrorException("Failed to fetch message");
        }
    }
    
    /**
     * Get message count by type
     */
    @GetMapping("/{chatId}/message-count-by-type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getMessageCountByType(
            @PathVariable String chatId,
            HttpServletRequest request) {
        
        logger.info("Fetching message count by type for chat: {}", chatId);
        
        try {
            Map<String, Long> countByType = chatService.getMessageCountByType(chatId);
            return ResponseEntity.ok(
                responseBuilder.success("Message count by type retrieved successfully", countByType)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching message count by type: ", e);
            throw new ServerErrorException("Failed to fetch count");
        }
    }
    
    // ===== Real-time Support =====
    
    /**
     * Mark chat as read
     */
    @PostMapping("/{chatId}/mark-read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> markChatAsRead(
            @PathVariable String chatId,
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("User {} marking chat {} as read", userId, chatId);
        
        try {
            chatService.markChatAsRead(chatId, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Chat marked as read")
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error marking chat as read: ", e);
            throw new ServerErrorException("Failed to mark as read");
        }
    }
    
    /**
     * Get unread message count
     */
    @GetMapping("/{chatId}/unread-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Integer>> getUnreadMessageCount(
            @PathVariable String chatId,
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Fetching unread count for user {} in chat {}", userId, chatId);
        
        try {
            int unreadCount = chatService.getUnreadMessageCount(chatId, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Unread count retrieved successfully", unreadCount)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unread count: ", e);
            throw new ServerErrorException("Failed to fetch unread count");
        }
    }
    
    /**
     * Get unread chats
     */
    @GetMapping("/unread")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ChatDTO>>> getUnreadChats(
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Fetching unread chats for user: {}", userId);
        
        try {
            List<ChatDTO> unreadChats = chatService.getUnreadChats(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Unread chats retrieved successfully", unreadChats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unread chats: ", e);
            throw new ServerErrorException("Failed to fetch unread chats");
        }
    }
    
    // ===== Chat Summary =====
    
    /**
     * Get user chat summary
     */
    @GetMapping("/users/{userId}/summary")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserChatSummary(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching chat summary for user: {}", userId);
        
        try {
            Map<String, Object> summary = chatService.getUserChatSummary(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User chat summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user chat summary: ", e);
            throw new ServerErrorException("Failed to fetch summary");
        }
    }
    
    /**
     * Get active chats for project
     */
    @GetMapping("/projects/{projectId}/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ChatDTO>>> getActiveChatsForProject(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching active chats for project: {}", projectId);
        
        try {
            List<ChatDTO> activeChats = chatService.getActiveChatsForProject(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Active chats retrieved successfully", activeChats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching active chats: ", e);
            throw new ServerErrorException("Failed to fetch active chats");
        }
    }
    
    /**
     * Get chat activity report
     */
    @GetMapping("/projects/{projectId}/activity-report")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getChatActivityReport(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "30") int days,
            HttpServletRequest request) {
        
        logger.info("Fetching chat activity report for project {} for {} days", projectId, days);
        
        try {
            Map<String, Object> report = chatService.getChatActivityReport(projectId, days);
            return ResponseEntity.ok(
                responseBuilder.success("Chat activity report retrieved successfully", report)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching activity report: ", e);
            throw new ServerErrorException("Failed to fetch report");
        }
    }
}