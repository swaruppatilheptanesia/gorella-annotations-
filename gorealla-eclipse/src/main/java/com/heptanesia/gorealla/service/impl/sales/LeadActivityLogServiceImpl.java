package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadActivityLogDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.LeadActivityLog;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadActivityLogService;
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
public class LeadActivityLogServiceImpl implements LeadActivityLogService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadActivityLogServiceImpl.class);
    
    @Autowired
    private LeadActivityLogRepository leadActivityLogRepository;
    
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
    public LeadActivityLogDTO createLeadActivityLog(LeadActivityLogDTO leadActivityLogDTO) {
        logger.info("Creating activity log for event lead: {}", leadActivityLogDTO.getEventLeadId());
        
        if (!eventLeadsRepository.existsById(leadActivityLogDTO.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", leadActivityLogDTO.getEventLeadId());
        }
        
        LeadActivityLog activityLog = new LeadActivityLog();
        mapDtoToEntity(leadActivityLogDTO, activityLog);
        activityLog.setInsertUser(getCurrentUserId());
        
        LeadActivityLog savedLog = leadActivityLogRepository.save(activityLog);
        
        return mapEntityToDto(savedLog);
    }
    
    @Override
    public LeadActivityLogDTO getLeadActivityLogById(String recCode) {
        LeadActivityLog activityLog = leadActivityLogRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadActivityLog", recCode));
        return mapEntityToDto(activityLog);
    }
    
    @Override
    public void deleteLeadActivityLog(String recCode, String userId) {
        logger.info("Deleting activity log: {}", recCode);
        
        LeadActivityLog activityLog = leadActivityLogRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadActivityLog", recCode));
        activityLog.setActiveFlag(false);
        activityLog.setUpdateUser(userId);
        leadActivityLogRepository.save(activityLog);
    }
    
    @Override
    public List<LeadActivityLogDTO> getActivitiesByEventLead(String eventLeadId) {
        return leadActivityLogRepository.findByEventLeadIdAndActiveFlag(eventLeadId, true)  // CHANGED method name
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Helper methods
    
    private LeadActivityLogDTO mapEntityToDto(LeadActivityLog entity) {
        LeadActivityLogDTO dto = new LeadActivityLogDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setActivityType(entity.getActivityType());
        dto.setActivityCategory(entity.getActivityCategory());
        dto.setActivityTimestamp(entity.getActivityTimestamp());
        dto.setActorType(entity.getActorType());  // CHANGED from getPerformedByType()
        dto.setActorId(entity.getActorId());      // CHANGED from getPerformedByUserId()
        dto.setActivityDescription(entity.getActivityDescription());
        dto.setRelatedEntityType(entity.getRelatedEntityType());
        dto.setRelatedEntityId(entity.getRelatedEntityId());
        dto.setActivityMetadata(entity.getActivityMetadata());
        dto.setActivityDuration(entity.getActivityDuration());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadActivityLogDTO dto, LeadActivityLog entity) {
        if (dto.getEventLeadId() != null) entity.setEventLeadId(dto.getEventLeadId());
        if (dto.getActivityType() != null) entity.setActivityType(dto.getActivityType());
        if (dto.getActivityCategory() != null) entity.setActivityCategory(dto.getActivityCategory());
        if (dto.getActivityTimestamp() != null) entity.setActivityTimestamp(dto.getActivityTimestamp());
        if (dto.getActorType() != null) entity.setActorType(dto.getActorType());  // CHANGED from setPerformedByType()
        if (dto.getActorId() != null) entity.setActorId(dto.getActorId());        // CHANGED from setPerformedByUserId()
        if (dto.getActivityDescription() != null) entity.setActivityDescription(dto.getActivityDescription());
        if (dto.getRelatedEntityType() != null) entity.setRelatedEntityType(dto.getRelatedEntityType());
        if (dto.getRelatedEntityId() != null) entity.setRelatedEntityId(dto.getRelatedEntityId());
        if (dto.getActivityMetadata() != null) entity.setActivityMetadata(dto.getActivityMetadata());
        if (dto.getActivityDuration() != null) entity.setActivityDuration(dto.getActivityDuration());
    }
}
