package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.AnalysisHistoryDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.AnalysisHistory;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.AnalysisHistoryService;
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
public class AnalysisHistoryServiceImpl implements AnalysisHistoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(AnalysisHistoryServiceImpl.class);
    
    @Autowired
    private AnalysisHistoryRepository analysisHistoryRepository;
    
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
    public AnalysisHistoryDTO createAnalysisHistory(AnalysisHistoryDTO analysisHistoryDTO) {
        logger.info("Creating analysis history for event lead: {}", analysisHistoryDTO.getEventLeadId());
        
        if (!eventLeadsRepository.existsById(analysisHistoryDTO.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", analysisHistoryDTO.getEventLeadId());
        }
        
        AnalysisHistory history = new AnalysisHistory();
        mapDtoToEntity(analysisHistoryDTO, history);
        history.setInsertUser(getCurrentUserId());
        
        AnalysisHistory savedHistory = analysisHistoryRepository.save(history);
        
        return mapEntityToDto(savedHistory);
    }
    
    @Override
    public AnalysisHistoryDTO getAnalysisHistoryById(String recCode) {
        AnalysisHistory history = analysisHistoryRepository.findById(recCode)
                .orElseThrow(() -> new ResourceNotFoundException("AnalysisHistory", recCode));
        return mapEntityToDto(history);
    }
    
    @Override
    public void deleteAnalysisHistory(String recCode, String userId) {
        logger.info("Deleting analysis history: {}", recCode);
        
        AnalysisHistory history = analysisHistoryRepository.findById(recCode)
                .orElseThrow(() -> new ResourceNotFoundException("AnalysisHistory", recCode));
        history.setActiveFlag(false);
        history.setUpdateUser(userId);
        analysisHistoryRepository.save(history);
    }
    
    @Override
    public List<AnalysisHistoryDTO> getHistoryByEventLead(String eventLeadId) {
        return analysisHistoryRepository.findByEventLeadIdAndActiveFlagOrderByChangeTimestampDesc(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Helper methods
    
    private AnalysisHistoryDTO mapEntityToDto(AnalysisHistory entity) {
        AnalysisHistoryDTO dto = new AnalysisHistoryDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setAnalysisId(entity.getAnalysisId());
        dto.setChangeType(entity.getChangeType());
        dto.setChangeTimestamp(entity.getChangeTimestamp());
        dto.setOldTemperatureCategory(entity.getOldTemperatureCategory());
        dto.setNewTemperatureCategory(entity.getNewTemperatureCategory());
        dto.setOldScore(entity.getOldScore());
        dto.setNewScore(entity.getNewScore());
        dto.setScoreDelta(entity.getScoreDelta());
        dto.setChangeReason(entity.getChangeReason());
        dto.setTriggeringDataType(entity.getTriggeringDataType());
        dto.setTriggeringDataId(entity.getTriggeringDataId());
        dto.setImpactLevel(entity.getImpactLevel());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(AnalysisHistoryDTO dto, AnalysisHistory entity) {
        if (dto.getEventLeadId() != null) entity.setEventLeadId(dto.getEventLeadId());
        if (dto.getAnalysisId() != null) entity.setAnalysisId(dto.getAnalysisId());
        if (dto.getChangeType() != null) entity.setChangeType(dto.getChangeType());
        if (dto.getChangeTimestamp() != null) entity.setChangeTimestamp(dto.getChangeTimestamp());
        if (dto.getOldTemperatureCategory() != null) entity.setOldTemperatureCategory(dto.getOldTemperatureCategory());
        if (dto.getNewTemperatureCategory() != null) entity.setNewTemperatureCategory(dto.getNewTemperatureCategory());
        if (dto.getOldScore() != null) entity.setOldScore(dto.getOldScore());
        if (dto.getNewScore() != null) entity.setNewScore(dto.getNewScore());
        if (dto.getScoreDelta() != null) entity.setScoreDelta(dto.getScoreDelta());
        if (dto.getChangeReason() != null) entity.setChangeReason(dto.getChangeReason());
        if (dto.getTriggeringDataType() != null) entity.setTriggeringDataType(dto.getTriggeringDataType());
        if (dto.getTriggeringDataId() != null) entity.setTriggeringDataId(dto.getTriggeringDataId());
        if (dto.getImpactLevel() != null) entity.setImpactLevel(dto.getImpactLevel());
    }
}