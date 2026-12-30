package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.node.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.NoteService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notes")
public class NoteController {
    
    private static final Logger logger = LoggerFactory.getLogger(NoteController.class);
    
    private final NoteService noteService;
    private final ApiResponseBuilder responseBuilder;
    
    public NoteController(NoteService noteService, ApiResponseBuilder responseBuilder) {
        this.noteService = noteService;
        this.responseBuilder = responseBuilder;
    }
    
    /**
     * Create note
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeNoteDTO>> createNote(
            @Valid @RequestBody CreateNoteRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating note for node: {}", request.getNodeId());
        
        try {
            @SuppressWarnings("unused")
			String userId = authentication.getName();
            NodeNoteDTO note = noteService.createNote(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Note created successfully", note)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating note: ", e);
            throw new ServerErrorException("Failed to create note");
        }
    }
    
    /**
     * Get note by ID
     */
    @GetMapping("/{noteId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeNoteDTO>> getNoteById(
            @PathVariable String noteId,
            HttpServletRequest request) {
        
        logger.info("Fetching note: {}", noteId);
        
        try {
            NodeNoteDTO note = noteService.getNoteById(noteId);
            return ResponseEntity.ok(
                responseBuilder.success("Note retrieved successfully", note)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Note not found: {}", e.getMessage());
            throw e;
        } catch (AccessDeniedException e) {
            logger.error("Access denied: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching note: ", e);
            throw new ServerErrorException("Failed to fetch note");
        }
    }
    
    /**
     * Update note
     */
    @PutMapping("/{noteId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager') or @noteService.isNoteAuthor(#noteId, authentication.name)")
    public ResponseEntity<ApiResponse<NodeNoteDTO>> updateNote(
            @PathVariable String noteId,
            @Valid @RequestBody NodeNoteDTO noteDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating note: {}", noteId);
        
        try {
            NodeNoteDTO updated = noteService.updateNote(noteId, noteDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Note updated successfully", updated)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Note not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating note: ", e);
            throw new ServerErrorException("Failed to update note");
        }
    }
    
    /**
     * Delete note
     */
    @DeleteMapping("/{noteId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager') or @noteService.isNoteAuthor(#noteId, authentication.name)")
    public ResponseEntity<ApiResponse<Void>> deleteNote(
            @PathVariable String noteId,
            HttpServletRequest request) {
        
        logger.info("Deleting note: {}", noteId);
        
        try {
            noteService.deleteNote(noteId);
            return ResponseEntity.ok(
                responseBuilder.success("Note deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Note not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting note: ", e);
            throw new ServerErrorException("Failed to delete note");
        }
    }
    
    /**
     * Get notes for node
     */
    @GetMapping("/nodes/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> getNodeNotes(
            @PathVariable String nodeId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching notes for node: {}", nodeId);
        
        try {
            Page<NodeNoteDTO> notes = noteService.getNodeNotes(nodeId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Node notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node notes: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Get notes by type
     */
    @GetMapping("/nodes/{nodeId}/type/{noteType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> getNodeNotesByType(
            @PathVariable String nodeId,
            @PathVariable String noteType,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching {} notes for node: {}", noteType, nodeId);
        
        try {
            Page<NodeNoteDTO> notes = noteService.getNodeNotesByType(nodeId, noteType, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching notes by type: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Get important notes for node
     */
    @GetMapping("/nodes/{nodeId}/important")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeNoteDTO>>> getImportantNotes(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching important notes for node: {}", nodeId);
        
        try {
            List<NodeNoteDTO> notes = noteService.getImportantNotes(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Important notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching important notes: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Get public notes for node
     */
    @GetMapping("/nodes/{nodeId}/public")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> getPublicNotes(
            @PathVariable String nodeId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching public notes for node: {}", nodeId);
        
        try {
            Page<NodeNoteDTO> notes = noteService.getPublicNotes(nodeId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Public notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching public notes: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Get notes by author
     */
    @GetMapping("/author/{authorId}")
    @PreAuthorize("hasRole('Admin') or #authorId == authentication.name")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> getNotesByAuthor(
            @PathVariable String authorId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching notes by author: {}", authorId);
        
        try {
            Page<NodeNoteDTO> notes = noteService.getUserNotes(authorId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Author notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching notes by author: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Search notes
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> searchNotes(
            @RequestParam(required = false) String nodeId,
            @RequestParam String query,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching notes with query: {}", query);
        
        try {
            Page<NodeNoteDTO> notes = noteService.searchNotes(nodeId, query, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching notes: ", e);
            throw new ServerErrorException("Failed to search notes");
        }
    }
    
    /**
     * Get notes in date range
     */
    @GetMapping("/date-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> getNotesInDateRange(
            @RequestParam(required = false) String nodeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching notes between {} and {}", startDate, endDate);
        
        try {
            Page<NodeNoteDTO> notes = noteService.getNotesInDateRange(nodeId, startDate, endDate, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching notes in date range: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Get recent notes
     */
    @GetMapping("/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeNoteDTO>>> getRecentNotes(
            @RequestParam List<String> nodeIds,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching {} recent notes", limit);
        
        try {
            List<NodeNoteDTO> notes = noteService.getRecentNotesForNodes(nodeIds, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Recent notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent notes: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Toggle note importance
     */
    @PostMapping("/{noteId}/toggle-important")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager') or @noteService.isNoteAuthor(#noteId, authentication.name)")
    public ResponseEntity<ApiResponse<NodeNoteDTO>> toggleImportant(
            @PathVariable String noteId,
            HttpServletRequest request) {
        
        logger.info("Toggling importance for note: {}", noteId);
        
        try {
            // Get current note to check importance status
            NodeNoteDTO currentNote = noteService.getNoteById(noteId);
            
            if (Boolean.TRUE.equals(currentNote.getIsImportant())) {
                noteService.unmarkAsImportant(noteId);
            } else {
                noteService.markAsImportant(noteId);
            }
            
            // Get updated note
            NodeNoteDTO updated = noteService.getNoteById(noteId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Note importance toggled successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Note not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error toggling importance: ", e);
            throw new ServerErrorException("Failed to toggle importance");
        }
    }
    
    /**
     * Toggle note privacy
     */
    @PostMapping("/{noteId}/toggle-privacy")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager') or @noteService.isNoteAuthor(#noteId, authentication.name)")
    public ResponseEntity<ApiResponse<NodeNoteDTO>> togglePrivacy(
            @PathVariable String noteId,
            HttpServletRequest request) {
        
        logger.info("Toggling privacy for note: {}", noteId);
        
        try {
            // Get current note to check privacy status
            NodeNoteDTO currentNote = noteService.getNoteById(noteId);
            
            if (Boolean.TRUE.equals(currentNote.getIsPrivate())) {
                noteService.markAsPublic(noteId);
            } else {
                noteService.markAsPrivate(noteId);
            }
            
            // Get updated note
            NodeNoteDTO updated = noteService.getNoteById(noteId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Note privacy toggled successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Note not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error toggling privacy: ", e);
            throw new ServerErrorException("Failed to toggle privacy");
        }
    }
    
    /**
     * Get note statistics for node
     */
    @GetMapping("/nodes/{nodeId}/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNoteStatistics(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching note statistics for node: {}", nodeId);
        
        try {
            Map<String, Object> statistics = noteService.getNoteStatistics(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Note statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching note statistics: ", e);
            throw new ServerErrorException("Failed to fetch statistics");
        }
    }
    
    /**
     * Export notes
     */
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<NodeNoteDTO>>> exportNotes(
            @RequestParam String nodeId,
            HttpServletRequest request) {
        
        logger.info("Exporting notes for node: {}", nodeId);
        
        try {
            List<NodeNoteDTO> exportedNotes = noteService.exportNodeNotes(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Notes exported successfully", exportedNotes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error exporting notes: ", e);
            throw new ServerErrorException("Failed to export notes");
        }
    }
    
    /**
     * Get notes for gallery (paginated)
     */
    @GetMapping("/galleries/{nodeGalleryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> getGalleryNotes(
            @PathVariable String nodeGalleryId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching notes for gallery: {}", nodeGalleryId);
        
        try {
            Page<NodeNoteDTO> notes = noteService.getNodeGalleryNotes(nodeGalleryId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Gallery notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching gallery notes: ", e);
            throw new ServerErrorException("Failed to fetch gallery notes");
        }
    }

    /**
     * Get notes for gallery (list)
     */
    @GetMapping("/galleries/{nodeGalleryId}/list")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeNoteDTO>>> getGalleryNotesList(
            @PathVariable String nodeGalleryId,
            HttpServletRequest request) {
        
        logger.info("Fetching notes list for gallery: {}", nodeGalleryId);
        
        try {
            List<NodeNoteDTO> notes = noteService.getNodeGalleryNotesList(nodeGalleryId);
            return ResponseEntity.ok(
                responseBuilder.success("Gallery notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching gallery notes list: ", e);
            throw new ServerErrorException("Failed to fetch gallery notes");
        }
    }

    /**
     * Get notes for flag (paginated)
     */
    @GetMapping("/flags/{flagId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeNoteDTO>>> getFlagNotes(
            @PathVariable String flagId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching notes for flag: {}", flagId);
        
        try {
            Page<NodeNoteDTO> notes = noteService.getFlagNotes(flagId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Flag notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching flag notes: ", e);
            throw new ServerErrorException("Failed to fetch flag notes");
        }
    }

    /**
     * Get notes for flag (list)
     */
    @GetMapping("/flags/{flagId}/list")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeNoteDTO>>> getFlagNotesList(
            @PathVariable String flagId,
            HttpServletRequest request) {
        
        logger.info("Fetching notes list for flag: {}", flagId);
        
        try {
            List<NodeNoteDTO> notes = noteService.getFlagNotesList(flagId);
            return ResponseEntity.ok(
                responseBuilder.success("Flag notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching flag notes list: ", e);
            throw new ServerErrorException("Failed to fetch flag notes");
        }
    }

    /**
     * Count notes for node
     */
    @GetMapping("/nodes/{nodeId}/count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> countNodeNotes(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Counting notes for node: {}", nodeId);
        
        try {
            long count = noteService.countNodeNotes(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Note count retrieved successfully", count)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error counting node notes: ", e);
            throw new ServerErrorException("Failed to count notes");
        }
    }

    /**
     * Count notes for gallery
     */
    @GetMapping("/galleries/{nodeGalleryId}/count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> countGalleryNotes(
            @PathVariable String nodeGalleryId,
            HttpServletRequest request) {
        
        logger.info("Counting notes for gallery: {}", nodeGalleryId);
        
        try {
            long count = noteService.countNodeGalleryNotes(nodeGalleryId);
            return ResponseEntity.ok(
                responseBuilder.success("Gallery note count retrieved successfully", count)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error counting gallery notes: ", e);
            throw new ServerErrorException("Failed to count notes");
        }
    }

    /**
     * Count notes for flag
     */
    @GetMapping("/flags/{flagId}/count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> countFlagNotes(
            @PathVariable String flagId,
            HttpServletRequest request) {
        
        logger.info("Counting notes for flag: {}", flagId);
        
        try {
            long count = noteService.countFlagNotes(flagId);
            return ResponseEntity.ok(
                responseBuilder.success("Flag note count retrieved successfully", count)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error counting flag notes: ", e);
            throw new ServerErrorException("Failed to count notes");
        }
    }

    /**
     * Count notes by type for node
     */
    @GetMapping("/nodes/{nodeId}/count/type/{noteType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> countNodeNotesByType(
            @PathVariable String nodeId,
            @PathVariable String noteType,
            HttpServletRequest request) {
        
        logger.info("Counting {} notes for node: {}", noteType, nodeId);
        
        try {
            long count = noteService.countNodeNotesByType(nodeId, noteType);
            return ResponseEntity.ok(
                responseBuilder.success("Note count by type retrieved successfully", count)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error counting notes by type: ", e);
            throw new ServerErrorException("Failed to count notes");
        }
    }

    /**
     * Count important notes for node
     */
    @GetMapping("/nodes/{nodeId}/count/important")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> countImportantNotes(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Counting important notes for node: {}", nodeId);
        
        try {
            long count = noteService.countImportantNotes(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Important note count retrieved successfully", count)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error counting important notes: ", e);
            throw new ServerErrorException("Failed to count notes");
        }
    }
}