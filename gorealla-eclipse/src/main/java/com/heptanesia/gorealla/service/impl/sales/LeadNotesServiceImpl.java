package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadNotesDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.LeadNotes;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadNotesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeadNotesServiceImpl implements LeadNotesService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadNotesServiceImpl.class);
    
    @Autowired
    private LeadNotesRepository leadNotesRepository;
    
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
    public LeadNotesDTO createLeadNote(LeadNotesDTO leadNotesDTO) {
        logger.info("Creating new lead note for event lead: {}", leadNotesDTO.getEventLeadId());
        
        validateLeadNote(leadNotesDTO);
        
        LeadNotes note = new LeadNotes();
        mapDtoToEntity(leadNotesDTO, note);
        note.setInsertUser(getCurrentUserId());
        
        LeadNotes savedNote = leadNotesRepository.save(note);
        
        return mapEntityToDto(savedNote);
    }
    
    @Override
    public LeadNotesDTO updateLeadNote(String recCode, LeadNotesDTO leadNotesDTO) {
        logger.info("Updating lead note: {}", recCode);
        
        LeadNotes note = getLeadNoteEntityById(recCode);
        
        mapDtoToEntity(leadNotesDTO, note);
        note.setUpdateUser(getCurrentUserId());
        
        LeadNotes updatedNote = leadNotesRepository.save(note);
        
        return mapEntityToDto(updatedNote);
    }
    
    @Override
    public LeadNotesDTO getLeadNoteById(String recCode) {
        LeadNotes note = getLeadNoteEntityById(recCode);
        return mapEntityToDto(note);
    }
    
    @Override
    public Page<LeadNotesDTO> getAllLeadNotes(Pageable pageable) {
        return leadNotesRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteLeadNote(String recCode, String userId) {
        logger.info("Deleting lead note: {}", recCode);
        
        LeadNotes note = getLeadNoteEntityById(recCode);
        note.setActiveFlag(false);
        note.setUpdateUser(userId);
        leadNotesRepository.save(note);
    }
    
    @Override
    public List<LeadNotesDTO> getNotesByEventLead(String eventLeadId) {
        return leadNotesRepository.findByEventLeadId(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadNotesDTO> getNotesByEventLead(String eventLeadId, Pageable pageable) {
        return leadNotesRepository.findByEventLeadIdAndActiveFlag(eventLeadId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<LeadNotesDTO> getNotesByEventLeadAndType(String eventLeadId, String noteType) {
        return leadNotesRepository.findByEventLeadIdAndNoteTypeAndActiveFlag(eventLeadId, noteType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadNotesDTO> getNotesByEventLeadAndCategory(String eventLeadId, String noteCategory) {
        return leadNotesRepository.findByEventLeadIdAndNoteCategoryAndActiveFlag(eventLeadId, noteCategory, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadNotesDTO> getAudioNotes(String eventLeadId) {
        return leadNotesRepository.findByEventLeadIdAndNoteTypeAndActiveFlag(eventLeadId, "Audio", true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadNotesDTO> getTextNotes(String eventLeadId) {
        return leadNotesRepository.findByEventLeadIdAndNoteTypeAndActiveFlag(eventLeadId, "Text", true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadNotesDTO> getImportantNotes(String eventLeadId) {
        // FIX: Use findImportantNotes instead of findByEventLeadIdAndIsImportantAndActiveFlag
        return leadNotesRepository.findImportantNotes(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadNotesDTO> getUnanalyzedNotes(String eventLeadId) {
        // FIX: Use findUnanalyzedNotes instead of findPendingAIAnalysis
        return leadNotesRepository.findUnanalyzedNotes(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadNotesDTO> getNotesWithSentiment(String eventLeadId) {
        // FIX: Use findNotesWithSentiment instead of findAIAnalyzedNotes
        return leadNotesRepository.findNotesWithSentiment(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadNotesDTO> searchNotes(String eventLeadId, String searchTerm) {
        return leadNotesRepository.searchNotes(eventLeadId, searchTerm, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Helper methods
    
    private LeadNotes getLeadNoteEntityById(String recCode) {
        return leadNotesRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadNote", recCode));
    }
    
    private void validateLeadNote(LeadNotesDTO dto) {
        if (!eventLeadsRepository.existsById(dto.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", dto.getEventLeadId());
        }
        
        if (dto.getInteractionId() != null && !leadInteractionsRepository.existsById(dto.getInteractionId())) {
            throw new ResourceNotFoundException("LeadInteraction", dto.getInteractionId());
        }
    }
    
    private LeadNotesDTO mapEntityToDto(LeadNotes entity) {
        LeadNotesDTO dto = new LeadNotesDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setInteractionId(entity.getInteractionId());
        dto.setNoteType(entity.getNoteType());
        dto.setNoteCategory(entity.getNoteCategory());
        dto.setNoteTimestamp(entity.getNoteTimestamp());
        dto.setNoteText(entity.getNoteText());
        
        // FIX: Use audioPath instead of audioUrl
        dto.setAudioPath(entity.getAudioPath());
        dto.setAudioDuration(entity.getAudioDuration());
        
        // FIX: Use audioTranscription instead of transcriptionText
        dto.setAudioTranscription(entity.getAudioTranscription());
        dto.setTranscriptionConfidence(entity.getTranscriptionConfidence());
        
        dto.setIsPrivate(entity.getIsPrivate());
        dto.setIsImportant(entity.getIsImportant());
        dto.setIsAnalyzedByAI(entity.getIsAnalyzedByAI());
        
        // FIX: Use aiSentimentScore instead of AISentimentScore
        dto.setAiSentimentScore(entity.getAiSentimentScore());
        dto.setAiKeyInsights(entity.getAiKeyInsights());
        dto.setAiBuyingSignals(entity.getAiBuyingSignals());
        dto.setAiPainPoints(entity.getAiPainPoints());
        
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadNotesDTO dto, LeadNotes entity) {
        if (dto.getEventLeadId() != null) entity.setEventLeadId(dto.getEventLeadId());
        if (dto.getInteractionId() != null) entity.setInteractionId(dto.getInteractionId());
        if (dto.getNoteType() != null) entity.setNoteType(dto.getNoteType());
        if (dto.getNoteCategory() != null) entity.setNoteCategory(dto.getNoteCategory());
        if (dto.getNoteTimestamp() != null) entity.setNoteTimestamp(dto.getNoteTimestamp());
        if (dto.getNoteText() != null) entity.setNoteText(dto.getNoteText());
        
        // FIX: Use audioPath instead of audioUrl
        if (dto.getAudioPath() != null) entity.setAudioPath(dto.getAudioPath());
        if (dto.getAudioDuration() != null) entity.setAudioDuration(dto.getAudioDuration());
        
        // FIX: Use audioTranscription instead of transcriptionText
        if (dto.getAudioTranscription() != null) entity.setAudioTranscription(dto.getAudioTranscription());
        if (dto.getTranscriptionConfidence() != null) entity.setTranscriptionConfidence(dto.getTranscriptionConfidence());
        
        if (dto.getIsPrivate() != null) entity.setIsPrivate(dto.getIsPrivate());
        if (dto.getIsImportant() != null) entity.setIsImportant(dto.getIsImportant());
        if (dto.getIsAnalyzedByAI() != null) entity.setIsAnalyzedByAI(dto.getIsAnalyzedByAI());
        
        // FIX: Use aiSentimentScore instead of AISentimentScore
        if (dto.getAiSentimentScore() != null) entity.setAiSentimentScore(dto.getAiSentimentScore());
        if (dto.getAiKeyInsights() != null) entity.setAiKeyInsights(dto.getAiKeyInsights());
        if (dto.getAiBuyingSignals() != null) entity.setAiBuyingSignals(dto.getAiBuyingSignals());
        if (dto.getAiPainPoints() != null) entity.setAiPainPoints(dto.getAiPainPoints());
    }
}