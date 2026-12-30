package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.TeamMemberPerformanceDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.TeamMemberPerformance;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.TeamMemberPerformanceService;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TeamMemberPerformanceServiceImpl implements TeamMemberPerformanceService {
    
    private static final Logger logger = LoggerFactory.getLogger(TeamMemberPerformanceServiceImpl.class);
    
    @Autowired
    private TeamMemberPerformanceRepository teamMemberPerformanceRepository;
    
    @Autowired
    private EventsRepository eventsRepository;
    
    @Autowired
    private EventTeamsRepository eventTeamsRepository;
    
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
    public TeamMemberPerformanceDTO createTeamMemberPerformance(TeamMemberPerformanceDTO performanceDTO) {
        logger.info("Creating performance record for event team: {}", performanceDTO.getEventTeamId());
        
        validatePerformance(performanceDTO);
        
        TeamMemberPerformance performance = new TeamMemberPerformance();
        mapDtoToEntity(performanceDTO, performance);
        performance.setInsertUser(getCurrentUserId());
        
        TeamMemberPerformance savedPerformance = teamMemberPerformanceRepository.save(performance);
        
        return mapEntityToDto(savedPerformance);
    }
    
    @Override
    public TeamMemberPerformanceDTO updateTeamMemberPerformance(String recCode, TeamMemberPerformanceDTO performanceDTO) {
        logger.info("Updating performance record: {}", recCode);
        
        TeamMemberPerformance performance = getPerformanceEntityById(recCode);
        
        mapDtoToEntity(performanceDTO, performance);
        performance.setUpdateUser(getCurrentUserId());
        
        TeamMemberPerformance updatedPerformance = teamMemberPerformanceRepository.save(performance);
        
        return mapEntityToDto(updatedPerformance);
    }
    
    @Override
    public TeamMemberPerformanceDTO getTeamMemberPerformanceById(String recCode) {
        TeamMemberPerformance performance = getPerformanceEntityById(recCode);
        return mapEntityToDto(performance);
    }
    
    @Override
    public void deleteTeamMemberPerformance(String recCode, String userId) {
        logger.info("Deleting performance record: {}", recCode);
        
        TeamMemberPerformance performance = getPerformanceEntityById(recCode);
        performance.setActiveFlag(false);
        performance.setUpdateUser(userId);
        teamMemberPerformanceRepository.save(performance);
    }
    

    
    // Helper methods
    
    private TeamMemberPerformance getPerformanceEntityById(String recCode) {
        return teamMemberPerformanceRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("TeamMemberPerformance", recCode));
    }
    
    private void validatePerformance(TeamMemberPerformanceDTO dto) {
        if (!eventsRepository.existsById(dto.getEventId())) {
            throw new ResourceNotFoundException("Event", dto.getEventId());
        }
        
        if (!eventTeamsRepository.existsById(dto.getEventTeamId())) {
            throw new ResourceNotFoundException("EventTeam", dto.getEventTeamId());
        }
    }
    
    private TeamMemberPerformanceDTO mapEntityToDto(TeamMemberPerformance entity) {
        TeamMemberPerformanceDTO dto = new TeamMemberPerformanceDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventId(entity.getEventId());
        dto.setEventTeamId(entity.getEventTeamId());
        dto.setPeriodType(entity.getPeriodType());
        dto.setPeriodStartDate(entity.getPeriodStartDate());
        dto.setPeriodEndDate(entity.getPeriodEndDate());
//        dto.setTotalLeads(entity.getTotalLeads());
        dto.setHotLeads(entity.getHotLeads());
        dto.setWarmLeads(entity.getWarmLeads());
        dto.setColdLeads(entity.getColdLeads());
        dto.setConvertedLeads(entity.getConvertedLeads());
        dto.setHotLeadRate(entity.getHotLeadRate());
        dto.setConversionRate(entity.getConversionRate());
        dto.setTotalInteractions(entity.getTotalInteractions());
        dto.setAverageInteractionDuration(entity.getAverageInteractionDuration());
        dto.setTotalInteractionTime(entity.getTotalInteractionTime());
        dto.setCompletedInteractions(entity.getCompletedInteractions());
        dto.setAbandonedInteractions(entity.getAbandonedInteractions());
        dto.setAverageChecklistCompletion(entity.getAverageChecklistCompletion());
        dto.setMandatoryQuestionsMissed(entity.getMandatoryQuestionsMissed());
        dto.setAverageQuestionsAnswered(entity.getAverageQuestionsAnswered());
        dto.setAverageLeadQualityScore(entity.getAverageLeadQualityScore());
        dto.setHighQualityInteractions(entity.getHighQualityInteractions());
        dto.setMediaUploadCount(entity.getMediaUploadCount());
        dto.setNotesCreatedCount(entity.getNotesCreatedCount());
        dto.setAverageTimeToFirstContact(entity.getAverageTimeToFirstContact());
        dto.setAverageTimeToComplete(entity.getAverageTimeToComplete());
        dto.setActiveHoursLogged(entity.getActiveHoursLogged());
        dto.setRankInEvent(entity.getRankInEvent());
        dto.setPerformanceRating(entity.getPerformanceRating());
        dto.setTargetLeads(entity.getTargetLeads());
        dto.setLeadsVariance(entity.getLeadsVariance());
        dto.setTargetQualityScore(entity.getTargetQualityScore());
        dto.setQualityScoreVariance(entity.getQualityScoreVariance());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(TeamMemberPerformanceDTO dto, TeamMemberPerformance entity) {
        if (dto.getEventId() != null) entity.setEventId(dto.getEventId());
        if (dto.getEventTeamId() != null) entity.setEventTeamId(dto.getEventTeamId());
        if (dto.getPeriodType() != null) entity.setPeriodType(dto.getPeriodType());
        if (dto.getPeriodStartDate() != null) entity.setPeriodStartDate(dto.getPeriodStartDate());
        if (dto.getPeriodEndDate() != null) entity.setPeriodEndDate(dto.getPeriodEndDate());
//        if (dto.getTotalLeads() != null) entity.setTotalLeads(dto.getTotalLeads());
        if (dto.getHotLeads() != null) entity.setHotLeads(dto.getHotLeads());
        if (dto.getWarmLeads() != null) entity.setWarmLeads(dto.getWarmLeads());
        if (dto.getColdLeads() != null) entity.setColdLeads(dto.getColdLeads());
        if (dto.getConvertedLeads() != null) entity.setConvertedLeads(dto.getConvertedLeads());
        if (dto.getHotLeadRate() != null) entity.setHotLeadRate(dto.getHotLeadRate());
        if (dto.getConversionRate() != null) entity.setConversionRate(dto.getConversionRate());
        if (dto.getTotalInteractions() != null) entity.setTotalInteractions(dto.getTotalInteractions());
        if (dto.getAverageInteractionDuration() != null) entity.setAverageInteractionDuration(dto.getAverageInteractionDuration());
        if (dto.getTotalInteractionTime() != null) entity.setTotalInteractionTime(dto.getTotalInteractionTime());
        if (dto.getCompletedInteractions() != null) entity.setCompletedInteractions(dto.getCompletedInteractions());
        if (dto.getAbandonedInteractions() != null) entity.setAbandonedInteractions(dto.getAbandonedInteractions());
        if (dto.getAverageChecklistCompletion() != null) entity.setAverageChecklistCompletion(dto.getAverageChecklistCompletion());
        if (dto.getMandatoryQuestionsMissed() != null) entity.setMandatoryQuestionsMissed(dto.getMandatoryQuestionsMissed());
        if (dto.getAverageQuestionsAnswered() != null) entity.setAverageQuestionsAnswered(dto.getAverageQuestionsAnswered());
        if (dto.getAverageLeadQualityScore() != null) entity.setAverageLeadQualityScore(dto.getAverageLeadQualityScore());
        if (dto.getHighQualityInteractions() != null) entity.setHighQualityInteractions(dto.getHighQualityInteractions());
        if (dto.getMediaUploadCount() != null) entity.setMediaUploadCount(dto.getMediaUploadCount());
        if (dto.getNotesCreatedCount() != null) entity.setNotesCreatedCount(dto.getNotesCreatedCount());
        if (dto.getAverageTimeToFirstContact() != null) entity.setAverageTimeToFirstContact(dto.getAverageTimeToFirstContact());
        if (dto.getAverageTimeToComplete() != null) entity.setAverageTimeToComplete(dto.getAverageTimeToComplete());
        if (dto.getActiveHoursLogged() != null) entity.setActiveHoursLogged(dto.getActiveHoursLogged());
        if (dto.getRankInEvent() != null) entity.setRankInEvent(dto.getRankInEvent());
        if (dto.getPerformanceRating() != null) entity.setPerformanceRating(dto.getPerformanceRating());
        if (dto.getTargetLeads() != null) entity.setTargetLeads(dto.getTargetLeads());
        if (dto.getLeadsVariance() != null) entity.setLeadsVariance(dto.getLeadsVariance());
        if (dto.getTargetQualityScore() != null) entity.setTargetQualityScore(dto.getTargetQualityScore());
        if (dto.getQualityScoreVariance() != null) entity.setQualityScoreVariance(dto.getQualityScoreVariance());
    }

	@Override
	public List<TeamMemberPerformanceDTO> getPerformanceByEventAndPeriod(String eventId, String periodType) {
		// TODO Auto-generated method stub
		return null;
	}
}