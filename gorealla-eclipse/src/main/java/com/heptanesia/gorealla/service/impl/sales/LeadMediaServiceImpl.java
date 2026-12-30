package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadMediaDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.LeadMedia;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadMediaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeadMediaServiceImpl implements LeadMediaService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadMediaServiceImpl.class);
    
    @Autowired
    private LeadMediaRepository leadMediaRepository;
    
    @Autowired
    private EventLeadsRepository eventLeadsRepository;
    
    @Autowired
    private LeadInteractionsRepository leadInteractionsRepository;
    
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
    
    @Override
    public LeadMediaDTO createLeadMedia(LeadMediaDTO leadMediaDTO) {
        logger.info("Creating new lead media for event lead: {}", leadMediaDTO.getEventLeadId());
        
        validateLeadMedia(leadMediaDTO);
        
        LeadMedia media = new LeadMedia();
        mapDtoToEntity(leadMediaDTO, media);
        media.setInsertUser(getCurrentUserId());
        
        LeadMedia savedMedia = leadMediaRepository.save(media);
        
        return mapEntityToDto(savedMedia);
    }
    
    @Override
    public LeadMediaDTO updateLeadMedia(String recCode, LeadMediaDTO leadMediaDTO) {
        logger.info("Updating lead media: {}", recCode);
        
        LeadMedia media = getLeadMediaEntityById(recCode);
        
        mapDtoToEntity(leadMediaDTO, media);
        media.setUpdateUser(getCurrentUserId());
        
        LeadMedia updatedMedia = leadMediaRepository.save(media);
        
        return mapEntityToDto(updatedMedia);
    }
    
    @Override
    public LeadMediaDTO getLeadMediaById(String recCode) {
        LeadMedia media = getLeadMediaEntityById(recCode);
        return mapEntityToDto(media);
    }
    
    @Override
    public Page<LeadMediaDTO> getAllLeadMedia(Pageable pageable) {
        return leadMediaRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteLeadMedia(String recCode, String userId) {
        logger.info("Deleting lead media: {}", recCode);
        
        LeadMedia media = getLeadMediaEntityById(recCode);
        media.setActiveFlag(false);
        media.setUpdateUser(userId);
        leadMediaRepository.save(media);
    }
    
    @Override
    public List<LeadMediaDTO> getMediaByEventLead(String eventLeadId) {
        return leadMediaRepository.findByEventLeadId(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadMediaDTO> getMediaByEventLead(String eventLeadId, Pageable pageable) {
        return leadMediaRepository.findByEventLeadIdAndActiveFlag(eventLeadId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    
    @Override
    public List<LeadMediaDTO> getContactCards(String eventLeadId) {
        return leadMediaRepository.findContactCards(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    
    
    
    // Helper methods
    
    private LeadMedia getLeadMediaEntityById(String recCode) {
        return leadMediaRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadMedia", recCode));
    }
    
    private void validateLeadMedia(LeadMediaDTO dto) {
        if (!eventLeadsRepository.existsById(dto.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", dto.getEventLeadId());
        }
        
        if (dto.getInteractionId() != null && !leadInteractionsRepository.existsById(dto.getInteractionId())) {
            throw new ResourceNotFoundException("LeadInteraction", dto.getInteractionId());
        }
    }
    
    private LeadMediaDTO mapEntityToDto(LeadMedia entity) {
        LeadMediaDTO dto = new LeadMediaDTO();
        
        // Basic fields
        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setInteractionId(entity.getInteractionId());
        dto.setMediaType(entity.getMediaType());
        dto.setMediaCategory(entity.getMediaCategory());
        
        // File information fields
        dto.setFileName(entity.getFileName());
        dto.setOriginalFileName(entity.getOriginalFileName());
        dto.setFilePath(entity.getFilePath());
        dto.setFileSize(entity.getFileSize());
        dto.setMimeType(entity.getMimeType());
        dto.setThumbnailPath(entity.getThumbnailPath());
        dto.setUploadedTimestamp(entity.getUploadedTimestamp());
        
        // Media metadata fields
        dto.setMediaDuration(entity.getMediaDuration());
        dto.setMediaDimensions(entity.getMediaDimensions());
        dto.setMediaMetadata(entity.getMediaMetadata());
        
        // OCR fields
        dto.setIsOCRProcessed(entity.getIsOCRProcessed());
        dto.setOcrProcessedDate(entity.getOcrProcessedDate());
        dto.setOcrStatus(entity.getOcrStatus());
        dto.setOcrConfidence(entity.getOcrConfidence());
        dto.setOcrExtractedData(entity.getOcrExtractedData());
        dto.setOcrRawText(entity.getOcrRawText());
        
        // Manual verification fields
        dto.setIsManuallyVerified(entity.getIsManuallyVerified());
        dto.setManualVerificationDate(entity.getManualVerificationDate());
        dto.setManualOverrideData(entity.getManualOverrideData());
        
        // Additional fields
        dto.setCaption(entity.getCaption());
        dto.setMediaNotes(entity.getMediaNotes());
        
        // Audit fields
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadMediaDTO dto, LeadMedia entity) {
        // Basic fields
        if (dto.getEventLeadId() != null) {
            entity.setEventLeadId(dto.getEventLeadId());
        }
        if (dto.getInteractionId() != null) {
            entity.setInteractionId(dto.getInteractionId());
        }
        if (dto.getMediaType() != null) {
            entity.setMediaType(dto.getMediaType());
        }
        if (dto.getMediaCategory() != null) {
            entity.setMediaCategory(dto.getMediaCategory());
        }
        
        // File information fields
        if (dto.getFileName() != null) {
            entity.setFileName(dto.getFileName());
        }
        if (dto.getOriginalFileName() != null) {
            entity.setOriginalFileName(dto.getOriginalFileName());
        }
        if (dto.getFilePath() != null) {
            entity.setFilePath(dto.getFilePath());
        }
        if (dto.getFileSize() != null) {
            entity.setFileSize(dto.getFileSize());
        }
        if (dto.getMimeType() != null) {
            entity.setMimeType(dto.getMimeType());
        }
        if (dto.getThumbnailPath() != null) {
            entity.setThumbnailPath(dto.getThumbnailPath());
        }
        if (dto.getUploadedTimestamp() != null) {
            entity.setUploadedTimestamp(dto.getUploadedTimestamp());
        }
        
        // Media metadata fields
        if (dto.getMediaDuration() != null) {
            entity.setMediaDuration(dto.getMediaDuration());
        }
        if (dto.getMediaDimensions() != null) {
            entity.setMediaDimensions(dto.getMediaDimensions());
        }
        if (dto.getMediaMetadata() != null) {
            entity.setMediaMetadata(dto.getMediaMetadata());
        }
        
        // OCR fields
        if (dto.getIsOCRProcessed() != null) {
            entity.setIsOCRProcessed(dto.getIsOCRProcessed());
        }
        if (dto.getOcrProcessedDate() != null) {
            entity.setOcrProcessedDate(dto.getOcrProcessedDate());
        }
        if (dto.getOcrStatus() != null) {
            entity.setOcrStatus(dto.getOcrStatus());
        }
        if (dto.getOcrConfidence() != null) {
            entity.setOcrConfidence(dto.getOcrConfidence());
        }
        if (dto.getOcrExtractedData() != null) {
            entity.setOcrExtractedData(dto.getOcrExtractedData());
        }
        if (dto.getOcrRawText() != null) {
            entity.setOcrRawText(dto.getOcrRawText());
        }
        
        // Manual verification fields
        if (dto.getIsManuallyVerified() != null) {
            entity.setIsManuallyVerified(dto.getIsManuallyVerified());
        }
        if (dto.getManualVerificationDate() != null) {
            entity.setManualVerificationDate(dto.getManualVerificationDate());
        }
        if (dto.getManualOverrideData() != null) {
            entity.setManualOverrideData(dto.getManualOverrideData());
        }
        
        // Additional fields
        if (dto.getCaption() != null) {
            entity.setCaption(dto.getCaption());
        }
        if (dto.getMediaNotes() != null) {
            entity.setMediaNotes(dto.getMediaNotes());
        }
    }

    @Override
    public List<LeadMediaDTO> getMediaByEventLeadAndType(String eventLeadId, String mediaType) {
        return leadMediaRepository.findByEventLeadIdAndMediaTypeAndActiveFlag(eventLeadId, mediaType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMediaDTO> getMediaByEventLeadAndCategory(String eventLeadId, String mediaCategory) {
        return leadMediaRepository.findByEventLeadIdAndMediaCategoryAndActiveFlag(eventLeadId, mediaCategory, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMediaDTO> getPendingOCRProcessing() {
        return leadMediaRepository.findPendingOCRProcessing(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMediaDTO> getMediaByOCRStatus(String ocrStatus) {
        return leadMediaRepository.findByOcrStatusAndActiveFlag(ocrStatus, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMediaDTO> getOCRProcessedMedia(String eventLeadId) {
        return leadMediaRepository.findOCRProcessed(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeadMediaDTO> getManuallyVerifiedMedia(String eventLeadId) {
        return leadMediaRepository.findManuallyVerified(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markOCRCompleted(String recCode) {
        LeadMedia media = getLeadMediaEntityById(recCode);
        media.setIsOCRProcessed(true);
        media.setOcrStatus("Completed");
        media.setOcrProcessedDate(LocalDateTime.now());
        media.setUpdateUser(getCurrentUserId());
        leadMediaRepository.save(media);
        logger.info("Marked media as OCR completed: {}", recCode);
    }

}