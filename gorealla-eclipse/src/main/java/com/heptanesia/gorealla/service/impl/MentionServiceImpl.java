package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.node.MentionDTO;
import com.heptanesia.gorealla.dto.node.MentionUserDTO;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.model.MentionedUsers;
import com.heptanesia.gorealla.model.NodeNotes;
import com.heptanesia.gorealla.model.Stakeholders;
import com.heptanesia.gorealla.model.User;
import com.heptanesia.gorealla.repository.MentionedUsersRepository;
import com.heptanesia.gorealla.repository.NodeNotesRepository;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.service.MentionService;
import com.heptanesia.gorealla.util.AppConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class MentionServiceImpl implements MentionService {
    
    private static final Logger logger = LoggerFactory.getLogger(MentionServiceImpl.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private MentionedUsersRepository mentionedUsersRepository;
    
    @Autowired
    private NodeNotesRepository nodeNotesRepository;
    
    @Override
    public List<MentionUserDTO> getUsersAndStakeholdersForMentions() {
        logger.info("Fetching users and stakeholders for mentions");
        
        List<MentionUserDTO> result = new ArrayList<>();
        
        try {
            // Fetch active users
            List<User> users = userRepository.findAll();
            for (User user : users) {
                result.add(new MentionUserDTO(
                    user.getRecCode(),
                    user.getShortName(), // or getFullName() if preferred
                    "User"
                ));
            }
            
            // Fetch active stakeholders
            List<Stakeholders> stakeholders = stakeholdersRepository.findAll();
            for (Stakeholders stakeholder : stakeholders) {
                result.add(new MentionUserDTO(
                    stakeholder.getRecCode(),
                    stakeholder.getContactPersonName(),
                    "Stakeholder"
                ));
            }
            
            logger.info("Found {} users and {} stakeholders for mentions", 
                       users.size(), stakeholders.size());
            
        } catch (Exception e) {
            logger.error("Error fetching users and stakeholders for mentions", e);
            throw new RuntimeException("Failed to fetch mention users", e);
        }
        
        return result;
    }
    
    @Override
    public List<MentionDTO> getMentionsForNote(String noteId) {
        logger.debug("Getting mentions for note: {}", noteId);
        
        List<MentionedUsers> mentions = mentionedUsersRepository
            .findByNodeNoteRecCodeAndActiveFlag(noteId, true);
        
        return mentions.stream()
            .map(this::mapMentionEntityToDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public void processMentionsForNote(String noteId, List<MentionDTO> mentions, String noteContent) {
        logger.info("Processing mentions for note: {}, mention count: {}", noteId, 
                   mentions != null ? mentions.size() : 0);
        
        // First, soft delete existing mentions
        softDeleteMentionsForNote(noteId);
        
        // Create new mentions
        if (mentions != null && !mentions.isEmpty()) {
            for (MentionDTO mention : mentions) {
                createMentionForNote(noteId, mention, noteContent);
            }
        }
        
        logger.info("Completed processing mentions for note: {}", noteId);
    }
    
    @Override
    public void softDeleteMentionsForNote(String noteId) {
        logger.debug("Soft deleting mentions for note: {}", noteId);
        
        List<MentionedUsers> existingMentions = mentionedUsersRepository
            .findByNodeNoteRecCodeAndActiveFlag(noteId, true);
        
        for (MentionedUsers mention : existingMentions) {
            mention.setActiveFlag(false);
            mentionedUsersRepository.save(mention);
        }
        
        logger.debug("Soft deleted {} mentions for note: {}", existingMentions.size(), noteId);
    }
    
    @Override
    public void createMentionForNote(String noteId, MentionDTO mention, String noteContent) {
        logger.debug("Creating mention for note: {}, user: {}", noteId, mention.getRecCode());
        
        try {
            // Get the note
            NodeNotes note = nodeNotesRepository.findById(noteId)
                .filter(NodeNotes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeNote", noteId));
            
            // Find the mentioned user/stakeholder
            User mentionedUser = null;
            String mentionedUserType = mention.getUserRole();
            
            if (AppConstants.USER_TYPE_USER.equals(mentionedUserType)) {
                mentionedUser = userRepository.findById(mention.getRecCode())
                    .orElseThrow(() -> new ResourceNotFoundException("User", mention.getRecCode()));
            } else if (AppConstants.USER_TYPE_STAKEHOLDER.equals(mentionedUserType)) {
                // For stakeholders, we store the stakeholder recCode in mentionedUser field
                // but set the mentionedUserType to distinguish it's a stakeholder
                // This approach maintains DB referential integrity while allowing type distinction
                Optional<Stakeholders> stakeholder = stakeholdersRepository.findById(mention.getRecCode());
                if (stakeholder.isPresent()) {
                    // Create a User entity reference for the stakeholder
                    // Note: This assumes you want to reference stakeholder by same recCode
                    // Alternative: Create separate User records for stakeholders or modify DB schema
                    mentionedUser = new User();
                    mentionedUser.setRecCode(mention.getRecCode());
                    // Set other required fields for User entity if needed
                } else {
                    throw new ResourceNotFoundException("Stakeholder", mention.getRecCode());
                }
            }
            
            if (mentionedUser == null) {
                logger.warn("Could not find user/stakeholder for mention: {}", mention.getRecCode());
                return;
            }
            
            // Create mention record
            MentionedUsers mentionEntity = new MentionedUsers();
            mentionEntity.setMentionType(AppConstants.MENTION_TYPE_COMMENT);
            mentionEntity.setNodeNote(note);
            mentionEntity.setMentionedUser(mentionedUser);
            mentionEntity.setMentionedUserType(mentionedUserType);
            mentionEntity.setMentionContext(noteContent);
            mentionEntity.setMentionPosition(mention.getMentionPosition());
            
            // Set default notification values using constants
            mentionEntity.setNotificationSent(AppConstants.DEFAULT_NOTIFICATION_SENT);
            mentionEntity.setIsRead(AppConstants.DEFAULT_IS_READ);
            mentionEntity.setAutoTaskCreated(AppConstants.DEFAULT_AUTO_TASK_CREATED);
            
            mentionedUsersRepository.save(mentionEntity);
            
            logger.debug("Created mention for user: {} in note: {}", mention.getRecCode(), noteId);
            
        } catch (Exception e) {
            logger.error("Error creating mention for note: {} and user: {}", noteId, mention.getRecCode(), e);
            throw new RuntimeException("Failed to create mention", e);
        }
    }
    
    @Override
    public Map<String, Object> getMentionStatistics(String userId) {
        logger.debug("Getting mention statistics for user: {}", userId);
        
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // Total mentions
            long totalMentions = mentionedUsersRepository
                .countByMentionedUserRecCodeAndActiveFlag(userId, true);
            
            // Unread mentions
            long unreadMentions = mentionedUsersRepository
                .countByMentionedUserRecCodeAndIsReadAndActiveFlag(userId, false, true);
            
            // Mentions by type
            List<Object[]> mentionSummary = mentionedUsersRepository.getMentionSummary(userId);
            Map<String, Map<String, Long>> byType = new HashMap<>();
            
            for (Object[] row : mentionSummary) {
                String type = (String) row[0];
                Long total = ((Number) row[1]).longValue();
                Long unread = ((Number) row[2]).longValue();
                
                Map<String, Long> typeStats = new HashMap<>();
                typeStats.put("total", total);
                typeStats.put("unread", unread);
                byType.put(type, typeStats);
            }
            
            stats.put("totalMentions", totalMentions);
            stats.put("unreadMentions", unreadMentions);
            stats.put("byType", byType);
            
        } catch (Exception e) {
            logger.error("Error getting mention statistics for user: {}", userId, e);
            throw new RuntimeException("Failed to get mention statistics", e);
        }
        
        return stats;
    }
    
    @Override
    public void markMentionsAsRead(String userId, List<String> mentionIds) {
        logger.debug("Marking mentions as read for user: {}, count: {}", userId, mentionIds.size());
        
        try {
            mentionedUsersRepository.markAsRead(userId, mentionIds, LocalDateTime.now());
            logger.info("Marked {} mentions as read for user: {}", mentionIds.size(), userId);
        } catch (Exception e) {
            logger.error("Error marking mentions as read for user: {}", userId, e);
            throw new RuntimeException("Failed to mark mentions as read", e);
        }
    }
    
    @Override
    public Page<MentionDTO> getUnreadMentions(String userId, Pageable pageable) {
        logger.debug("Getting unread mentions for user: {}", userId);
        
        try {
            Page<MentionedUsers> unreadMentions = mentionedUsersRepository
                .findByMentionedUserRecCodeAndIsReadAndActiveFlagOrderByInsertDateDesc(
                    userId, false, true, pageable);
            
            List<MentionDTO> mentionDTOs = unreadMentions.getContent().stream()
                .map(this::mapMentionEntityToDTO)
                .collect(Collectors.toList());
            
            return new PageImpl<>(mentionDTOs, pageable, unreadMentions.getTotalElements());
            
        } catch (Exception e) {
            logger.error("Error getting unread mentions for user: {}", userId, e);
            throw new RuntimeException("Failed to get unread mentions", e);
        }
    }
    
    // Helper method to map entity to DTO
    private MentionDTO mapMentionEntityToDTO(MentionedUsers entity) {
        MentionDTO dto = new MentionDTO();
        dto.setId(entity.getRecCode()); // Use entity RecCode as ID
        dto.setRecCode(entity.getMentionedUser().getRecCode());
        dto.setMentionPosition(entity.getMentionPosition());
        dto.setUserRole(entity.getMentionedUserType());
        
        // Set name based on user type
        if ("User".equals(entity.getMentionedUserType())) {
            dto.setName(entity.getMentionedUser().getShortName());
        } else if ("Stakeholder".equals(entity.getMentionedUserType())) {
            // You'll need to fetch stakeholder name separately or modify entity structure
            dto.setName(entity.getMentionedUser().getShortName()); // Fallback for now
        }
        
        return dto;
    }
}