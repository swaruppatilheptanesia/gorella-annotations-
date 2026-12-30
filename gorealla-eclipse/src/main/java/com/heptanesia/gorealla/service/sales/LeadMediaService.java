package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadMediaDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LeadMediaService {
    
    // Basic CRUD operations
    LeadMediaDTO createLeadMedia(LeadMediaDTO leadMediaDTO);
    LeadMediaDTO updateLeadMedia(String recCode, LeadMediaDTO leadMediaDTO);
    LeadMediaDTO getLeadMediaById(String recCode);
    Page<LeadMediaDTO> getAllLeadMedia(Pageable pageable);
    void deleteLeadMedia(String recCode, String userId);
    
    // Event lead queries
    List<LeadMediaDTO> getMediaByEventLead(String eventLeadId);
    Page<LeadMediaDTO> getMediaByEventLead(String eventLeadId, Pageable pageable);
    
    // Media type queries
    List<LeadMediaDTO> getMediaByEventLeadAndType(String eventLeadId, String mediaType);
    
    // Category queries
    List<LeadMediaDTO> getMediaByEventLeadAndCategory(String eventLeadId, String mediaCategory);
    
    // OCR-specific queries (IMPORTANT)
    List<LeadMediaDTO> getContactCards(String eventLeadId);
    List<LeadMediaDTO> getPendingOCRProcessing();
    List<LeadMediaDTO> getMediaByOCRStatus(String ocrStatus);
    List<LeadMediaDTO> getOCRProcessedMedia(String eventLeadId);
    List<LeadMediaDTO> getManuallyVerifiedMedia(String eventLeadId);
    
    // Update operations
    void markOCRCompleted(String recCode);
}
