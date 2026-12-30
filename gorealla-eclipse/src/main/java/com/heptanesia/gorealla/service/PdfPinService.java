package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.pin.*;
import com.heptanesia.gorealla.dto.project.TreeNodeDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface PdfPinService {
    
    // Pin Management
    PdfDocumentPinDTO createPin(CreatePinRequest request);
    PdfDocumentPinDTO updatePin(String pinId, UpdatePinRequest request);
    PdfDocumentPinDTO getPinById(String pinId);
    void deletePin(String pinId);
    
    // Pin Queries
    Page<PdfDocumentPinDTO> getPinsByNodeGallery(String nodeGalleryId, Pageable pageable);
    Page<PdfDocumentPinDTO> getPinsByPage(String nodeGalleryId, Integer pageNumber, Pageable pageable);
    List<PdfDocumentPinDTO> getPinsByPageList(String nodeGalleryId, Integer pageNumber);
    Page<PdfDocumentPinDTO> getPinsWithFilters(PinFilterRequest filterRequest, Pageable pageable);
    
    // Pin Statistics
    Map<String, Long> getPinCountByColor(String nodeGalleryId);
    Map<String, Long> getPinCountByType(String nodeGalleryId);
    Map<String, Long> getPinCountByStatus(String nodeGalleryId);
    Map<String, Long> getPinCountByPage(String nodeGalleryId);
    
    // Note Management
    PdfPinNoteDTO addNoteToPin(String pinId, AddNoteRequest request);
    PdfPinNoteDTO updateNote(String noteId, UpdateNoteRequest request);
    List<PdfPinNoteDTO> getNotesByPin(String pinId);
    void deleteNote(String noteId);
    
    // Node Status Integration
    List<TreeNodeDTO> getSelectableNodes(String nodeGalleryId);
    void updateNodeStatus(String nodeId, String status);
    boolean canUpdateNodeStatus(String nodeId, String userId);
    
    // User Permissions
    boolean canUserEditPin(String pinId, String userId);
    boolean canUserDeletePin(String pinId, String userId);
    boolean canUserEditNote(String noteId, String userId);
    
    // Bulk Operations
    void bulkUpdatePinStatus(List<String> pinIds, String status);
    void bulkDeletePins(List<String> pinIds);
    void bulkUpdatePinColor(List<String> pinIds, String color);
    
    // Validation
    boolean isValidNodeGallery(String nodeGalleryId);
    boolean isValidPdfCoordinates(Map<String, Object> coordinates, String nodeGalleryId);
    
    // Utility Methods
    Integer getNextDisplayOrder(String nodeGalleryId, Integer pageNumber);
    void renumberPinsAfterDeletion(String nodeGalleryId, Integer pageNumber, Integer deletedOrder);
}