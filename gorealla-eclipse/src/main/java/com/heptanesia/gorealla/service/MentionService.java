package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.node.MentionDTO;
import com.heptanesia.gorealla.dto.node.MentionUserDTO;
import java.util.List;

public interface MentionService {
    
    /**
     * Get all users and stakeholders available for mentions
     * @return Combined list of users and stakeholders with their types
     */
    List<MentionUserDTO> getUsersAndStakeholdersForMentions();
    
    /**
     * Get all mentions for a specific note
     * @param noteId The note ID
     * @return List of mentions associated with the note
     */
    List<MentionDTO> getMentionsForNote(String noteId);
    
    /**
     * Process mentions for a note (create new mentions and soft delete old ones)
     * @param noteId The note ID
     * @param mentions List of new mentions
     * @param noteContent The note content for context
     */
    void processMentionsForNote(String noteId, List<MentionDTO> mentions, String noteContent);
    
    /**
     * Soft delete all mentions for a note
     * @param noteId The note ID
     */
    void softDeleteMentionsForNote(String noteId);
    
    /**
     * Create a single mention record
     * @param noteId The note ID
     * @param mention The mention data
     * @param noteContent The note content for context
     */
    void createMentionForNote(String noteId, MentionDTO mention, String noteContent);
    
    /**
     * Get mention statistics for a user
     * @param userId The user ID
     * @return Map containing mention counts and statistics
     */
    java.util.Map<String, Object> getMentionStatistics(String userId);
    
    /**
     * Mark mentions as read for a user
     * @param userId The user ID
     * @param mentionIds List of mention IDs to mark as read
     */
    void markMentionsAsRead(String userId, List<String> mentionIds);
    
    /**
     * Get unread mentions for a user
     * @param userId The user ID
     * @param pageable Pagination parameters
     * @return Page of unread mentions
     */
    org.springframework.data.domain.Page<MentionDTO> getUnreadMentions(String userId, 
                                                                      org.springframework.data.domain.Pageable pageable);
}