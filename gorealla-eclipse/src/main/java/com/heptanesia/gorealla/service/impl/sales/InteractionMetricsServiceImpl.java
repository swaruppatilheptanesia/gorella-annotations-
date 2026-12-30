package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.InteractionMetricsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.InteractionMetrics;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.InteractionMetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InteractionMetricsServiceImpl implements InteractionMetricsService {
    
    private static final Logger logger = LoggerFactory.getLogger(InteractionMetricsServiceImpl.class);
    
    @Autowired
    private InteractionMetricsRepository interactionMetricsRepository;
    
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
    public InteractionMetricsDTO createInteractionMetrics(InteractionMetricsDTO interactionMetricsDTO) {
        logger.info("Creating interaction metrics for interaction: {}", interactionMetricsDTO.getInteractionId());
        
        if (!leadInteractionsRepository.existsById(interactionMetricsDTO.getInteractionId())) {
            throw new ResourceNotFoundException("LeadInteraction", interactionMetricsDTO.getInteractionId());
        }
        
        InteractionMetrics metrics = new InteractionMetrics();
        mapDtoToEntity(interactionMetricsDTO, metrics);
        metrics.setInsertUser(getCurrentUserId());
        
        InteractionMetrics savedMetrics = interactionMetricsRepository.save(metrics);
        
        return mapEntityToDto(savedMetrics);
    }
    
    @Override
    public InteractionMetricsDTO updateInteractionMetrics(String recCode, InteractionMetricsDTO interactionMetricsDTO) {
        logger.info("Updating interaction metrics: {}", recCode);
        
        InteractionMetrics metrics = getInteractionMetricsEntityById(recCode);
        
        mapDtoToEntity(interactionMetricsDTO, metrics);
        metrics.setUpdateUser(getCurrentUserId());
        
        InteractionMetrics updatedMetrics = interactionMetricsRepository.save(metrics);
        
        return mapEntityToDto(updatedMetrics);
    }
    
    @Override
    public InteractionMetricsDTO getInteractionMetricsById(String recCode) {
        InteractionMetrics metrics = getInteractionMetricsEntityById(recCode);
        return mapEntityToDto(metrics);
    }
    

    
    @Override
    public void deleteInteractionMetrics(String recCode, String userId) {
        logger.info("Deleting interaction metrics: {}", recCode);
        
        InteractionMetrics metrics = getInteractionMetricsEntityById(recCode);
        metrics.setActiveFlag(false);
        metrics.setUpdateUser(userId);
        interactionMetricsRepository.save(metrics);
    }
    
    // Helper methods
    
    private InteractionMetrics getInteractionMetricsEntityById(String recCode) {
        return interactionMetricsRepository.findById(recCode)
                .orElseThrow(() -> new ResourceNotFoundException("InteractionMetrics", recCode));
    }
    
 // Replace the mapEntityToDto and mapDtoToEntity methods in InteractionMetricsServiceImpl

    private InteractionMetricsDTO mapEntityToDto(InteractionMetrics entity) {
        InteractionMetricsDTO dto = new InteractionMetricsDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setInteractionId(entity.getInteractionId());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setStartTimestamp(entity.getStartTimestamp());
        dto.setEndTimestamp(entity.getEndTimestamp());
        dto.setTotalDuration(entity.getTotalDuration());
        dto.setActiveDuration(entity.getActiveDuration());
        dto.setIdleDuration(entity.getIdleDuration());
        dto.setTimeToFirstQuestion(entity.getTimeToFirstQuestion());
        dto.setAverageTimePerQuestion(entity.getAverageTimePerQuestion());
        dto.setTotalMessages(entity.getTotalMessages());
        dto.setTeamMemberMessages(entity.getTeamMemberMessages());
        dto.setChatBotMessages(entity.getChatBotMessages());
        dto.setAverageResponseTime(entity.getAverageResponseTime());
        dto.setTotalQuestionsInChecklist(entity.getTotalQuestionsInChecklist());
        dto.setQuestionsAnswered(entity.getQuestionsAnswered());
        dto.setMandatoryQuestionsAsked(entity.getMandatoryQuestionsAsked());
        dto.setMandatoryQuestionsMissed(entity.getMandatoryQuestionsMissed());
        dto.setOptionalQuestionsAsked(entity.getOptionalQuestionsAsked());
        dto.setCompletionPercentage(entity.getCompletionPercentage());
        dto.setPhotosUploaded(entity.getPhotosUploaded());
        dto.setAudioNotesRecorded(entity.getAudioNotesRecorded());
        dto.setTextNotesCreated(entity.getTextNotesCreated());
        dto.setContactCardsScanned(entity.getContactCardsScanned());
        dto.setInteractionQuality(entity.getInteractionQuality());
        dto.setQualityScore(entity.getQualityScore());
        dto.setDataCompletenessScore(entity.getDataCompletenessScore());
        dto.setQuestionAnswerRatio(entity.getQuestionAnswerRatio());
        dto.setInteractionPauses(entity.getInteractionPauses());
        dto.setLongestPauseDuration(entity.getLongestPauseDuration());
        dto.setDeviceSwitches(entity.getDeviceSwitches());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }

    private void mapDtoToEntity(InteractionMetricsDTO dto, InteractionMetrics entity) {
        if (dto.getInteractionId() != null) entity.setInteractionId(dto.getInteractionId());
        if (dto.getEventLeadId() != null) entity.setEventLeadId(dto.getEventLeadId());
        if (dto.getStartTimestamp() != null) entity.setStartTimestamp(dto.getStartTimestamp());
        if (dto.getEndTimestamp() != null) entity.setEndTimestamp(dto.getEndTimestamp());
        if (dto.getTotalDuration() != null) entity.setTotalDuration(dto.getTotalDuration());
        if (dto.getActiveDuration() != null) entity.setActiveDuration(dto.getActiveDuration());
        if (dto.getIdleDuration() != null) entity.setIdleDuration(dto.getIdleDuration());
        if (dto.getTimeToFirstQuestion() != null) entity.setTimeToFirstQuestion(dto.getTimeToFirstQuestion());
        if (dto.getAverageTimePerQuestion() != null) entity.setAverageTimePerQuestion(dto.getAverageTimePerQuestion());
        if (dto.getTotalMessages() != null) entity.setTotalMessages(dto.getTotalMessages());
        if (dto.getTeamMemberMessages() != null) entity.setTeamMemberMessages(dto.getTeamMemberMessages());
        if (dto.getChatBotMessages() != null) entity.setChatBotMessages(dto.getChatBotMessages());
        if (dto.getAverageResponseTime() != null) entity.setAverageResponseTime(dto.getAverageResponseTime());
        if (dto.getTotalQuestionsInChecklist() != null) entity.setTotalQuestionsInChecklist(dto.getTotalQuestionsInChecklist());
        if (dto.getQuestionsAnswered() != null) entity.setQuestionsAnswered(dto.getQuestionsAnswered());
        if (dto.getMandatoryQuestionsAsked() != null) entity.setMandatoryQuestionsAsked(dto.getMandatoryQuestionsAsked());
        if (dto.getMandatoryQuestionsMissed() != null) entity.setMandatoryQuestionsMissed(dto.getMandatoryQuestionsMissed());
        if (dto.getOptionalQuestionsAsked() != null) entity.setOptionalQuestionsAsked(dto.getOptionalQuestionsAsked());
        if (dto.getCompletionPercentage() != null) entity.setCompletionPercentage(dto.getCompletionPercentage());
        if (dto.getPhotosUploaded() != null) entity.setPhotosUploaded(dto.getPhotosUploaded());
        if (dto.getAudioNotesRecorded() != null) entity.setAudioNotesRecorded(dto.getAudioNotesRecorded());
        if (dto.getTextNotesCreated() != null) entity.setTextNotesCreated(dto.getTextNotesCreated());
        if (dto.getContactCardsScanned() != null) entity.setContactCardsScanned(dto.getContactCardsScanned());
        if (dto.getInteractionQuality() != null) entity.setInteractionQuality(dto.getInteractionQuality());
        if (dto.getQualityScore() != null) entity.setQualityScore(dto.getQualityScore());
        if (dto.getDataCompletenessScore() != null) entity.setDataCompletenessScore(dto.getDataCompletenessScore());
        if (dto.getQuestionAnswerRatio() != null) entity.setQuestionAnswerRatio(dto.getQuestionAnswerRatio());
        if (dto.getInteractionPauses() != null) entity.setInteractionPauses(dto.getInteractionPauses());
        if (dto.getLongestPauseDuration() != null) entity.setLongestPauseDuration(dto.getLongestPauseDuration());
        if (dto.getDeviceSwitches() != null) entity.setDeviceSwitches(dto.getDeviceSwitches());
    }

	@Override
	public InteractionMetricsDTO getInteractionMetricsByInteraction(String interactionId) {
		// TODO Auto-generated method stub
		return null;
	}
}