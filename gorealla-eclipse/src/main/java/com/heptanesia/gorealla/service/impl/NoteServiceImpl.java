package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.node.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.NoteService;
import com.heptanesia.gorealla.util.AppConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class NoteServiceImpl implements NoteService {
    
    private static final Logger logger = LoggerFactory.getLogger(NoteServiceImpl.class);
    private static final Pattern MENTION_PATTERN = Pattern.compile("@([a-zA-Z0-9_]+)");
    private static final int MAX_NOTE_LENGTH = 5000;
    
    @Autowired
    private NodeNotesRepository nodeNotesRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StakeholdersRepository stakeholderRepository;
    
    @Autowired
    private MentionedUsersRepository mentionedUsersRepository;
    
	 // ============================================
	 // Gallery-specific queries
	 // ============================================
	
	 @Override
	 public Page<NodeNoteDTO> getNodeGalleryNotes(String nodeGalleryId, Pageable pageable) {
	     logger.info("Fetching notes for gallery: {}", nodeGalleryId);
	     String currentUserId = getCurrentUserId();
	     
	     Page<NodeNotes> notesPage = nodeNotesRepository.findByNodeGalleryIdWithPrivacyFilter(
	             nodeGalleryId, currentUserId, true, pageable);
	     
	     populateUserNames(notesPage.getContent());
	     return notesPage.map(this::mapEntityToDto);
	 }
	
	 @Override
	 public List<NodeNoteDTO> getNodeGalleryNotesList(String nodeGalleryId) {
	     logger.info("Fetching notes list for gallery: {}", nodeGalleryId);
	     String currentUserId = getCurrentUserId();
	     
	     List<NodeNotes> notes = nodeNotesRepository.findByNodeGalleryIdWithPrivacyFilterList(
	             nodeGalleryId, currentUserId, true);
	     
	     populateUserNames(notes);
	     return notes.stream()
	             .map(this::mapEntityToDto)
	             .collect(Collectors.toList());
	 }
	
	 // ============================================
	 // Flag-specific queries
	 // ============================================
	
	 @Override
	 public Page<NodeNoteDTO> getFlagNotes(String flagId, Pageable pageable) {
	     logger.info("Fetching notes for flag: {}", flagId);
	     String currentUserId = getCurrentUserId();
	     
	     Page<NodeNotes> notesPage = nodeNotesRepository.findByFlagIdWithPrivacyFilter(
	             flagId, currentUserId, true, pageable);
	     
	     populateUserNames(notesPage.getContent());
	     return notesPage.map(this::mapEntityToDto);
	 }
	
	 @Override
	 public List<NodeNoteDTO> getFlagNotesList(String flagId) {
	     logger.info("Fetching notes list for flag: {}", flagId);
	     String currentUserId = getCurrentUserId();
	     
	     List<NodeNotes> notes = nodeNotesRepository.findByFlagIdWithPrivacyFilterList(
	             flagId, currentUserId, true);
	     
	     populateUserNames(notes);
	     return notes.stream()
	             .map(this::mapEntityToDto)
	             .collect(Collectors.toList());
	 }
	
	 // ============================================
	 // Count methods
	 // ============================================
	
	 @Override
	 public long countNodeNotes(String nodeId) {
	     logger.debug("Counting notes for node: {}", nodeId);
	     String currentUserId = getCurrentUserId();
	     return nodeNotesRepository.countByNodeIdWithPrivacyFilter(nodeId, currentUserId, true);
	 }
	
	 @Override
	 public long countNodeGalleryNotes(String nodeGalleryId) {
	     logger.debug("Counting notes for gallery: {}", nodeGalleryId);
	     String currentUserId = getCurrentUserId();
	     return nodeNotesRepository.countByNodeGalleryIdWithPrivacyFilter(nodeGalleryId, currentUserId, true);
	 }
	
	 @Override
	 public long countFlagNotes(String flagId) {
	     logger.debug("Counting notes for flag: {}", flagId);
	     String currentUserId = getCurrentUserId();
	     return nodeNotesRepository.countByFlagIdWithPrivacyFilter(flagId, currentUserId, true);
	 }
	
	 @Override
	 public long countNodeNotesByType(String nodeId, String noteType) {
	     logger.debug("Counting {} notes for node: {}", noteType, nodeId);
	     String currentUserId = getCurrentUserId();
	     return nodeNotesRepository.countByNodeIdAndNoteTypeWithPrivacyFilter(
	             nodeId, noteType, currentUserId, true);
	 }
	
	 @Override
	 public long countImportantNotes(String nodeId) {
	     logger.debug("Counting important notes for node: {}", nodeId);
	     String currentUserId = getCurrentUserId();
	     return nodeNotesRepository.countImportantNotesByNodeIdWithPrivacyFilter(
	             nodeId, currentUserId, true);
	 }
    
    @Override
    public boolean isNoteAuthor(String noteId, String userId) {
        logger.info("Checking if user {} is author of note {}", userId, noteId);
        
        NodeNotes note = nodeNotesRepository.findById(noteId)
                .filter(NodeNotes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Note", noteId));
        
        // InsertUser field is the owner/creator as per your instruction
        return note.getInsertUser().equals(userId);
    }
    
    // Note CRUD
    @Override
    public NodeNoteDTO createNote(CreateNoteRequest request) {
        logger.info("Creating note for node: {}", request.getNodeId());
        
        // Validate node exists
        TreeNodes node = projectNodesRepository.findById(request.getNodeId())
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getNodeId()));
        
        // Validate note content
        List<String> errors = validateNoteContent(request.getNoteContent());
        if (!errors.isEmpty()) {
            throw new ValidationException("Invalid note content: " + String.join(", ", errors));
        }
        
        NodeNotes note = new NodeNotes();
        note.setNode(node);
        note.setNoteType(request.getNoteType() != null ? request.getNoteType() : "General");
        note.setNodeGalleryId(request.getNodeGalleryId());
        note.setFlagId(request.getFlagId());
        note.setSubject(request.getSubject());
        note.setNoteContent(request.getNoteContent());
        note.setIsImportant(request.getIsImportant() != null ? request.getIsImportant() : false);
        note.setIsPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : false);
        if (request.getInsertUser() != null) {
        	if (!request.getInsertUser().isEmpty()) {
        		note.setInsertUser(request.getInsertUser());
        	}
        }
        note.setAttachmentCount(0);
        
        // Handle parent note for threads
        if (request.getParentNoteId() != null) {
            NodeNotes parentNote = getNoteEntityById(request.getParentNoteId());
            note.setParentNote(parentNote);
        }
        
        NodeNotes savedNote = nodeNotesRepository.save(note);
        
        // Process mentions
        processMentionsInNote(savedNote.getRecCode(), savedNote.getNoteContent());
        
        return mapEntityToDto(savedNote);
    }
    
    @Override
    public NodeNoteDTO updateNote(String noteId, NodeNoteDTO noteDTO) {
        logger.info("Updating note: {}", noteId);
        
        NodeNotes note = getNoteEntityById(noteId);
        
        // Check permissions
        if (!canUserEditNote(noteId, getCurrentUserId())) {
            throw new BusinessException("You don't have permission to edit this note");
        }
        
        // Update allowed fields
        if (noteDTO.getNoteType() != null) {
            note.setNoteType(noteDTO.getNoteType());
        }
        if (noteDTO.getSubject() != null) {
            note.setSubject(noteDTO.getSubject());
        }
        if (noteDTO.getNoteContent() != null) {
            // Validate content
            List<String> errors = validateNoteContent(noteDTO.getNoteContent());
            if (!errors.isEmpty()) {
                throw new ValidationException("Invalid note content: " + String.join(", ", errors));
            }
            note.setNoteContent(noteDTO.getNoteContent());
            
            // Re-process mentions
            processMentionsInNote(noteId, noteDTO.getNoteContent());
        }
        if (noteDTO.getIsImportant() != null) {
            note.setIsImportant(noteDTO.getIsImportant());
        }
        if (noteDTO.getIsPrivate() != null) {
            note.setIsPrivate(noteDTO.getIsPrivate());
        }
        
        NodeNotes updatedNote = nodeNotesRepository.save(note);
        return mapEntityToDto(updatedNote);
    }
    
    @Override
    public NodeNoteDTO getNoteById(String noteId) {
        NodeNotes note = getNoteEntityById(noteId);
        
        // Check if user can view private notes
        if (note.getIsPrivate() && !note.getInsertUser().equals(getCurrentUserId())) {
            throw new BusinessException("You don't have permission to view this private note");
        }
        
        NodeNoteDTO dto = mapEntityToDto(note);
        
        // Add reply count
        dto.setReplyCount(getReplyCount(noteId));
        
        return dto;
    }
    
    @Override
    public void deleteNote(String noteId) {
        logger.info("Deleting note: {}", noteId);
        
        NodeNotes note = getNoteEntityById(noteId);
        
        // Check permissions
        if (!canUserDeleteNote(noteId, getCurrentUserId())) {
            throw new BusinessException("You don't have permission to delete this note");
        }
        
        // Check if note has replies
        long replyCount = nodeNotesRepository.countByParentNoteRecCodeAndActiveFlag(noteId, true);
        if (replyCount > 0) {
            throw new BusinessException("Cannot delete note with replies");
        }
        
        note.setActiveFlag(false);
        nodeNotesRepository.save(note);
        
        // Also deactivate mentions
        List<MentionedUsers> mentions = mentionedUsersRepository
                .findByNodeNoteRecCodeAndActiveFlag(noteId, true);
        for (MentionedUsers mention : mentions) {
            mention.setActiveFlag(false);
            mentionedUsersRepository.save(mention);
        }
    }
    
 // Note Queries
    @Override
    public Page<NodeNoteDTO> getNodeNotes(String nodeId, Pageable pageable) {
        // Use the new repository method that filters private notes at the database level
        String currentUserId = getCurrentUserId();
        
        Page<NodeNotes> notesPage = nodeNotesRepository.findByNodeIdWithPrivacyFilter(nodeId, currentUserId, true, pageable);
        
        populateUserNames(notesPage.getContent());
        return notesPage.map(this::mapEntityToDto);
    }
    
    public Page<NodeNoteDTO> getNodeNotesByType(String nodeId, String noteType, Pageable pageable) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.findByNodeIdAndNoteTypeWithPrivacyFilter(
                nodeId, noteType, currentUserId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<NodeNoteDTO> getImportantNotes(String nodeId) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.findByNodeRecCodeAndIsImportantAndActiveFlag(nodeId, true, true)
                .stream()
                .filter(note -> !note.getIsPrivate() || note.getInsertUser().equals(currentUserId))
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<NodeNoteDTO> getPublicNotes(String nodeId, Pageable pageable) {
        return nodeNotesRepository.findPublicNotes(nodeId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeNoteDTO> getUserNotes(String userId, Pageable pageable) {
        return nodeNotesRepository.findByInsertUserAndActiveFlagOrderByInsertDateDesc(userId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeNoteDTO> searchNotes(String nodeId, String searchTerm, Pageable pageable) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.searchNodeNotesWithPrivacyFilter(nodeId, searchTerm, currentUserId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<NodeNoteDTO> getRecentNotesForNodes(List<String> nodeIds, int limit) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.findRecentNotesForNodes(nodeIds, PageRequest.of(0, limit))
                .stream()
                .filter(note -> !note.getIsPrivate() || note.getInsertUser().equals(currentUserId))
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Thread Management
    @Override
    public List<NodeNoteDTO> getThreadReplies(String parentNoteId) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.findByParentNoteRecCodeAndActiveFlagOrderByInsertDateAsc(parentNoteId, true)
                .stream()
                .filter(note -> !note.getIsPrivate() || note.getInsertUser().equals(currentUserId))
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public NodeNoteDTO addReply(String parentNoteId, CreateNoteRequest replyRequest) {
        NodeNotes parentNote = getNoteEntityById(parentNoteId);
        
        // Set the same node as parent
        replyRequest.setNodeId(parentNote.getNode().getRecCode());
        replyRequest.setParentNoteId(parentNoteId);
        
        return createNote(replyRequest);
    }
    
    @Override
    public int getReplyCount(String noteId) {
        return (int) nodeNotesRepository.countByParentNoteRecCodeAndActiveFlag(noteId, true);
    }
    
    @Override
    public List<NodeNoteDTO> getCompleteThread(String noteId) {
        List<NodeNoteDTO> thread = new ArrayList<>();
        NodeNotes note = getNoteEntityById(noteId);
        
        // Find root of thread
        NodeNotes root = note;
        while (root.getParentNote() != null) {
            root = root.getParentNote();
        }
        
        // Build complete thread
        thread.add(mapEntityToDto(root));
        addRepliesRecursively(root.getRecCode(), thread);
        
        return thread;
    }
    
    // Note Actions
    @Override
    public void markAsImportant(String noteId) {
        logger.info("Marking note {} as important", noteId);
        
        NodeNotes note = getNoteEntityById(noteId);
        note.setIsImportant(true);
        nodeNotesRepository.save(note);
    }
    
    @Override
    public void unmarkAsImportant(String noteId) {
        logger.info("Unmarking note {} as important", noteId);
        
        NodeNotes note = getNoteEntityById(noteId);
        note.setIsImportant(false);
        nodeNotesRepository.save(note);
    }
    
    @Override
    public void markAsPrivate(String noteId) {
        logger.info("Marking note {} as private", noteId);
        
        NodeNotes note = getNoteEntityById(noteId);
        
        // Only note creator can mark as private
        if (!note.getInsertUser().equals(getCurrentUserId())) {
            throw new BusinessException("Only the note creator can mark it as private");
        }
        
        note.setIsPrivate(true);
        nodeNotesRepository.save(note);
    }
    
    @Override
    public void markAsPublic(String noteId) {
        logger.info("Marking note {} as public", noteId);
        
        NodeNotes note = getNoteEntityById(noteId);
        
        // Only note creator can mark as public
        if (!note.getInsertUser().equals(getCurrentUserId())) {
            throw new BusinessException("Only the note creator can mark it as public");
        }
        
        note.setIsPrivate(false);
        nodeNotesRepository.save(note);
    }
    
    // Mention Processing
    @Override
    public void processMentionsInNote(String noteId, String noteContent) {
        logger.debug("Processing mentions in note: {}", noteId);
        
        NodeNotes note = getNoteEntityById(noteId);
        List<String> mentionedUsernames = extractMentions(noteContent);
        
        // Remove existing mentions for this note
        List<MentionedUsers> existingMentions = mentionedUsersRepository
                .findByNodeNoteRecCodeAndActiveFlag(noteId, true);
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
                mention.setMentionType(AppConstants.MENTION_TYPE_COMMENT);
                mention.setNodeNote(note);
                mention.setMentionedUser(mentionedUser.get());
                mention.setMentionContext(noteContent);
                
                // Find position of mention in text
                int position = noteContent.indexOf("@" + username);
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
    
    @Override
    public List<NodeNoteDTO> getNotesWithMentions(String userId) {
        List<MentionedUsers> mentions = mentionedUsersRepository
                .findByMentionedUserRecCodeAndMentionTypeAndActiveFlag(userId, 
                        AppConstants.MENTION_TYPE_COMMENT, true);
        
        return mentions.stream()
                .map(mention -> mention.getNodeNote())
                .filter(Objects::nonNull)
                .distinct()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Note Statistics
    @Override
    public Map<String, Object> getNoteStatistics(String nodeId) {
        Map<String, Object> stats = new HashMap<>();
        
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        stats.put("nodeId", nodeId);
        stats.put("nodeName", node.getNodeName());
        
        // Get all notes
        List<NodeNotes> allNotes = nodeNotesRepository
                .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        stats.put("totalNotes", allNotes.size());
        
        // By type
        Map<String, Long> notesByType = allNotes.stream()
                .collect(Collectors.groupingBy(NodeNotes::getNoteType, Collectors.counting()));
        stats.put("notesByType", notesByType);
        
        // Important notes
        long importantCount = allNotes.stream()
                .filter(NodeNotes::getIsImportant)
                .count();
        stats.put("importantNotes", importantCount);
        
        // Private notes
        long privateCount = allNotes.stream()
                .filter(NodeNotes::getIsPrivate)
                .count();
        stats.put("privateNotes", privateCount);
        
        // Thread count
        long threadCount = allNotes.stream()
                .filter(n -> n.getParentNote() == null)
                .count();
        stats.put("threadCount", threadCount);
        
        // Average replies per thread
        double avgReplies = threadCount > 0 ? 
                (double) (allNotes.size() - threadCount) / threadCount : 0;
        stats.put("averageRepliesPerThread", avgReplies);
        
        // Contributors
        long uniqueContributors = allNotes.stream()
                .map(NodeNotes::getInsertUser)
                .distinct()
                .count();
        stats.put("uniqueContributors", uniqueContributors);
        
        return stats;
    }
    
    @Override
    public Map<String, Long> getNoteCountByType(String nodeId) {
        List<NodeNotes> notes = nodeNotesRepository
                .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        return notes.stream()
                .collect(Collectors.groupingBy(NodeNotes::getNoteType, Collectors.counting()));
    }
    
    @Override
    public Map<String, Object> getUserNoteActivity(String userId, int days) {
        Map<String, Object> activity = new HashMap<>();
        
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        
        // Get user's notes in period
        List<NodeNotes> userNotes = nodeNotesRepository
                .findByInsertUserAndActiveFlagOrderByInsertDateDesc(userId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(note -> note.getInsertDate().isAfter(startDate))
                .collect(Collectors.toList());
        
        activity.put("userId", userId);
        activity.put("periodDays", days);
        activity.put("totalNotes", userNotes.size());
        
        // Daily breakdown
        Map<LocalDate, Long> dailyActivity = userNotes.stream()
                .collect(Collectors.groupingBy(
                        note -> note.getInsertDate().toLocalDate(),
                        Collectors.counting()
                ));
        activity.put("dailyActivity", dailyActivity);
        
        // By type
        Map<String, Long> notesByType = userNotes.stream()
                .collect(Collectors.groupingBy(NodeNotes::getNoteType, Collectors.counting()));
        activity.put("notesByType", notesByType);
        
        // Average per day
        double avgPerDay = days > 0 ? (double) userNotes.size() / days : 0;
        activity.put("averageNotesPerDay", avgPerDay);
        
        return activity;
    }
    
    @Override
    public List<Map<String, Object>> getMostActiveNoteContributors(String projectId, int limit) {
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        Map<String, Integer> contributorCounts = new HashMap<>();
        Map<String, String> contributorNames = new HashMap<>();
        
        for (TreeNodes node : projectNodes) {
            List<NodeNotes> notes = nodeNotesRepository
                    .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(node.getRecCode(), true, 
                            PageRequest.of(0, Integer.MAX_VALUE))
                    .getContent();
            
            for (NodeNotes note : notes) {
                String userId = note.getInsertUser();
                contributorCounts.merge(userId, 1, Integer::sum);
                
                // Get user name if not already cached
                if (!contributorNames.containsKey(userId)) {
                    User user = userRepository.findById(userId).orElse(null);
                    if (user != null) {
                        contributorNames.put(userId, user.getShortName());
                    }
                }
            }
        }
        
        // Sort and limit
        return contributorCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> contributor = new HashMap<>();
                    contributor.put("userId", entry.getKey());
                    contributor.put("userName", contributorNames.get(entry.getKey()));
                    contributor.put("noteCount", entry.getValue());
                    return contributor;
                })
                .collect(Collectors.toList());
    }
    
    // Note Search and Filtering
    @Override
    public Page<NodeNoteDTO> getNotesInDateRange(String nodeId, LocalDate startDate, 
            LocalDate endDate, Pageable pageable) {
	String currentUserId = getCurrentUserId();
	
	// Convert LocalDate to LocalDateTime for the query
	LocalDateTime startDateTime = startDate.atStartOfDay();
	LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
	
	return nodeNotesRepository.findByNodeIdAndDateRangeWithPrivacyFilter(
	nodeId, startDateTime, endDateTime, currentUserId, true, pageable)
	.map(this::mapEntityToDto);
	}
    
    @Override
    public Page<NodeNoteDTO> getNotesByUser(String nodeId, String userId, Pageable pageable) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.findByNodeIdAndUserWithPrivacyFilter(
                nodeId, userId, currentUserId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<NodeNoteDTO> getNotesWithAttachments(String nodeId) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(
                nodeId, true, PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(note -> note.getAttachmentCount() > 0)
                .filter(note -> !note.getIsPrivate() || note.getInsertUser().equals(currentUserId))
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Bulk Operations
    @Override
    public void deleteNotesForNode(String nodeId) {
        logger.info("Deleting all notes for node: {}", nodeId);
        
        List<NodeNotes> notes = nodeNotesRepository
                .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        for (NodeNotes note : notes) {
            note.setActiveFlag(false);
            nodeNotesRepository.save(note);
        }
    }
    
    @Override
    public void archiveOldNotes(String nodeId, int daysOld) {
        logger.info("Archiving notes older than {} days for node: {}", daysOld, nodeId);
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        
        List<NodeNotes> oldNotes = nodeNotesRepository
                .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(note -> note.getInsertDate().isBefore(cutoffDate))
                .collect(Collectors.toList());
        
        for (NodeNotes note : oldNotes) {
            note.setActiveFlag(false);
            nodeNotesRepository.save(note);
        }
    }
    
    @Override
    public List<NodeNoteDTO> exportNodeNotes(String nodeId) {
        String currentUserId = getCurrentUserId();
        
        return nodeNotesRepository.findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(
                nodeId, true, PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(note -> !note.getIsPrivate() || note.getInsertUser().equals(currentUserId))
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Note Summary
    @Override
    public Map<String, Object> getNoteSummaryForProject(String projectId) {
        Map<String, Object> summary = new HashMap<>();
        
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        int totalNotes = 0;
        int importantNotes = 0;
        int issueNotes = 0;
        Map<String, Integer> notesByType = new HashMap<>();
        Set<String> uniqueContributors = new HashSet<>();
        
        for (TreeNodes node : projectNodes) {
            List<NodeNotes> notes = nodeNotesRepository
                    .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(node.getRecCode(), true, 
                            PageRequest.of(0, Integer.MAX_VALUE))
                    .getContent();
            
            totalNotes += notes.size();
            
            for (NodeNotes note : notes) {
                if (note.getIsImportant()) importantNotes++;
                if ("Issue".equals(note.getNoteType())) issueNotes++;
                
                notesByType.merge(note.getNoteType(), 1, Integer::sum);
                uniqueContributors.add(note.getInsertUser());
            }
        }
        
        summary.put("projectId", projectId);
        summary.put("totalNotes", totalNotes);
        summary.put("importantNotes", importantNotes);
        summary.put("issueNotes", issueNotes);
        summary.put("notesByType", notesByType);
        summary.put("uniqueContributors", uniqueContributors.size());
        summary.put("averageNotesPerNode", projectNodes.isEmpty() ? 0 : 
                (double) totalNotes / projectNodes.size());
        
        return summary;
    }
    
    @Override
    public Map<String, Object> getNoteTrendAnalysis(String projectId, int days) {
        Map<String, Object> trends = new HashMap<>();
        
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        Map<LocalDate, Integer> dailyCounts = new HashMap<>();
        Map<String, Map<LocalDate, Integer>> typeBreakdown = new HashMap<>();
        
        for (TreeNodes node : projectNodes) {
            List<NodeNotes> notes = nodeNotesRepository
                    .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(node.getRecCode(), true, 
                            PageRequest.of(0, Integer.MAX_VALUE))
                    .getContent()
                    .stream()
                    .filter(note -> note.getInsertDate().isAfter(startDate))
                    .collect(Collectors.toList());
            
            for (NodeNotes note : notes) {
                LocalDate date = note.getInsertDate().toLocalDate();
                dailyCounts.merge(date, 1, Integer::sum);
                
                typeBreakdown.computeIfAbsent(note.getNoteType(), k -> new HashMap<>())
                        .merge(date, 1, Integer::sum);
            }
        }
        
        trends.put("dailyCounts", dailyCounts);
        trends.put("typeBreakdown", typeBreakdown);
        trends.put("periodDays", days);
        
        // Calculate average
        double avgPerDay = dailyCounts.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
        trends.put("averagePerDay", avgPerDay);
        
        return trends;
    }
    
    @Override
    public List<NodeNoteDTO> getCriticalNotes(String projectId) {
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        List<NodeNoteDTO> criticalNotes = new ArrayList<>();
        
        for (TreeNodes node : projectNodes) {
            List<NodeNotes> notes = nodeNotesRepository
                    .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(node.getRecCode(), true, 
                            PageRequest.of(0, Integer.MAX_VALUE))
                    .getContent()
                    .stream()
                    .filter(note -> note.getIsImportant() || "Issue".equals(note.getNoteType()))
                    .collect(Collectors.toList());
            
            criticalNotes.addAll(notes.stream()
                    .map(this::mapEntityToDto)
                    .collect(Collectors.toList()));
        }
        
        // Sort by date descending
        criticalNotes.sort((a, b) -> b.getInsertDate().compareTo(a.getInsertDate()));
        
        return criticalNotes;
    }
    
    // Validation
    @Override
    public boolean canUserEditNote(String noteId, String userId) {
        NodeNotes note = getNoteEntityById(noteId);
        
        // User can edit their own notes or if they are admin
        if (note.getInsertUser().equals(userId)) {
            return true;
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        return "Admin".equals(user.getUserRole());
    }
    
    @Override
    public boolean canUserDeleteNote(String noteId, String userId) {
        // Same rules as edit for now
        return canUserEditNote(noteId, userId);
    }
    
    @Override
    public List<String> validateNoteContent(String content) {
        List<String> errors = new ArrayList<>();
        
        if (content == null || content.trim().isEmpty()) {
            errors.add("Note content cannot be empty");
        }
        
        if (content != null && content.length() > MAX_NOTE_LENGTH) {
            errors.add("Note content exceeds maximum length of " + MAX_NOTE_LENGTH + " characters");
        }
        
        // Check for malicious content patterns
        if (content != null) {
            if (content.contains("<script>") || content.contains("javascript:")) {
                errors.add("Note content contains potentially malicious code");
            }
        }
        
        return errors;
    }
    
    // Helper methods
    private NodeNotes getNoteEntityById(String noteId) {
        return nodeNotesRepository.findById(noteId)
                .filter(NodeNotes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeNote", noteId));
    }
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
            	CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
                // HITS 20250827
                // return authentication.getName();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    private void addRepliesRecursively(String parentId, List<NodeNoteDTO> thread) {
        List<NodeNotes> replies = nodeNotesRepository
                .findByParentNoteRecCodeAndActiveFlagOrderByInsertDateAsc(parentId, true);
        
        for (NodeNotes reply : replies) {
            thread.add(mapEntityToDto(reply));
            addRepliesRecursively(reply.getRecCode(), thread);
        }
    }
    
    // Batch fetch user names for notes
    private void populateUserNames(List<NodeNotes> notes) {
        // Get all unique user IDs
        Set<String> userIds = notes.stream()
                .map(NodeNotes::getInsertUser)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        
        // Fetch all users in one query
        List<User> users = userRepository.findAllById(userIds);
        List<Stakeholders> stakeholders = stakeholderRepository.findAllById(userIds); // HITS: 2025.08.19
        Map<String, String> userIdToNameMap = users.stream()
                .collect(Collectors.toMap(User::getRecCode, User::getShortName));
        
        Map<String, String> stakeholderIdToNameMap = stakeholders.stream()
                .collect(Collectors.toMap(Stakeholders::getRecCode, Stakeholders::getCompanyAndContactPersonName)); // HITS: 2025.08.19
        
        // Populate user names
        notes.forEach(note -> {
            String userName = userIdToNameMap.get(note.getInsertUser());
            if (userName != null) {
                note.setInsertUserName(userName);
            }
        });
        
        // Populate stakeholder names
        // HITS: 2025.08.19
        notes.forEach(note -> {
        	if (note.getInsertUserName() == null) {
	            String userName = stakeholderIdToNameMap.get(note.getInsertUser());
	            if (userName != null) {
	                note.setInsertUserName(userName);
	            }
        	}
        });
    }
    
    private NodeNoteDTO mapEntityToDto(NodeNotes entity) {
    	// Populate insertUserName if not already set
    	// if (entity.getInsertUserName() == null && entity.getInsertUser() != null) {
        //    User user = userRepository.findById(entity.getInsertUser()).orElse(null);
        //    if (user != null) {
        //        entity.setInsertUserName(user.getShortName());
        //    }
        // }
        NodeNoteDTO dto = new NodeNoteDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode().getRecCode());
        dto.setNodeName(entity.getNode().getNodeName());
        dto.setNoteType(entity.getNoteType());
        dto.setSubject(entity.getSubject());
        dto.setNoteContent(entity.getNoteContent());
        dto.setIsImportant(entity.getIsImportant());
        dto.setIsPrivate(entity.getIsPrivate());
        dto.setParentNoteId(entity.getParentNote() != null ? entity.getParentNote().getRecCode() : null);
        dto.setAttachmentCount(entity.getAttachmentCount());
        dto.setinsertUser(entity.getInsertUser());
        dto.setInsertUserName(entity.getInsertUserName()); // Transient field in Entity
        dto.setFlagId(entity.getFlagId());
        dto.setNodeGalleryId(entity.getNodeGalleryId());
        
        // Reply count
        long replyCount = nodeNotesRepository.countByParentNoteRecCodeAndActiveFlag(entity.getRecCode(), true);
        dto.setReplyCount((int) replyCount);
        
        // Mentioned users
        List<MentionedUsers> mentions = mentionedUsersRepository
                .findByNodeNoteRecCodeAndActiveFlag(entity.getRecCode(), true);
        List<String> mentionedUserIds = mentions.stream()
                .map(m -> m.getMentionedUser().getRecCode())
                .collect(Collectors.toList());
        dto.setMentionedUserIds(mentionedUserIds);
        
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
}