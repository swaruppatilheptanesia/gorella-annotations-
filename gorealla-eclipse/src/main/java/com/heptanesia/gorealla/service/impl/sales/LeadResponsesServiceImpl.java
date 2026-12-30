package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadResponsesDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.LeadResponses;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadResponsesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeadResponsesServiceImpl implements LeadResponsesService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadResponsesServiceImpl.class);
    
    @Autowired
    private LeadResponsesRepository leadResponsesRepository;
    
    @Autowired
    private EventLeadsRepository eventLeadsRepository;
    
    @Autowired
    private LeadInteractionsRepository leadInteractionsRepository;
    
    @Autowired
    private ChecklistQuestionsRepository checklistQuestionsRepository;
    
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
    public LeadResponsesDTO createLeadResponse(LeadResponsesDTO leadResponsesDTO) {
        logger.info("Creating new lead response for event lead: {}", leadResponsesDTO.getEventLeadId());
        
        validateLeadResponse(leadResponsesDTO);
        
        LeadResponses response = new LeadResponses();
        mapDtoToEntity(leadResponsesDTO, response);
        response.setInsertUser(getCurrentUserId());
        
        LeadResponses savedResponse = leadResponsesRepository.save(response);
        
        return mapEntityToDto(savedResponse);
    }
    
    @Override
    public LeadResponsesDTO updateLeadResponse(String recCode, LeadResponsesDTO leadResponsesDTO) {
        logger.info("Updating lead response: {}", recCode);
        
        LeadResponses response = getLeadResponseEntityById(recCode);
        
        mapDtoToEntity(leadResponsesDTO, response);
        response.setUpdateUser(getCurrentUserId());
        
        LeadResponses updatedResponse = leadResponsesRepository.save(response);
        
        return mapEntityToDto(updatedResponse);
    }
    
    @Override
    public LeadResponsesDTO getLeadResponseById(String recCode) {
        LeadResponses response = getLeadResponseEntityById(recCode);
        return mapEntityToDto(response);
    }
    
    @Override
    public void deleteLeadResponse(String recCode, String userId) {
        logger.info("Deleting lead response: {}", recCode);
        
        LeadResponses response = getLeadResponseEntityById(recCode);
        response.setActiveFlag(false);
        response.setUpdateUser(userId);
        leadResponsesRepository.save(response);
    }
    
    @Override
    public List<LeadResponsesDTO> getResponsesByEventLead(String eventLeadId) {
        return leadResponsesRepository.findByEventLeadId(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadResponsesDTO> getResponsesByInteraction(String interactionId) {
        return leadResponsesRepository.findByInteractionId(interactionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public LeadResponsesDTO getResponseByEventLeadAndQuestion(String eventLeadId, String questionId) {
        return leadResponsesRepository.findByEventLeadIdAndQuestionIdAndActiveFlag(eventLeadId, questionId, true)
                .map(this::mapEntityToDto)
                .orElse(null);
    }
    
    @Override
    public List<LeadResponsesDTO> getResponsesByQuestion(String questionId) {
        return leadResponsesRepository.findByQuestionIdAndActiveFlag(questionId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadResponsesDTO> getResponsesByEventLeadAndType(String eventLeadId, String responseType) {
        return leadResponsesRepository.findByEventLeadIdAndResponseTypeAndActiveFlag(eventLeadId, responseType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadResponsesDTO> getEditedResponses(String eventLeadId) {
        return leadResponsesRepository.findEditedResponses(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadResponsesDTO> getResponsesByEventLeadAndSource(String eventLeadId, String responseSource) {
        return leadResponsesRepository.findByEventLeadIdAndResponseSourceAndActiveFlag(eventLeadId, responseSource, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadResponsesDTO> getResponsesByEventLeadAndQuality(String eventLeadId, String responseQuality) {
        return leadResponsesRepository.findByEventLeadIdAndResponseQualityAndActiveFlag(eventLeadId, responseQuality, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countResponsesByEventLead(String eventLeadId) {
        return leadResponsesRepository.countByEventLeadIdAndActiveFlag(eventLeadId, true);
    }
    
    @Override
    public long countDistinctQuestionsAnswered(String eventLeadId) {
        return leadResponsesRepository.countDistinctQuestionsAnswered(eventLeadId, true);
    }
    
    // Helper methods
    
    private LeadResponses getLeadResponseEntityById(String recCode) {
        return leadResponsesRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadResponse", recCode));
    }
    
    private void validateLeadResponse(LeadResponsesDTO dto) {
        if (!eventLeadsRepository.existsById(dto.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", dto.getEventLeadId());
        }
        
        if (!leadInteractionsRepository.existsById(dto.getInteractionId())) {
            throw new ResourceNotFoundException("LeadInteraction", dto.getInteractionId());
        }
        
        if (!checklistQuestionsRepository.existsById(dto.getQuestionId())) {
            throw new ResourceNotFoundException("ChecklistQuestion", dto.getQuestionId());
        }
    }
    
    private LeadResponsesDTO mapEntityToDto(LeadResponses entity) {
        LeadResponsesDTO dto = new LeadResponsesDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setInteractionId(entity.getInteractionId());
        dto.setQuestionId(entity.getQuestionId());
        
        // Response fields - entity uses different names than DTO
        dto.setTextResponse(entity.getTextResponse());
        dto.setNumericResponse(entity.getNumericResponse());  // FIX: entity has numericResponse, not numberResponse
        dto.setDateResponse(entity.getDateResponse());
        dto.setSingleChoiceResponse(entity.getSingleChoiceResponse());  // FIX: entity has singleChoiceResponse, not choiceResponse
        dto.setMultipleChoiceResponse(entity.getMultipleChoiceResponse());  // FIX: add multipleChoiceResponse
        
        dto.setResponseType(entity.getResponseType());
        dto.setResponseSource(entity.getResponseSource());
        dto.setResponseTimestamp(entity.getResponseTimestamp());
        dto.setResponseDuration(entity.getResponseDuration());  // FIX: add responseDuration
        
        dto.setIsEdited(entity.getIsEdited());
        dto.setEditHistory(entity.getEditHistory());  // FIX: entity has editHistory, not originalResponse/editReason
        
        dto.setConfidenceScore(entity.getConfidenceScore());
        dto.setResponseQuality(entity.getResponseQuality());
        dto.setContributionToScore(entity.getContributionToScore());  // FIX: add contributionToScore
        
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Set question text from the relationship if available
        if (entity.getChecklistQuestion() != null) {
            dto.setQuestionText(entity.getChecklistQuestion().getQuestionText());
        }
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadResponsesDTO dto, LeadResponses entity) {
        if (dto.getEventLeadId() != null) entity.setEventLeadId(dto.getEventLeadId());
        if (dto.getInteractionId() != null) entity.setInteractionId(dto.getInteractionId());
        if (dto.getQuestionId() != null) entity.setQuestionId(dto.getQuestionId());
        
        // Response fields - entity uses different names than DTO
        if (dto.getTextResponse() != null) entity.setTextResponse(dto.getTextResponse());
        if (dto.getNumericResponse() != null) entity.setNumericResponse(dto.getNumericResponse());  // FIX: entity has numericResponse, not numberResponse
        if (dto.getDateResponse() != null) entity.setDateResponse(dto.getDateResponse());
        if (dto.getSingleChoiceResponse() != null) entity.setSingleChoiceResponse(dto.getSingleChoiceResponse());  // FIX: entity has singleChoiceResponse, not choiceResponse
        if (dto.getMultipleChoiceResponse() != null) entity.setMultipleChoiceResponse(dto.getMultipleChoiceResponse());  // FIX: add multipleChoiceResponse
        
        if (dto.getResponseType() != null) entity.setResponseType(dto.getResponseType());
        if (dto.getResponseSource() != null) entity.setResponseSource(dto.getResponseSource());
        if (dto.getResponseTimestamp() != null) entity.setResponseTimestamp(dto.getResponseTimestamp());
        if (dto.getResponseDuration() != null) entity.setResponseDuration(dto.getResponseDuration());  // FIX: add responseDuration
        
        if (dto.getIsEdited() != null) entity.setIsEdited(dto.getIsEdited());
        if (dto.getEditHistory() != null) entity.setEditHistory(dto.getEditHistory());  // FIX: entity has editHistory, not originalResponse/editReason
        
        if (dto.getConfidenceScore() != null) entity.setConfidenceScore(dto.getConfidenceScore());
        if (dto.getResponseQuality() != null) entity.setResponseQuality(dto.getResponseQuality());
        if (dto.getContributionToScore() != null) entity.setContributionToScore(dto.getContributionToScore());  // FIX: add contributionToScore
    }
}