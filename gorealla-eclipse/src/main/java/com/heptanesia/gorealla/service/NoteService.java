package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.node.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface NoteService {
	
	// Gallery-specific queries
	Page<NodeNoteDTO> getNodeGalleryNotes(String nodeGalleryId, Pageable pageable);
	List<NodeNoteDTO> getNodeGalleryNotesList(String nodeGalleryId);

	// Flag-specific queries
	Page<NodeNoteDTO> getFlagNotes(String flagId, Pageable pageable);
	List<NodeNoteDTO> getFlagNotesList(String flagId);

	// Count methods
	long countNodeNotes(String nodeId);
	long countNodeGalleryNotes(String nodeGalleryId);
	long countFlagNotes(String flagId);
	long countNodeNotesByType(String nodeId, String noteType);
	long countImportantNotes(String nodeId);
    
    // Note CRUD
    NodeNoteDTO createNote(CreateNoteRequest request);
    NodeNoteDTO updateNote(String noteId, NodeNoteDTO noteDTO);
    NodeNoteDTO getNoteById(String noteId);
    void deleteNote(String noteId);
    
    // Note Queries
    Page<NodeNoteDTO> getNodeNotes(String nodeId, Pageable pageable);
    Page<NodeNoteDTO> getNodeNotesByType(String nodeId, String noteType, Pageable pageable);
    List<NodeNoteDTO> getImportantNotes(String nodeId);
    Page<NodeNoteDTO> getPublicNotes(String nodeId, Pageable pageable);
    Page<NodeNoteDTO> getUserNotes(String userId, Pageable pageable);
    Page<NodeNoteDTO> searchNotes(String nodeId, String searchTerm, Pageable pageable);
    List<NodeNoteDTO> getRecentNotesForNodes(List<String> nodeIds, int limit);
    
    // Thread Management
    List<NodeNoteDTO> getThreadReplies(String parentNoteId);
    NodeNoteDTO addReply(String parentNoteId, CreateNoteRequest replyRequest);
    int getReplyCount(String noteId);
    List<NodeNoteDTO> getCompleteThread(String noteId);
    
    // Note Actions
    void markAsImportant(String noteId);
    void unmarkAsImportant(String noteId);
    void markAsPrivate(String noteId);
    void markAsPublic(String noteId);
    
    // Mention Processing
    void processMentionsInNote(String noteId, String noteContent);
    List<String> extractMentions(String content);
    List<NodeNoteDTO> getNotesWithMentions(String userId);
    
    // Note Statistics
    Map<String, Object> getNoteStatistics(String nodeId);
    Map<String, Long> getNoteCountByType(String nodeId);
    Map<String, Object> getUserNoteActivity(String userId, int days);
    List<Map<String, Object>> getMostActiveNoteContributors(String projectId, int limit);
    
    // Note Search and Filtering
    Page<NodeNoteDTO> getNotesInDateRange(String nodeId, java.time.LocalDate startDate, 
                                          java.time.LocalDate endDate, Pageable pageable);
    Page<NodeNoteDTO> getNotesByUser(String nodeId, String userId, Pageable pageable);
    List<NodeNoteDTO> getNotesWithAttachments(String nodeId);
    
    // Bulk Operations
    void deleteNotesForNode(String nodeId);
    void archiveOldNotes(String nodeId, int daysOld);
    List<NodeNoteDTO> exportNodeNotes(String nodeId);
    
    // Note Summary
    Map<String, Object> getNoteSummaryForProject(String projectId);
    Map<String, Object> getNoteTrendAnalysis(String projectId, int days);
    List<NodeNoteDTO> getCriticalNotes(String projectId);
    
    // Validation
    boolean canUserEditNote(String noteId, String userId);
    boolean canUserDeleteNote(String noteId, String userId);
    List<String> validateNoteContent(String content);
	boolean isNoteAuthor(String noteId, String userId);
}