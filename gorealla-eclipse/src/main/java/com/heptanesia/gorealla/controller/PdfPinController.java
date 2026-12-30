package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.pin.*;
import com.heptanesia.gorealla.dto.project.TreeNodeDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.PdfPinService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pdf-pins")
public class PdfPinController {
    
    private static final Logger logger = LoggerFactory.getLogger(PdfPinController.class);
    
    private final PdfPinService pdfPinService;
    private final ApiResponseBuilder responseBuilder;
    
    public PdfPinController(PdfPinService pdfPinService, ApiResponseBuilder responseBuilder) {
        this.pdfPinService = pdfPinService;
        this.responseBuilder = responseBuilder;
    }
    
    /**
     * Create a new pin
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PdfDocumentPinDTO>> createPin(
            @Valid @RequestBody CreatePinRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating pin for node gallery: {} at page: {}", 
                   Integer.valueOf(request.getPdfCoordinates().get("page").toString()));
        
        try {
            PdfDocumentPinDTO pin = pdfPinService.createPin(request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Pin created successfully", pin)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found during pin creation: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error during pin creation: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Business rule violation during pin creation: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating pin: ", e);
            throw new ServerErrorException("Failed to create pin");
        }
    }
    
    /**
     * Update an existing pin
     */
    @PutMapping("/{pinId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PdfDocumentPinDTO>> updatePin(
            @PathVariable String pinId,
            @Valid @RequestBody UpdatePinRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating pin: {}", pinId);
        
        try {
            PdfDocumentPinDTO pin = pdfPinService.updatePin(pinId, request);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pin updated successfully", pin)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Pin not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot update pin: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating pin: ", e);
            throw new ServerErrorException("Failed to update pin");
        }
    }
    
    /**
     * Get pin by ID
     */
    @GetMapping("/{pinId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PdfDocumentPinDTO>> getPinById(
            @PathVariable String pinId,
            HttpServletRequest request) {
        
        logger.info("Fetching pin: {}", pinId);
        
        try {
            PdfDocumentPinDTO pin = pdfPinService.getPinById(pinId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pin retrieved successfully", pin)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Pin not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching pin: ", e);
            throw new ServerErrorException("Failed to fetch pin");
        }
    }
    
    /**
     * Delete a pin
     */
    @DeleteMapping("/{pinId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deletePin(
            @PathVariable String pinId,
            HttpServletRequest request) {
        
        logger.info("Deleting pin: {}", pinId);
        
        try {
            pdfPinService.deletePin(pinId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pin deleted successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Pin not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete pin: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting pin: ", e);
            throw new ServerErrorException("Failed to delete pin");
        }
    }
    
    /**
     * Get all pins for a node gallery
     */
    @GetMapping("/gallery/{nodeGalleryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<PdfDocumentPinDTO>>> getPinsByNodeGallery(
            @PathVariable String nodeGalleryId,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching pins for node gallery: {}", nodeGalleryId);
        
        try {
            Page<PdfDocumentPinDTO> pins = pdfPinService.getPinsByNodeGallery(nodeGalleryId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pins retrieved successfully", pins)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching pins: ", e);
            throw new ServerErrorException("Failed to fetch pins");
        }
    }
    
    /**
     * Get pins for a specific page
     */
    @GetMapping("/gallery/{nodeGalleryId}/page/{pageNumber}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PdfDocumentPinDTO>>> getPinsByPage(
            @PathVariable String nodeGalleryId,
            @PathVariable Integer pageNumber,
            HttpServletRequest request) {
        
        logger.info("Fetching pins for node gallery: {} page: {}", nodeGalleryId, pageNumber);
        
        try {
            List<PdfDocumentPinDTO> pins = pdfPinService.getPinsByPageList(nodeGalleryId, pageNumber);
            
            return ResponseEntity.ok(
                responseBuilder.success("Page pins retrieved successfully", pins)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching page pins: ", e);
            throw new ServerErrorException("Failed to fetch page pins");
        }
    }
    
    /**
     * Search pins with filters
     */
    @PostMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<PdfDocumentPinDTO>>> searchPins(
            @Valid @RequestBody PinFilterRequest filterRequest,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching pins with filters for gallery: {}", filterRequest.getNodeGalleryId());
        
        try {
            Page<PdfDocumentPinDTO> pins = pdfPinService.getPinsWithFilters(filterRequest, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pin search completed successfully", pins)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error searching pins: ", e);
            throw new ServerErrorException("Failed to search pins");
        }
    }
    
    /**
     * Get pin statistics for a node gallery
     */
    @GetMapping("/gallery/{nodeGalleryId}/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPinStatistics(
            @PathVariable String nodeGalleryId,
            HttpServletRequest request) {
        
        logger.info("Fetching pin statistics for node gallery: {}", nodeGalleryId);
        
        try {
            Map<String, Object> statistics = Map.of(
                "byColor", pdfPinService.getPinCountByColor(nodeGalleryId),
                "byType", pdfPinService.getPinCountByType(nodeGalleryId),
                "byStatus", pdfPinService.getPinCountByStatus(nodeGalleryId),
                "byPage", pdfPinService.getPinCountByPage(nodeGalleryId)
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Pin statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching pin statistics: ", e);
            throw new ServerErrorException("Failed to fetch pin statistics");
        }
    }
    
    /**
     * Add note to a pin
     */
    @PostMapping("/{pinId}/notes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PdfPinNoteDTO>> addNoteToPin(
            @PathVariable String pinId,
            @Valid @RequestBody AddNoteRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Adding note to pin: {}", pinId);
        
        try {
            PdfPinNoteDTO note = pdfPinService.addNoteToPin(pinId, request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Note added successfully", note)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Pin not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error adding note: ", e);
            throw new ServerErrorException("Failed to add note");
        }
    }
    
    /**
     * Update a note
     */
    @PutMapping("/notes/{noteId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PdfPinNoteDTO>> updateNote(
            @PathVariable String noteId,
            @Valid @RequestBody UpdateNoteRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating note: {}", noteId);
        
        try {
            PdfPinNoteDTO note = pdfPinService.updateNote(noteId, request);
            
            return ResponseEntity.ok(
                responseBuilder.success("Note updated successfully", note)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Note not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot update note: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating note: ", e);
            throw new ServerErrorException("Failed to update note");
        }
    }
    
    /**
     * Get notes for a pin
     */
    @GetMapping("/{pinId}/notes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PdfPinNoteDTO>>> getNotesByPin(
            @PathVariable String pinId,
            HttpServletRequest request) {
        
        logger.info("Fetching notes for pin: {}", pinId);
        
        try {
            List<PdfPinNoteDTO> notes = pdfPinService.getNotesByPin(pinId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Notes retrieved successfully", notes)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching notes: ", e);
            throw new ServerErrorException("Failed to fetch notes");
        }
    }
    
    /**
     * Delete a note
     */
    @DeleteMapping("/notes/{noteId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteNote(
            @PathVariable String noteId,
            HttpServletRequest request) {
        
        logger.info("Deleting note: {}", noteId);
        
        try {
            pdfPinService.deleteNote(noteId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Note deleted successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Note not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete note: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting note: ", e);
            throw new ServerErrorException("Failed to delete note");
        }
    }
    
    /**
     * Get selectable nodes for pin-based status updates
     */
    @GetMapping("/gallery/{nodeGalleryId}/selectable-nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeDTO>>> getSelectableNodes(
            @PathVariable String nodeGalleryId,
            HttpServletRequest request) {
        
        logger.info("Fetching selectable nodes for gallery: {}", nodeGalleryId);
        
        try {
            List<TreeNodeDTO> nodes = pdfPinService.getSelectableNodes(nodeGalleryId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Selectable nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node gallery not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching selectable nodes: ", e);
            throw new ServerErrorException("Failed to fetch selectable nodes");
        }
    }
    
    /**
     * Bulk update pin status
     */
    @PutMapping("/bulk/status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> bulkUpdatePinStatus(
            @RequestParam List<String> pinIds,
            @RequestParam String status,
            HttpServletRequest request) {
        
        logger.info("Bulk updating status for {} pins to: {}", pinIds.size(), status);
        
        try {
            pdfPinService.bulkUpdatePinStatus(pinIds, status);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pin statuses updated successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error bulk updating pin status: ", e);
            throw new ServerErrorException("Failed to bulk update pin status");
        }
    }
    
    /**
     * Bulk update pin color
     */
    @PutMapping("/bulk/color")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> bulkUpdatePinColor(
            @RequestParam List<String> pinIds,
            @RequestParam String color,
            HttpServletRequest request) {
        
        logger.info("Bulk updating color for {} pins to: {}", pinIds.size(), color);
        
        try {
            pdfPinService.bulkUpdatePinColor(pinIds, color);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pin colors updated successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error bulk updating pin color: ", e);
            throw new ServerErrorException("Failed to bulk update pin color");
        }
    }
    
    /**
     * Bulk delete pins
     */
    @DeleteMapping("/bulk")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> bulkDeletePins(
            @RequestParam List<String> pinIds,
            HttpServletRequest request) {
        
        logger.info("Bulk deleting {} pins", pinIds.size());
        
        try {
            pdfPinService.bulkDeletePins(pinIds);
            
            return ResponseEntity.ok(
                responseBuilder.success("Pins deleted successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error bulk deleting pins: ", e);
            throw new ServerErrorException("Failed to bulk delete pins");
        }
    }
    
    /**
     * Check if user can edit pin
     */
    @GetMapping("/{pinId}/can-edit")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canEditPin(
            @PathVariable String pinId,
            HttpServletRequest request) {
        
        logger.info("Checking edit permission for pin: {}", pinId);
        
        try {
            // Get current user from security context
            String currentUserId = getCurrentUserId();
            boolean canEdit = pdfPinService.canUserEditPin(pinId, currentUserId);
            
            Map<String, Boolean> response = Map.of("canEdit", canEdit);
            
            return ResponseEntity.ok(
                responseBuilder.success("Edit permission check completed", response)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error checking edit permission: ", e);
            throw new ServerErrorException("Failed to check edit permission");
        }
    }
    
    /**
     * Check if user can delete pin
     */
    @GetMapping("/{pinId}/can-delete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeletePin(
            @PathVariable String pinId,
            HttpServletRequest request) {
        
        logger.info("Checking delete permission for pin: {}", pinId);
        
        try {
            String currentUserId = getCurrentUserId();
            boolean canDelete = pdfPinService.canUserDeletePin(pinId, currentUserId);
            
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            
            return ResponseEntity.ok(
                responseBuilder.success("Delete permission check completed", response)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error checking delete permission: ", e);
            throw new ServerErrorException("Failed to check delete permission");
        }
    }
    
    /**
     * Validate node gallery for pin creation
     */
    @GetMapping("/gallery/{nodeGalleryId}/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validateNodeGallery(
            @PathVariable String nodeGalleryId,
            HttpServletRequest request) {
        
        logger.info("Validating node gallery: {}", nodeGalleryId);
        
        try {
            boolean isValid = pdfPinService.isValidNodeGallery(nodeGalleryId);
            
            Map<String, Boolean> response = Map.of("isValid", isValid);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node gallery validation completed", response)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error validating node gallery: ", e);
            throw new ServerErrorException("Failed to validate node gallery");
        }
    }
    
    // Helper method to get current user ID
    private String getCurrentUserId() {
        try {
            return org.springframework.security.core.context.SecurityContextHolder
                    .getContext()
                    .getAuthentication()
                    .getName();
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
}