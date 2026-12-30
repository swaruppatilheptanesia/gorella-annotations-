package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadAnalysisDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.LeadAnalysis;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadAnalysisService;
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
public class LeadAnalysisServiceImpl implements LeadAnalysisService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadAnalysisServiceImpl.class);
    
    @Autowired
    private LeadAnalysisRepository leadAnalysisRepository;
    
    @Autowired
    private EventLeadsRepository eventLeadsRepository;
    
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
    public LeadAnalysisDTO createLeadAnalysis(LeadAnalysisDTO leadAnalysisDTO) {
        logger.info("Creating new lead analysis for event lead: {}", leadAnalysisDTO.getEventLeadId());
        
        if (!eventLeadsRepository.existsById(leadAnalysisDTO.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", leadAnalysisDTO.getEventLeadId());
        }
        
        LeadAnalysis analysis = new LeadAnalysis();
        mapDtoToEntity(leadAnalysisDTO, analysis);
        analysis.setInsertUser(getCurrentUserId());
        
        LeadAnalysis savedAnalysis = leadAnalysisRepository.save(analysis);
        
        return mapEntityToDto(savedAnalysis);
    }
    
    @Override
    public LeadAnalysisDTO updateLeadAnalysis(String recCode, LeadAnalysisDTO leadAnalysisDTO) {
        logger.info("Updating lead analysis: {}", recCode);
        
        LeadAnalysis analysis = getLeadAnalysisEntityById(recCode);
        
        mapDtoToEntity(leadAnalysisDTO, analysis);
        analysis.setUpdateUser(getCurrentUserId());
        
        LeadAnalysis updatedAnalysis = leadAnalysisRepository.save(analysis);
        
        return mapEntityToDto(updatedAnalysis);
    }
    
    @Override
    public LeadAnalysisDTO getLeadAnalysisById(String recCode) {
        LeadAnalysis analysis = getLeadAnalysisEntityById(recCode);
        return mapEntityToDto(analysis);
    }
    
    @Override
    public void deleteLeadAnalysis(String recCode, String userId) {
        logger.info("Deleting lead analysis: {}", recCode);
        
        LeadAnalysis analysis = getLeadAnalysisEntityById(recCode);
        analysis.setActiveFlag(false);
        analysis.setUpdateUser(userId);
        leadAnalysisRepository.save(analysis);
    }
    
    @Override
    public List<LeadAnalysisDTO> getAnalysesByEventLead(String eventLeadId) {
        return leadAnalysisRepository.findByEventLeadId(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public LeadAnalysisDTO getLatestAnalysis(String eventLeadId) {
        return leadAnalysisRepository.findLatestAnalysis(eventLeadId, true)
                .map(this::mapEntityToDto)
                .orElse(null);
    }
    
    @Override
    public LeadAnalysisDTO getAnalysisByVersion(String eventLeadId, Integer analysisVersion) {
        return leadAnalysisRepository.findByEventLeadIdAndAnalysisVersionAndActiveFlag(
                eventLeadId, analysisVersion, true)
                .map(this::mapEntityToDto)
                .orElse(null);
    }
    
    @Override
    public List<LeadAnalysisDTO> getAnalysesByBuyingIntent(String buyingIntent) {
        return leadAnalysisRepository.findByBuyingIntentAndActiveFlag(buyingIntent, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Object[] getAnalysisSummary(String eventLeadId) {
        return leadAnalysisRepository.getAnalysisSummary(eventLeadId, true);
    }
    
    // Helper methods
    
    private LeadAnalysis getLeadAnalysisEntityById(String recCode) {
        return leadAnalysisRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadAnalysis", recCode));
    }
    
    private LeadAnalysisDTO mapEntityToDto(LeadAnalysis entity) {
        LeadAnalysisDTO dto = new LeadAnalysisDTO();
        
        // Basic fields
        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setAnalysisVersion(entity.getAnalysisVersion());
        dto.setAnalysisTimestamp(entity.getAnalysisTimestamp());
        
        // Temperature fields
        dto.setPreviousTemperatureCategory(entity.getPreviousTemperatureCategory());
        dto.setPreviousTemperatureScore(entity.getPreviousTemperatureScore());
        dto.setCurrentTemperatureCategory(entity.getCurrentTemperatureCategory());
        dto.setCurrentTemperatureScore(entity.getCurrentTemperatureScore());
        
        // Score fields
        dto.setChecklistScore(entity.getChecklistScore());
        dto.setConversationScore(entity.getConversationScore());
        dto.setNotesScore(entity.getNotesScore());
        dto.setBehavioralScore(entity.getBehavioralScore());
        dto.setWeightedScore(entity.getWeightedScore());
        dto.setAiConfidenceLevel(entity.getAiConfidenceLevel());
        
        // Signal fields (JSON)
        dto.setKeyPositiveSignals(entity.getKeyPositiveSignals());
        dto.setKeyNegativeSignals(entity.getKeyNegativeSignals());
        
        // Intent and prediction fields
        dto.setBuyingIntent(entity.getBuyingIntent());
        dto.setDecisionMakerLikelihood(entity.getDecisionMakerLikelihood());
        dto.setAiRecommendedActions(entity.getAiRecommendedActions());
        dto.setPredictedConversionProbability(entity.getPredictedConversionProbability());
        dto.setEstimatedDealValue(entity.getEstimatedDealValue());
        dto.setEstimatedClosingTimeline(entity.getEstimatedClosingTimeline());
        
        // Metadata fields
        dto.setTriggeredBy(entity.getTriggeredBy());
        dto.setTriggerDetails(entity.getTriggerDetails());
        dto.setProcessingDuration(entity.getProcessingDuration());
        dto.setAiModelVersion(entity.getAiModelVersion());
        dto.setDataPointsAnalyzed(entity.getDataPointsAnalyzed());
        
        // Audit fields
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadAnalysisDTO dto, LeadAnalysis entity) {
        // Basic fields
        if (dto.getEventLeadId() != null) {
            entity.setEventLeadId(dto.getEventLeadId());
        }
        if (dto.getAnalysisVersion() != null) {
            entity.setAnalysisVersion(dto.getAnalysisVersion());
        }
        if (dto.getAnalysisTimestamp() != null) {
            entity.setAnalysisTimestamp(dto.getAnalysisTimestamp());
        }
        
        // Temperature fields
        if (dto.getPreviousTemperatureCategory() != null) {
            entity.setPreviousTemperatureCategory(dto.getPreviousTemperatureCategory());
        }
        if (dto.getPreviousTemperatureScore() != null) {
            entity.setPreviousTemperatureScore(dto.getPreviousTemperatureScore());
        }
        if (dto.getCurrentTemperatureCategory() != null) {
            entity.setCurrentTemperatureCategory(dto.getCurrentTemperatureCategory());
        }
        if (dto.getCurrentTemperatureScore() != null) {
            entity.setCurrentTemperatureScore(dto.getCurrentTemperatureScore());
        }
        
        // Score fields
        if (dto.getChecklistScore() != null) {
            entity.setChecklistScore(dto.getChecklistScore());
        }
        if (dto.getConversationScore() != null) {
            entity.setConversationScore(dto.getConversationScore());
        }
        if (dto.getNotesScore() != null) {
            entity.setNotesScore(dto.getNotesScore());
        }
        if (dto.getBehavioralScore() != null) {
            entity.setBehavioralScore(dto.getBehavioralScore());
        }
        if (dto.getWeightedScore() != null) {
            entity.setWeightedScore(dto.getWeightedScore());
        }
        if (dto.getAiConfidenceLevel() != null) {
            entity.setAiConfidenceLevel(dto.getAiConfidenceLevel());
        }
        
        // Signal fields (JSON)
        if (dto.getKeyPositiveSignals() != null) {
            entity.setKeyPositiveSignals(dto.getKeyPositiveSignals());
        }
        if (dto.getKeyNegativeSignals() != null) {
            entity.setKeyNegativeSignals(dto.getKeyNegativeSignals());
        }
        
        // Intent and prediction fields
        if (dto.getBuyingIntent() != null) {
            entity.setBuyingIntent(dto.getBuyingIntent());
        }
        if (dto.getDecisionMakerLikelihood() != null) {
            entity.setDecisionMakerLikelihood(dto.getDecisionMakerLikelihood());
        }
        if (dto.getAiRecommendedActions() != null) {
            entity.setAiRecommendedActions(dto.getAiRecommendedActions());
        }
        if (dto.getPredictedConversionProbability() != null) {
            entity.setPredictedConversionProbability(dto.getPredictedConversionProbability());
        }
        if (dto.getEstimatedDealValue() != null) {
            entity.setEstimatedDealValue(dto.getEstimatedDealValue());
        }
        if (dto.getEstimatedClosingTimeline() != null) {
            entity.setEstimatedClosingTimeline(dto.getEstimatedClosingTimeline());
        }
        
        // Metadata fields
        if (dto.getTriggeredBy() != null) {
            entity.setTriggeredBy(dto.getTriggeredBy());
        }
        if (dto.getTriggerDetails() != null) {
            entity.setTriggerDetails(dto.getTriggerDetails());
        }
        if (dto.getProcessingDuration() != null) {
            entity.setProcessingDuration(dto.getProcessingDuration());
        }
        if (dto.getAiModelVersion() != null) {
            entity.setAiModelVersion(dto.getAiModelVersion());
        }
        if (dto.getDataPointsAnalyzed() != null) {
            entity.setDataPointsAnalyzed(dto.getDataPointsAnalyzed());
        }
    }
}