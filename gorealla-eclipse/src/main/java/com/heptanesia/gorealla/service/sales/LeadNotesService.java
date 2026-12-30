package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadNotesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LeadNotesService {
    
    // Basic CRUD operations
    LeadNotesDTO createLeadNote(LeadNotesDTO leadNotesDTO);
    LeadNotesDTO updateLeadNote(String recCode, LeadNotesDTO leadNotesDTO);
    LeadNotesDTO getLeadNoteById(String recCode);
    Page<LeadNotesDTO> getAllLeadNotes(Pageable pageable);
    void deleteLeadNote(String recCode, String userId);
    
    // Event lead queries
    List<LeadNotesDTO> getNotesByEventLead(String eventLeadId);
    Page<LeadNotesDTO> getNotesByEventLead(String eventLeadId, Pageable pageable);
    
    // Note type queries
    List<LeadNotesDTO> getNotesByEventLeadAndType(String eventLeadId, String noteType);
    
    // Category queries
    List<LeadNotesDTO> getNotesByEventLeadAndCategory(String eventLeadId, String noteCategory);
    
    // Audio notes queries
    List<LeadNotesDTO> getAudioNotes(String eventLeadId);
    
    // Text notes queries
    List<LeadNotesDTO> getTextNotes(String eventLeadId);
    
    // Important notes queries
    List<LeadNotesDTO> getImportantNotes(String eventLeadId);
    
    // AI analysis queries (IMPORTANT)
    List<LeadNotesDTO> getUnanalyzedNotes(String eventLeadId);
    List<LeadNotesDTO> getNotesWithSentiment(String eventLeadId);
    
    // Search queries
    List<LeadNotesDTO> searchNotes(String eventLeadId, String searchTerm);
}
