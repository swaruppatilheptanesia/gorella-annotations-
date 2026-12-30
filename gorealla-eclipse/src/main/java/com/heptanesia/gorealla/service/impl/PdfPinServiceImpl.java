package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.pin.*;
import com.heptanesia.gorealla.dto.project.TreeNodeDTO;
import com.heptanesia.gorealla.enums.PinColor;
import com.heptanesia.gorealla.enums.PinStatus;
import com.heptanesia.gorealla.enums.PinType;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.PdfPinService;
import com.heptanesia.gorealla.service.TreeNodeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PdfPinServiceImpl implements PdfPinService {
    
    private static final Logger logger = LoggerFactory.getLogger(PdfPinServiceImpl.class);
    
    @Autowired
    private PdfDocumentPinRepository pinRepository;
    
    @Autowired
    private PdfPinNoteRepository noteRepository;
    
    @Autowired
    private NodeGalleryRepository nodeGalleryRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TreeNodeService projectNodeService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // Pin Management
    @Override
    public PdfDocumentPinDTO createPin(CreatePinRequest request) {
        logger.info("Creating pin for node gallery: {}", request.getNodeGalleryId());
        
        // Validate node gallery exists
        NodeGallery nodeGallery = nodeGalleryRepository.findById(request.getNodeGalleryId())
                .filter(NodeGallery::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeGallery", request.getNodeGalleryId()));
        
        // Validate PDF coordinates
        if (!isValidPdfCoordinates(request.getPdfCoordinates(), request.getNodeGalleryId())) {
            throw new ValidationException("Invalid PDF coordinates");
        }
        
        // Validate affected node if specified
        TreeNodes affectedNode = null;
        if (request.getAffectedNodeId() != null) {
            affectedNode = projectNodesRepository.findById(request.getAffectedNodeId())
                    .filter(TreeNodes::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getAffectedNodeId()));
        }
        
        // Validate PDF coordinates
        if (!isValidPdfCoordinates(request.getPdfCoordinates(), request.getNodeGalleryId())) {
            throw new ValidationException("Invalid PDF coordinates");
        }
        
        // Get next display order
        Integer displayOrder = getNextDisplayOrder(request.getNodeGalleryId(), Integer.valueOf(request.getPdfCoordinates().get("page").toString()));
        
        // Create pin
        PdfDocumentPin pin = new PdfDocumentPin();
        pin.setNodeGallery(nodeGallery);
        pin.setPdfCoordinates(convertCoordinatesToJson(request.getPdfCoordinates()));
        pin.setPinColor(request.getPinColor());
        pin.setPinType(request.getPinType());
        pin.setPageNumber(Integer.valueOf(request.getPdfCoordinates().get("page").toString()));
        pin.setDisplayOrder(displayOrder);
        pin.setInsertUser(getCurrentUserId());
        
        // Set node status update fields
        if (request.getAffectedNodeId() != null) {
            pin.setAffectedNode(affectedNode);
            pin.setUpdateNodeStatus(request.getUpdateNodeStatus());
            
            // Set target status based on pin type if not specified
            String targetStatus = request.getTargetNodeStatus();
            if (targetStatus == null && request.getPinType().updatesNodeStatus()) {
                targetStatus = request.getPinType().getDefaultNodeStatus();
            }
            pin.setTargetNodeStatus(targetStatus);
        }
        
        PdfDocumentPin savedPin = pinRepository.save(pin);
        
        // Create initial note
        PdfPinNote initialNote = new PdfPinNote();
        initialNote.setPin(savedPin);
        initialNote.setNoteText(request.getNoteText());
        initialNote.setNoteOrder(1);
        initialNote.setInsertUser(getCurrentUserId());
        noteRepository.save(initialNote);
        
        // Update node status if requested
        if (Boolean.TRUE.equals(request.getUpdateNodeStatus()) && 
            request.getAffectedNodeId() != null && 
            request.getTargetNodeStatus() != null) {
            try {
                updateNodeStatus(request.getAffectedNodeId(), request.getTargetNodeStatus());
            } catch (Exception e) {
                logger.warn("Failed to update node status for node {}: {}", 
                           request.getAffectedNodeId(), e.getMessage());
            }
        }
        
        return mapPinToDto(savedPin);
    }
    
    @Override
    public PdfDocumentPinDTO updatePin(String pinId, UpdatePinRequest request) {
        logger.info("Updating pin: {}", pinId);
        
        PdfDocumentPin pin = getPinEntityById(pinId);
        
        // Check permissions
        if (!canUserEditPin(pinId, getCurrentUserId())) {
            throw new BusinessException("You don't have permission to edit this pin");
        }
        
        // Update fields if provided
        if (request.getPdfCoordinates() != null) {
            if (!isValidPdfCoordinates(request.getPdfCoordinates(), pin.getNodeGallery().getRecCode())) {
                throw new ValidationException("Invalid PDF coordinates");
            }
            pin.setPdfCoordinates(convertCoordinatesToJson(request.getPdfCoordinates()));
            pin.setPageNumber(Integer.valueOf(request.getPdfCoordinates().get("page").toString()));
        }
        
        if (request.getPinColor() != null) {
            pin.setPinColor(request.getPinColor());
        }
        
        if (request.getPinStatus() != null) {
            pin.setPinStatus(request.getPinStatus());
        }
        
        if (request.getPinType() != null) {
            pin.setPinType(request.getPinType());
        }
        
        // Update node status fields
        if (request.getAffectedNodeId() != null) {
            TreeNodes affectedNode = projectNodesRepository.findById(request.getAffectedNodeId())
                    .filter(TreeNodes::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getAffectedNodeId()));
            pin.setAffectedNode(affectedNode);
        }
        
        if (request.getUpdateNodeStatus() != null) {
            pin.setUpdateNodeStatus(request.getUpdateNodeStatus());
        }
        
        if (request.getTargetNodeStatus() != null) {
            pin.setTargetNodeStatus(request.getTargetNodeStatus());
        }
        
        pin.setUpdateUser(getCurrentUserId());
        PdfDocumentPin updatedPin = pinRepository.save(pin);
        
        return mapPinToDto(updatedPin);
    }
    
    @Override
    public PdfDocumentPinDTO getPinById(String pinId) {
        PdfDocumentPin pin = getPinEntityById(pinId);
        return mapPinToDto(pin);
    }
    
    @Override
    public void deletePin(String pinId) {
        logger.info("Deleting pin: {}", pinId);
        
        PdfDocumentPin pin = getPinEntityById(pinId);
        
        // Check permissions
        if (!canUserDeletePin(pinId, getCurrentUserId())) {
            throw new BusinessException("You don't have permission to delete this pin");
        }
        
        // Store info for renumbering
        String nodeGalleryId = pin.getNodeGallery().getRecCode();
        Integer pageNumber = pin.getPageNumber();
        Integer deletedOrder = pin.getDisplayOrder();
        
        // Soft delete the pin
        pin.setActiveFlag(false);
        pin.setUpdateUser(getCurrentUserId());
        pinRepository.save(pin);
        
        // Soft delete all notes
        List<PdfPinNote> notes = noteRepository.findByPinRecCodeAndActiveFlagOrderByNoteOrder(pinId, true);
        for (PdfPinNote note : notes) {
            note.setActiveFlag(false);
            note.setUpdateUser(getCurrentUserId());
            noteRepository.save(note);
        }
        
        // Renumber remaining pins
        renumberPinsAfterDeletion(nodeGalleryId, pageNumber, deletedOrder);
    }
    
    // Pin Queries
    @Override
    public Page<PdfDocumentPinDTO> getPinsByNodeGallery(String nodeGalleryId, Pageable pageable) {
        return pinRepository.findByNodeGalleryRecCodeAndActiveFlagOrderByDisplayOrder(
                nodeGalleryId, true, pageable)
                .map(this::mapPinToDto);
    }
    
    @Override
    public Page<PdfDocumentPinDTO> getPinsByPage(String nodeGalleryId, Integer pageNumber, Pageable pageable) {
        return pinRepository.findByNodeGalleryRecCodeAndPageNumberAndActiveFlagOrderByDisplayOrder(
                nodeGalleryId, pageNumber, true, pageable)
                .map(this::mapPinToDto);
    }
    
    @Override
    public List<PdfDocumentPinDTO> getPinsByPageList(String nodeGalleryId, Integer pageNumber) {
        return pinRepository.findByNodeGalleryRecCodeAndPageNumberAndActiveFlagOrderByDisplayOrder(
                nodeGalleryId, pageNumber, true)
                .stream()
                .map(this::mapPinToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<PdfDocumentPinDTO> getPinsWithFilters(PinFilterRequest filterRequest, Pageable pageable) {
        return pinRepository.findPinsWithFilters(
                filterRequest.getNodeGalleryId(),
                filterRequest.getPageNumber(),
                filterRequest.getPinColors(),
                filterRequest.getPinStatuses(),
                filterRequest.getPinTypes(),
                filterRequest.getUserIds(),
                filterRequest.getDateFrom(),
                filterRequest.getDateTo(),
                filterRequest.getAffectedNodeId(),
                filterRequest.getUpdateNodeStatus(),
                true,
                pageable)
                .map(this::mapPinToDto);
    }
    
    // Pin Statistics
    @Override
    public Map<String, Long> getPinCountByColor(String nodeGalleryId) {
        List<Object[]> counts = pinRepository.countByColorForNodeGallery(nodeGalleryId, true);
        return counts.stream()
                .collect(Collectors.toMap(
                        arr -> ((PinColor) arr[0]).name(),
                        arr -> (Long) arr[1]
                ));
    }
    
    @Override
    public Map<String, Long> getPinCountByType(String nodeGalleryId) {
        List<Object[]> counts = pinRepository.countByTypeForNodeGallery(nodeGalleryId, true);
        return counts.stream()
                .collect(Collectors.toMap(
                        arr -> ((PinType) arr[0]).name(),
                        arr -> (Long) arr[1]
                ));
    }
    
    @Override
    public Map<String, Long> getPinCountByStatus(String nodeGalleryId) {
        List<Object[]> counts = pinRepository.countByStatusForNodeGallery(nodeGalleryId, true);
        return counts.stream()
                .collect(Collectors.toMap(
                        arr -> ((PinStatus) arr[0]).name(),
                        arr -> (Long) arr[1]
                ));
    }
    
    @Override
    public Map<String, Long> getPinCountByPage(String nodeGalleryId) {
        List<Object[]> counts = pinRepository.countByPageForNodeGallery(nodeGalleryId, true);
        return counts.stream()
                .collect(Collectors.toMap(
                        arr -> "Page " + arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
    }
    
    // Note Management
    @Override
    public PdfPinNoteDTO addNoteToPin(String pinId, AddNoteRequest request) {
        logger.info("Adding note to pin: {}", pinId);
        
        PdfDocumentPin pin = getPinEntityById(pinId);
        
        // Mark all previous notes as non-editable
        noteRepository.markPreviousNotesAsNonEditable(pinId, true);
        
        // Get next note order
        Integer noteOrder = noteRepository.getMaxNoteOrderForPin(pinId, true) + 1;
        
        // Create new note
        PdfPinNote note = new PdfPinNote();
        note.setPin(pin);
        note.setNoteText(request.getNoteText());
        note.setNoteOrder(noteOrder);
        note.setInsertUser(getCurrentUserId());
        
        PdfPinNote savedNote = noteRepository.save(note);
        return mapNoteToDto(savedNote);
    }
    
    @Override
    public PdfPinNoteDTO updateNote(String noteId, UpdateNoteRequest request) {
        logger.info("Updating note: {}", noteId);
        
        PdfPinNote note = getNoteEntityById(noteId);
        
        // Check permissions
        if (!canUserEditNote(noteId, getCurrentUserId())) {
            throw new BusinessException("You don't have permission to edit this note or it's no longer editable");
        }
        
        note.setNoteText(request.getNoteText());
        note.setUpdateUser(getCurrentUserId());
        
        PdfPinNote updatedNote = noteRepository.save(note);
        return mapNoteToDto(updatedNote);
    }
    
    @Override
    public List<PdfPinNoteDTO> getNotesByPin(String pinId) {
        return noteRepository.findByPinRecCodeAndActiveFlagOrderByNoteOrder(pinId, true)
                .stream()
                .map(this::mapNoteToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void deleteNote(String noteId) {
        logger.info("Deleting note: {}", noteId);
        
        PdfPinNote note = getNoteEntityById(noteId);
        
        // Check permissions - only creator can delete their own notes
        if (!note.getInsertUser().equals(getCurrentUserId())) {
            throw new BusinessException("You can only delete your own notes");
        }
        
        // Soft delete
        note.setActiveFlag(false);
        note.setUpdateUser(getCurrentUserId());
        noteRepository.save(note);
    }
    
    // Node Status Integration
    @Override
    public List<TreeNodeDTO> getSelectableNodes(String nodeGalleryId) {
        logger.info("Getting selectable nodes for node gallery: {}", nodeGalleryId);
        
        // Get the node associated with this gallery
        NodeGallery nodeGallery = nodeGalleryRepository.findById(nodeGalleryId)
                .filter(NodeGallery::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeGallery", nodeGalleryId));
        
        String nodeId = nodeGallery.getNode().getRecCode();
        
        // Get the node and its children
        List<TreeNodeDTO> selectableNodes = new ArrayList<>();
        
        try {
            // Add the main node
            TreeNodeDTO mainNode = projectNodeService.getNodeById(nodeId);
            selectableNodes.add(mainNode);
            
            // Add child nodes
            List<TreeNodeDTO> children = projectNodeService.getNodeChildren(nodeId)
                    .stream()
                    .map(child -> {
                        try {
                            return projectNodeService.getNodeById(child.getRecCode());
                        } catch (Exception e) {
                            logger.warn("Failed to get child node details: {}", child.getRecCode());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            
            selectableNodes.addAll(children);
            
        } catch (Exception e) {
            logger.error("Error getting selectable nodes: ", e);
            throw new ServerErrorException("Failed to get selectable nodes");
        }
        
        return selectableNodes;
    }
    
    @Override
    public void updateNodeStatus(String nodeId, String status) {
        logger.info("Updating node status: {} to {}", nodeId, status);
        
        try {
            projectNodeService.updateNodeStatus(nodeId, status);
        } catch (Exception e) {
            logger.error("Failed to update node status: ", e);
            throw new BusinessException("Failed to update node status: " + e.getMessage());
        }
    }
    
    @Override
    public boolean canUpdateNodeStatus(String nodeId, String userId) {
        try {
            @SuppressWarnings("unused")
			TreeNodeDTO node = projectNodeService.getNodeById(nodeId);
            // Add your business logic for who can update node status
            return true; // For now, allow all authenticated users
        } catch (Exception e) {
            return false;
        }
    }
    
    // User Permissions
    @Override
    public boolean canUserEditPin(String pinId, String userId) {
        return pinRepository.isUserPinCreator(pinId, userId, true);
    }
    
    @Override
    public boolean canUserDeletePin(String pinId, String userId) {
        // Same as edit for now - only creator can delete
        return canUserEditPin(pinId, userId);
    }
    
    @Override
    public boolean canUserEditNote(String noteId, String userId) {
        return noteRepository.canUserEditNote(noteId, userId, true);
    }
    
    // Bulk Operations
    @Override
    public void bulkUpdatePinStatus(List<String> pinIds, String status) {
        logger.info("Bulk updating pin status for {} pins", pinIds.size());
        
        PinStatus pinStatus = PinStatus.fromString(status);
        
        for (String pinId : pinIds) {
            try {
                PdfDocumentPin pin = getPinEntityById(pinId);
                if (canUserEditPin(pinId, getCurrentUserId())) {
                    pin.setPinStatus(pinStatus);
                    pin.setUpdateUser(getCurrentUserId());
                    pinRepository.save(pin);
                }
            } catch (Exception e) {
                logger.warn("Failed to update pin {}: {}", pinId, e.getMessage());
            }
        }
    }
    
    @Override
    public void bulkDeletePins(List<String> pinIds) {
        logger.info("Bulk deleting {} pins", pinIds.size());
        
        for (String pinId : pinIds) {
            try {
                if (canUserDeletePin(pinId, getCurrentUserId())) {
                    deletePin(pinId);
                }
            } catch (Exception e) {
                logger.warn("Failed to delete pin {}: {}", pinId, e.getMessage());
            }
        }
    }
    
    @Override
    public void bulkUpdatePinColor(List<String> pinIds, String color) {
        logger.info("Bulk updating pin color for {} pins", pinIds.size());
        
        PinColor pinColor = PinColor.fromString(color);
        
        for (String pinId : pinIds) {
            try {
                PdfDocumentPin pin = getPinEntityById(pinId);
                if (canUserEditPin(pinId, getCurrentUserId())) {
                    pin.setPinColor(pinColor);
                    pin.setUpdateUser(getCurrentUserId());
                    pinRepository.save(pin);
                }
            } catch (Exception e) {
                logger.warn("Failed to update pin {}: {}", pinId, e.getMessage());
            }
        }
    }
    
    // Validation
    @Override
    public boolean isValidNodeGallery(String nodeGalleryId) {
        return nodeGalleryRepository.findById(nodeGalleryId)
                .map(NodeGallery::getActiveFlag)
                .orElse(false);
    }
    
    @Override
    public boolean isValidPdfCoordinates(Map<String, Object> coordinates, String nodeGalleryId) {
    	try {
            // Validate required fields exist
            if (!coordinates.containsKey("normalizedX") || !coordinates.containsKey("normalizedY")) {
                return false;
            }
            
            // Validate normalized coordinates are between 0 and 1
            BigDecimal normalizedX = new BigDecimal(coordinates.get("normalizedX").toString());
            BigDecimal normalizedY = new BigDecimal(coordinates.get("normalizedY").toString());
            
            if (normalizedX.compareTo(BigDecimal.ZERO) < 0 || 
                normalizedX.compareTo(BigDecimal.ONE) > 0 ||
                normalizedY.compareTo(BigDecimal.ZERO) < 0 || 
                normalizedY.compareTo(BigDecimal.ONE) > 0) {
                return false;
            }
            
            // Validate page number exists
            if (!coordinates.containsKey("page")) {
                return false;
            }
            
            Integer page = Integer.valueOf(coordinates.get("page").toString());
            if (page < 1) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            logger.error("Error validating coordinates: ", e);
            return false;
        }
    }
    
    // Utility Methods
    @Override
    public Integer getNextDisplayOrder(String nodeGalleryId, Integer pageNumber) {
        Integer maxOrder = pinRepository.getMaxDisplayOrderForPage(nodeGalleryId, pageNumber, true);
        return maxOrder + 1;
    }
    
    @Override
    public void renumberPinsAfterDeletion(String nodeGalleryId, Integer pageNumber, Integer deletedOrder) {
        pinRepository.renumberDisplayOrdersAfterDeletion(nodeGalleryId, pageNumber, deletedOrder, true);
    }
    
    // Helper Methods
    private PdfDocumentPin getPinEntityById(String pinId) {
        return pinRepository.findById(pinId)
                .filter(PdfDocumentPin::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("PdfDocumentPin", pinId));
    }
    
    private PdfPinNote getNoteEntityById(String noteId) {
        return noteRepository.findById(noteId)
                .filter(PdfPinNote::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("PdfPinNote", noteId));
    }
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    private String convertCoordinatesToJson(Map<String, Object> coordinates) {
    	try {
            // Store the entire JSON map without filtering
            return objectMapper.writeValueAsString(coordinates);
        } catch (JsonProcessingException e) {
            logger.error("Error converting coordinates to JSON: ", e);
            throw new ServerErrorException("Failed to process coordinates");
        }
        /* try {
            Map<String, Object> coordMap = new HashMap<>();
            
            // Canvas coordinates
            coordMap.put("canvasX", coordinates.getCanvasX());
            coordMap.put("canvasY", coordinates.getCanvasY());
            
            // Normalized coordinates (primary for accuracy)
            coordMap.put("normalizedX", coordinates.getNormalizedX());
            coordMap.put("normalizedY", coordinates.getNormalizedY());
            
            // Percentage coordinates
            coordMap.put("percentageX", coordinates.getPercentageX());
            coordMap.put("percentageY", coordinates.getPercentageY());
            
            // Page and context
            coordMap.put("page", coordinates.getPage());
            coordMap.put("imageWidth", coordinates.getImageWidth());
            coordMap.put("imageHeight", coordinates.getImageHeight());
            coordMap.put("zoomLevel", coordinates.getZoomLevel());
            
            return objectMapper.writeValueAsString(coordMap);
        } catch (JsonProcessingException e) {
            logger.error("Error converting coordinates to JSON: ", e);
            throw new ServerErrorException("Failed to process coordinates");
        } */
    }
    
    /* private PdfCoordinatesDTO convertJsonToCoordinates(String json) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> coordMap = objectMapper.readValue(json, Map.class);
            
            PdfCoordinatesDTO coords = new PdfCoordinatesDTO();
            
            // Canvas coordinates
            coords.setCanvasX(new BigDecimal(coordMap.get("canvasX").toString()));
            coords.setCanvasY(new BigDecimal(coordMap.get("canvasY").toString()));
            
            // Normalized coordinates
            coords.setNormalizedX(new BigDecimal(coordMap.get("normalizedX").toString()));
            coords.setNormalizedY(new BigDecimal(coordMap.get("normalizedY").toString()));
            
            // Percentage coordinates
            coords.setPercentageX(new BigDecimal(coordMap.get("percentageX").toString()));
            coords.setPercentageY(new BigDecimal(coordMap.get("percentageY").toString()));
            
            // Page and context
            coords.setPage(Integer.valueOf(coordMap.get("page").toString()));
            
            if (coordMap.get("imageWidth") != null) {
                coords.setImageWidth(Integer.valueOf(coordMap.get("imageWidth").toString()));
            }
            if (coordMap.get("imageHeight") != null) {
                coords.setImageHeight(Integer.valueOf(coordMap.get("imageHeight").toString()));
            }
            if (coordMap.get("zoomLevel") != null) {
                coords.setZoomLevel(new BigDecimal(coordMap.get("zoomLevel").toString()));
            }
            
            return coords;
        } catch (Exception e) {
            logger.error("Error converting JSON to coordinates: ", e);
            throw new ServerErrorException("Failed to process coordinates");
        }
    } */
    
    private Map<String, Object> convertJsonToCoordinatesMap(String json) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> coordMap = objectMapper.readValue(json, Map.class);
            return coordMap;  // ✅ Return the entire map without filtering
        } catch (Exception e) {
            logger.error("Error converting JSON to coordinates map: ", e);
            throw new ServerErrorException("Failed to process coordinates");
        }
    }
    
    private PdfDocumentPinDTO mapPinToDto(PdfDocumentPin pin) {
        PdfDocumentPinDTO dto = new PdfDocumentPinDTO();
        dto.setRecCode(pin.getRecCode());
        dto.setNodeGalleryId(pin.getNodeGallery().getRecCode());
        dto.setNodeGalleryFileName(pin.getNodeGallery().getFileName());
        dto.setNodeId(pin.getNodeGallery().getNode().getRecCode());
        dto.setNodeName(pin.getNodeGallery().getNode().getNodeName());
        dto.setPdfCoordinates(convertJsonToCoordinatesMap(pin.getPdfCoordinates()));
        dto.setPinColor(pin.getPinColor());
        dto.setPinStatus(pin.getPinStatus());
        dto.setPinType(pin.getPinType());
        dto.setPageNumber(pin.getPageNumber());
        dto.setDisplayOrder(pin.getDisplayOrder());
        
        // Node status fields
        if (pin.getAffectedNode() != null) {
            dto.setAffectedNodeId(pin.getAffectedNode().getRecCode());
            dto.setAffectedNodeName(pin.getAffectedNode().getNodeName());
        }
        dto.setUpdateNodeStatus(pin.getUpdateNodeStatus());
        dto.setTargetNodeStatus(pin.getTargetNodeStatus());
        
        // Notes
        List<PdfPinNoteDTO> notes = noteRepository.findByPinRecCodeAndActiveFlagOrderByNoteOrder(
                pin.getRecCode(), true)
                .stream()
                .map(this::mapNoteToDto)
                .collect(Collectors.toList());
        dto.setNotes(notes);
        dto.setNoteCount(notes.size());
        
        // Audit fields
        dto.setInsertUser(pin.getInsertUser());
        dto.setInsertDate(pin.getInsertDate());
        dto.setActiveFlag(pin.getActiveFlag());
        dto.setUpdateUser(pin.getUpdateUser());
        dto.setUpdateDate(pin.getUpdateDate());
        
        // User names
        userRepository.findById(pin.getInsertUser()).ifPresent(user -> 
                dto.setInsertUserName(user.getShortName()));
        if (pin.getUpdateUser() != null) {
            userRepository.findById(pin.getUpdateUser()).ifPresent(user -> 
                    dto.setUpdateUserName(user.getShortName()));
        }
        
        return dto;
    }
    
    private PdfPinNoteDTO mapNoteToDto(PdfPinNote note) {
        PdfPinNoteDTO dto = new PdfPinNoteDTO();
        dto.setRecCode(note.getRecCode());
        dto.setPinId(note.getPin().getRecCode());
        dto.setNoteText(note.getNoteText());
        dto.setNoteOrder(note.getNoteOrder());
        dto.setIsEditable(note.getIsEditable());
        
        // Audit fields
        dto.setInsertUser(note.getInsertUser());
        dto.setInsertDate(note.getInsertDate());
        dto.setActiveFlag(note.getActiveFlag());
        dto.setUpdateUser(note.getUpdateUser());
        dto.setUpdateDate(note.getUpdateDate());
        
        // User names
        userRepository.findById(note.getInsertUser()).ifPresent(user -> 
                dto.setInsertUserName(user.getShortName()));
        if (note.getUpdateUser() != null) {
            userRepository.findById(note.getUpdateUser()).ifPresent(user -> 
                    dto.setUpdateUserName(user.getShortName()));
        }
        
        return dto;
    }
}