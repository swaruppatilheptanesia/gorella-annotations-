package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.chat.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.service.ChatService;
import com.heptanesia.gorealla.util.AppConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatServiceImpl implements ChatService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatServiceImpl.class);
    private static final Pattern MENTION_PATTERN = Pattern.compile("@([a-zA-Z0-9_]+)");
    
    @Autowired
    private ChatsRepository chatsRepository;
    
    @Autowired
    private ChatMessagesRepository chatMessagesRepository;
    
    @Autowired
    private MentionedUsersRepository mentionedUsersRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // Chat Management
    @Override
    public ChatDTO createChat(ChatDTO chatDTO) {
        logger.info("Creating new chat: {}", chatDTO.getChatTitle());
        
        Chats chat = new Chats();
        mapChatDtoToEntity(chatDTO, chat);
        
        // Set node if provided
        if (chatDTO.getNodeId() != null) {
            TreeNodes node = projectNodesRepository.findById(chatDTO.getNodeId())
                    .filter(TreeNodes::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", chatDTO.getNodeId()));
            chat.setNode(node);
        }
        
        // Set project if provided
        if (chatDTO.getProjectId() != null) {
            TreeNodes project = projectNodesRepository.findById(chatDTO.getProjectId())
                    .filter(pn -> pn.getActiveFlag() && pn.getIsRootNode())
                    .orElseThrow(() -> new ResourceNotFoundException("Project", chatDTO.getProjectId()));
            chat.setProject(project);
        }
        
        // Set creator
        String currentUserId = getCurrentUserId();
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserId));
        chat.setCreatedBy(creator);
        
        Chats savedChat = chatsRepository.save(chat);
        return mapChatEntityToDto(savedChat);
    }
    
    @Override
    public ChatDTO updateChat(String chatId, ChatDTO chatDTO) {
        logger.info("Updating chat: {}", chatId);
        
        Chats chat = getChatEntityById(chatId);
        
        // Only creator or admin can update chat
        if (!isUserAuthorizedToUpdateChat(chat)) {
            throw new BusinessException("You are not authorized to update this chat");
        }
        
        mapChatDtoToEntity(chatDTO, chat);
        Chats updatedChat = chatsRepository.save(chat);
        return mapChatEntityToDto(updatedChat);
    }
    
    @Override
    public ChatDTO getChatById(String chatId) {
        Chats chat = getChatEntityById(chatId);
        ChatDTO dto = mapChatEntityToDto(chat);
        
        // Add statistics
        dto.setMessageCount((int) chatsRepository.countMessagesInChat(chatId));
        
        // Get last message
        List<ChatMessages> lastMessage = chatMessagesRepository
                .findLatestMessage(chatId, PageRequest.of(0, 1));
        if (!lastMessage.isEmpty()) {
            dto.setLastMessage(mapMessageEntityToDto(lastMessage.get(0)));
            dto.setLastMessageDate(lastMessage.get(0).getInsertDate());
        }
        
        return dto;
    }
    
    @Override
    public void deleteChat(String chatId) {
        logger.info("Deleting chat: {}", chatId);
        
        Chats chat = getChatEntityById(chatId);
        
        // Only creator or admin can delete chat
        if (!isUserAuthorizedToUpdateChat(chat)) {
            throw new BusinessException("You are not authorized to delete this chat");
        }
        
        chat.setActiveFlag(false);
        chatsRepository.save(chat);
    }
    
    // Chat Queries
    @Override
    public List<ChatDTO> getNodeChats(String nodeId) {
        return chatsRepository.findByNodeRecCodeAndActiveFlag(nodeId, true)
                .stream()
                .map(this::mapChatEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ChatDTO> getProjectChats(String projectId) {
        return chatsRepository.findByProjectRecCodeAndActiveFlag(projectId, true)
                .stream()
                .map(this::mapChatEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ChatDTO> getChatsByType(String chatType, Pageable pageable) {
        return chatsRepository.findByChatTypeAndActiveFlag(chatType, true, pageable)
                .map(this::mapChatEntityToDto);
    }
    
    @Override
    public Page<ChatDTO> getUserChats(String userId, Pageable pageable) {
        return chatsRepository.findChatsForUser(userId, true, pageable)
                .map(this::mapChatEntityToDto);
    }
    
    @Override
    public Page<ChatDTO> searchChats(String searchTerm, Pageable pageable) {
        return chatsRepository.searchChats(searchTerm, true, pageable)
                .map(this::mapChatEntityToDto);
    }
    
    @Override
    public List<ChatDTO> getChatsWithRecentActivity(int limit) {
        return chatsRepository.findChatsWithRecentActivity(LocalDateTime.now().minusDays(7), PageRequest.of(0, limit))
                .stream()
                .map(this::mapChatEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Message Management
    @Override
    public ChatMessageDTO sendMessage(String chatId, ChatMessageDTO messageDTO) {
        logger.info("Sending message to chat: {}", chatId);
        
        Chats chat = getChatEntityById(chatId);
        
        ChatMessages message = new ChatMessages();
        message.setChat(chat);
        message.setMessageContent(messageDTO.getMessageContent());
        message.setMessageType(messageDTO.getMessageType() != null ? 
                messageDTO.getMessageType() : "Text");
        message.setAttachmentCount(messageDTO.getAttachmentCount() != null ? 
                messageDTO.getAttachmentCount() : 0);
        
        // Handle metadata
        if (messageDTO.getMessageMetadata() != null) {
            message.setMessageMetadata(convertMapToJson(messageDTO.getMessageMetadata()));
        }
        
        // Handle parent message for threads
        if (messageDTO.getParentMessageId() != null) {
            ChatMessages parentMessage = getMessageEntityById(messageDTO.getParentMessageId());
            message.setParentMessage(parentMessage);
        }
        
        ChatMessages savedMessage = chatMessagesRepository.save(message);
        
        // Process mentions
        processMentionsInMessage(savedMessage.getRecCode(), savedMessage.getMessageContent());
        
        // Update chat's last update time
        chat.setUpdateDate(LocalDateTime.now());
        chatsRepository.save(chat);
        
        return mapMessageEntityToDto(savedMessage);
    }
    
    @Override
    public ChatMessageDTO updateMessage(String messageId, String newContent) {
        logger.info("Updating message: {}", messageId);
        
        ChatMessages message = getMessageEntityById(messageId);
        
        // Only message sender can update
        if (!isUserAuthorizedToUpdateMessage(message)) {
            throw new BusinessException("You are not authorized to update this message");
        }
        
        chatMessagesRepository.updateMessage(messageId, newContent, LocalDateTime.now());
        
        // Re-process mentions
        processMentionsInMessage(messageId, newContent);
        
        message.setMessageContent(newContent);
        message.setIsEdited(true);
        message.setEditedDate(LocalDateTime.now());
        
        return mapMessageEntityToDto(message);
    }
    
    @Override
    public void deleteMessage(String messageId) {
        logger.info("Deleting message: {}", messageId);
        
        ChatMessages message = getMessageEntityById(messageId);
        
        // Only message sender or admin can delete
        if (!isUserAuthorizedToUpdateMessage(message)) {
            throw new BusinessException("You are not authorized to delete this message");
        }
        
        markMessageAsDeleted(messageId);
    }
    
    @Override
    public ChatMessageDTO getMessageById(String messageId) {
        ChatMessages message = getMessageEntityById(messageId);
        return mapMessageEntityToDto(message);
    }
    
    // Message Queries
    @Override
    public Page<ChatMessageDTO> getChatMessages(String chatId, Pageable pageable) {
        return chatMessagesRepository
                .findByChatRecCodeAndActiveFlagOrderByInsertDateDesc(chatId, true, pageable)
                .map(this::mapMessageEntityToDto);
    }
    
    @Override
    public Page<ChatMessageDTO> getUndeletedMessages(String chatId, Pageable pageable) {
        return chatMessagesRepository
                .findUndeletedMessages(chatId, true, pageable)
                .map(this::mapMessageEntityToDto);
    }
    
    @Override
    public List<ChatMessageDTO> getThreadReplies(String parentMessageId) {
        return chatMessagesRepository
                .findByParentMessageRecCodeAndActiveFlagOrderByInsertDateAsc(parentMessageId, true)
                .stream()
                .map(this::mapMessageEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ChatMessageDTO> searchMessages(String chatId, String searchTerm, Pageable pageable) {
        return chatMessagesRepository
                .searchMessages(chatId, searchTerm, true, pageable)
                .map(this::mapMessageEntityToDto);
    }
    
    @Override
    public Page<ChatMessageDTO> getMessagesWithAttachments(String chatId, Pageable pageable) {
        return chatMessagesRepository
                .findMessagesWithAttachments(chatId, true, pageable)
                .map(this::mapMessageEntityToDto);
    }
    
    // Message Actions
    @Override
    public void markMessageAsDeleted(String messageId) {
        chatMessagesRepository.markAsDeleted(messageId, LocalDateTime.now());
    }
    
    @Override
    public void addReplyToMessage(String parentMessageId, ChatMessageDTO replyDTO) {
        ChatMessages parentMessage = getMessageEntityById(parentMessageId);
        replyDTO.setParentMessageId(parentMessageId);
        sendMessage(parentMessage.getChat().getRecCode(), replyDTO);
    }
    
    // Chat Participants
    @Override
    public List<String> getChatParticipants(String chatId) {
        // Get unique participants from messages
        Page<ChatMessages> messages = chatMessagesRepository
                .findByChatRecCodeAndActiveFlagOrderByInsertDateDesc(chatId, true, 
                        PageRequest.of(0, 1000));
        
        Set<String> participants = new HashSet<>();
        for (ChatMessages message : messages) {
            participants.add(message.getInsertUser());
        }
        
        return new ArrayList<>(participants);
    }
    
    @Override
    public void addParticipantToChat(String chatId, String userId) {
        // This would typically be implemented with a separate participants table
        // For now, we'll add a system message
        ChatMessageDTO systemMessage = new ChatMessageDTO();
        systemMessage.setMessageContent("User joined the chat");
        systemMessage.setMessageType("System");
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("userId", userId);
        metadata.put("action", "joined");
        systemMessage.setMessageMetadata(metadata);
        
        sendMessage(chatId, systemMessage);
    }
    
    @Override
    public void removeParticipantFromChat(String chatId, String userId) {
        // Similar to addParticipant, add a system message
        ChatMessageDTO systemMessage = new ChatMessageDTO();
        systemMessage.setMessageContent("User left the chat");
        systemMessage.setMessageType("System");
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("userId", userId);
        metadata.put("action", "left");
        systemMessage.setMessageMetadata(metadata);
        
        sendMessage(chatId, systemMessage);
    }
    
    // Chat Statistics
    @Override
    public Map<String, Object> getChatStatistics(String chatId) {
        Map<String, Object> stats = new HashMap<>();
        
        Chats chat = getChatEntityById(chatId);
        stats.put("chatId", chatId);
        stats.put("chatTitle", chat.getChatTitle());
        stats.put("createdDate", chat.getInsertDate());
        
        // Message count
        long messageCount = chatsRepository.countMessagesInChat(chatId);
        stats.put("totalMessages", messageCount);
        
        // Participants
        List<String> participants = getChatParticipants(chatId);
        stats.put("participantCount", participants.size());
        stats.put("participants", participants);
        
        // Message types breakdown
        stats.put("messagesByType", getMessageCountByType(chatId));
        
        // Activity metrics
        if (messageCount > 0) {
            ChatMessageDTO latestMessage = getLatestMessage(chatId);
            stats.put("lastActivity", latestMessage.getInsertDate());
            stats.put("isActive", ChronoUnit.DAYS.between(
                    latestMessage.getInsertDate(), LocalDateTime.now()) < 7);
        }
        
        return stats;
    }
    
    @Override
    public long getMessageCount(String chatId) {
        return chatsRepository.countMessagesInChat(chatId);
    }
    
    @Override
    public ChatMessageDTO getLatestMessage(String chatId) {
        List<ChatMessages> messages = chatMessagesRepository
                .findLatestMessage(chatId, PageRequest.of(0, 1));
        
        if (messages.isEmpty()) {
            return null;
        }
        
        return mapMessageEntityToDto(messages.get(0));
    }
    
    @Override
    public Map<String, Long> getMessageCountByType(String chatId) {
        List<ChatMessages> messages = chatMessagesRepository
                .findByChatRecCodeAndActiveFlagOrderByInsertDateDesc(chatId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        return messages.stream()
                .collect(Collectors.groupingBy(ChatMessages::getMessageType, 
                        Collectors.counting()));
    }
    
    // Mention Processing
    @Override
    public void processMentionsInMessage(String messageId, String messageContent) {
        logger.debug("Processing mentions in message: {}", messageId);
        
        ChatMessages message = getMessageEntityById(messageId);
        List<String> mentionedUsernames = extractMentions(messageContent);
        
        // Remove existing mentions for this message
        List<MentionedUsers> existingMentions = mentionedUsersRepository
                .findByChatMessageRecCodeAndActiveFlag(messageId, true);
        for (MentionedUsers mention : existingMentions) {
            mention.setActiveFlag(false);
            mentionedUsersRepository.save(mention);
        }
        
        // Add new mentions
        for (String username : mentionedUsernames) {
            Optional<User> mentionedUser = userRepository
                    .findByShortNameAndActiveFlag(username, true);
            
            if (mentionedUser.isPresent()) {
                MentionedUsers mention = new MentionedUsers();
                mention.setMentionType(AppConstants.MENTION_TYPE_CHAT);
                mention.setChatMessage(message);
                mention.setMentionedUser(mentionedUser.get());
                mention.setMentionContext(messageContent);
                
                // Find position of mention in text
                int position = messageContent.indexOf("@" + username);
                mention.setMentionPosition(position);
                
                mentionedUsersRepository.save(mention);
            }
        }
    }
    
    @Override
    public List<String> extractMentions(String content) {
        List<String> mentions = new ArrayList<>();
        if (content == null) return mentions;
        
        Matcher matcher = MENTION_PATTERN.matcher(content);
        while (matcher.find()) {
            mentions.add(matcher.group(1));
        }
        
        return mentions.stream().distinct().collect(Collectors.toList());
    }
    
    // Real-time Support
    @Override
    public void markChatAsRead(String chatId, String userId) {
        // This would typically update a user-chat read status table
        // For now, we'll track this in user preferences or session
        logger.info("Marking chat {} as read for user {}", chatId, userId);
    }
    
    @Override
    public int getUnreadMessageCount(String chatId, String userId) {
        // This would typically query a read status table
        // Placeholder implementation
        return 0;
    }
    
    @Override
    public List<ChatDTO> getUnreadChats(String userId) {
        // This would typically query chats with unread messages
        // Placeholder implementation
        return new ArrayList<>();
    }
    
    // Chat Summary
    @Override
    public Map<String, Object> getUserChatSummary(String userId) {
        Map<String, Object> summary = new HashMap<>();
        
        // Get all chats for user
        Page<Chats> userChats = chatsRepository.findChatsForUser(
                userId, true, PageRequest.of(0, Integer.MAX_VALUE));
        
        summary.put("totalChats", userChats.getTotalElements());
        
        // Group by type
        Map<String, Long> chatsByType = userChats.stream()
                .collect(Collectors.groupingBy(Chats::getChatType, Collectors.counting()));
        summary.put("chatsByType", chatsByType);
        
        // Recent activity
        List<Chats> recentChats = chatsRepository
                .findChatsWithRecentActivity(LocalDateTime.now().minusDays(7), PageRequest.of(0, 5));
        summary.put("recentlyActiveChats", recentChats.stream()
                .map(this::mapChatEntityToDto)
                .collect(Collectors.toList()));
        
        // Unread mentions
        long unreadMentions = mentionedUsersRepository
                .countByMentionedUserRecCodeAndIsReadAndActiveFlag(userId, false, true);
        summary.put("unreadMentions", unreadMentions);
        
        return summary;
    }
    
    @Override
    public List<ChatDTO> getActiveChatsForProject(String projectId) {
        // Get project chats
        List<Chats> projectChats = chatsRepository
                .findByProjectRecCodeAndActiveFlag(projectId, true);
        
        // Get all node chats for this project
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        Set<Chats> allChats = new HashSet<>(projectChats);
        for (TreeNodes node : projectNodes) {
            allChats.addAll(chatsRepository.findByNodeRecCodeAndActiveFlag(
                    node.getRecCode(), true));
        }
        
        // Filter active chats (with recent activity)
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        return allChats.stream()
                .filter(chat -> chat.getUpdateDate().isAfter(cutoff))
                .map(this::mapChatEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getChatActivityReport(String projectId, int days) {
        Map<String, Object> report = new HashMap<>();
        
        @SuppressWarnings("unused")
		LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<ChatDTO> activeChats = getActiveChatsForProject(projectId);
        
        report.put("projectId", projectId);
        report.put("reportPeriod", days + " days");
        report.put("totalActiveChats", activeChats.size());
        
        // Calculate message volume
        long totalMessages = 0;
        Map<String, Long> messagesByChat = new HashMap<>();
        
        for (ChatDTO chat : activeChats) {
            long messageCount = getMessageCount(chat.getRecCode());
            totalMessages += messageCount;
            messagesByChat.put(chat.getChatTitle(), messageCount);
        }
        
        report.put("totalMessages", totalMessages);
        report.put("averageMessagesPerChat", activeChats.isEmpty() ? 0 : 
                totalMessages / activeChats.size());
        report.put("messagesByChat", messagesByChat);
        
        // Most active participants
        Map<String, Long> participantActivity = new HashMap<>();
        for (ChatDTO chat : activeChats) {
            List<String> participants = getChatParticipants(chat.getRecCode());
            for (String participant : participants) {
                participantActivity.merge(participant, 1L, Long::sum);
            }
        }
        
        report.put("activeParticipants", participantActivity.size());
        report.put("participantActivity", participantActivity);
        
        return report;
    }
    
    // Helper methods
    private Chats getChatEntityById(String chatId) {
        return chatsRepository.findById(chatId)
                .filter(Chats::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Chat", chatId));
    }
    
    private ChatMessages getMessageEntityById(String messageId) {
        return chatMessagesRepository.findById(messageId)
                .filter(ChatMessages::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("ChatMessage", messageId));
    }
    
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
    
    private boolean isUserAuthorizedToUpdateChat(Chats chat) {
        String currentUserId = getCurrentUserId();
        return chat.getCreatedBy().getRecCode().equals(currentUserId) || 
               isUserAdmin(currentUserId);
    }
    
    private boolean isUserAuthorizedToUpdateMessage(ChatMessages message) {
        String currentUserId = getCurrentUserId();
        return message.getInsertUser().equals(currentUserId) || 
               isUserAdmin(currentUserId);
    }
    
    private boolean isUserAdmin(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return "Admin".equals(user.getUserRole());
    }
    
    private ChatDTO mapChatEntityToDto(Chats entity) {
        ChatDTO dto = new ChatDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode() != null ? entity.getNode().getRecCode() : null);
        dto.setNodeName(entity.getNode() != null ? entity.getNode().getNodeName() : null);
        dto.setProjectId(entity.getProject() != null ? entity.getProject().getRecCode() : null);
        dto.setProjectName(entity.getProject() != null ? entity.getProject().getNodeName() : null);
        dto.setChatType(entity.getChatType());
        dto.setChatTitle(entity.getChatTitle());
        dto.setChatDescription(entity.getChatDescription());
        dto.setIsGroupChat(entity.getIsGroupChat());
        dto.setCreatedById(entity.getCreatedBy().getRecCode());
        dto.setCreatedByName(entity.getCreatedBy().getShortName());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        return dto;
    }
    
    private void mapChatDtoToEntity(ChatDTO dto, Chats entity) {
        if (dto.getChatType() != null) entity.setChatType(dto.getChatType());
        if (dto.getChatTitle() != null) entity.setChatTitle(dto.getChatTitle());
        if (dto.getChatDescription() != null) entity.setChatDescription(dto.getChatDescription());
        if (dto.getIsGroupChat() != null) entity.setIsGroupChat(dto.getIsGroupChat());
    }
    
    private ChatMessageDTO mapMessageEntityToDto(ChatMessages entity) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setChatId(entity.getChat().getRecCode());
        dto.setMessageContent(entity.getMessageContent());
        dto.setMessageType(entity.getMessageType());
        dto.setParentMessageId(entity.getParentMessage() != null ? 
                entity.getParentMessage().getRecCode() : null);
        dto.setIsEdited(entity.getIsEdited());
        dto.setEditedDate(entity.getEditedDate());
        dto.setIsDeleted(entity.getIsDeleted());
        dto.setDeletedDate(entity.getDeletedDate());
        dto.setAttachmentCount(entity.getAttachmentCount());
        dto.setMessageMetadata(convertJsonToMap(entity.getMessageMetadata()));
        
        // User info
        User sender = userRepository.findById(entity.getInsertUser())
                .orElse(null);
        if (sender != null) {
            dto.setSenderId(sender.getRecCode());
            dto.setSenderName(sender.getShortName());
            dto.setSenderProfilePicture(sender.getProfilePicture());
        }
        
        // Reply count
        long replyCount = chatMessagesRepository
                .countByParentMessageRecCodeAndActiveFlag(entity.getRecCode(), true);
        dto.setReplyCount((int) replyCount);
        
        // Mentions
        List<MentionedUsers> mentions = mentionedUsersRepository
                .findByChatMessageRecCodeAndActiveFlag(entity.getRecCode(), true);
        
        List<String> mentionedUserIds = new ArrayList<>();
        List<String> mentionedUsernames = new ArrayList<>();
        List<MentionInfo> mentionInfos = new ArrayList<>();
        
        for (MentionedUsers mention : mentions) {
            mentionedUserIds.add(mention.getMentionedUser().getRecCode());
            mentionedUsernames.add(mention.getMentionedUser().getShortName());
            
            MentionInfo info = new MentionInfo();
            info.setUserId(mention.getMentionedUser().getRecCode());
            info.setUserName(mention.getMentionedUser().getShortName());
            info.setStartPosition(mention.getMentionPosition());
            mentionInfos.add(info);
        }
        
        dto.setMentionedUserIds(mentionedUserIds);
        dto.setMentionedUsernames(mentionedUsernames);
        dto.setMentions(mentionInfos);
        
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            logger.error("Error converting map to JSON", e);
            return null;
        }
    }
    
    private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to map", e);
            return new HashMap<>();
        }
    }
}