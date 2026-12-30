package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.FollowUpActivityDTO;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.model.sales.FollowUpActivity;
import com.heptanesia.gorealla.repository.EventLeadsRepository;
import com.heptanesia.gorealla.repository.FollowUpActivityRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.FollowUpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class FollowUpServiceImpl implements FollowUpService {

    private static final Logger logger = LoggerFactory.getLogger(LeadActivityLogServiceImpl.class);

    @Autowired
    private FollowUpActivityRepository followUpActivityRepository;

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
    public FollowUpActivityDTO createFollowUpActivity(FollowUpActivityDTO followUpActivityDTO){
        logger.info("Creating activity log for event lead: {}", followUpActivityDTO.getEventLeadId());

        if (!eventLeadsRepository.existsById(followUpActivityDTO.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", followUpActivityDTO.getEventLeadId());
        }

        FollowUpActivity followUpActivity = new FollowUpActivity();
        mapDtoToEntity(followUpActivityDTO, followUpActivity);
        followUpActivity.setInsertUser(getCurrentUserId());

        FollowUpActivity savedFollowUpActivity = followUpActivityRepository.save(followUpActivity);

        return mapEntityToDto(savedFollowUpActivity);
    }


    private FollowUpActivityDTO mapEntityToDto(FollowUpActivity entity) {
        FollowUpActivityDTO dto = new FollowUpActivityDTO();

        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setActivityType(entity.getActivityType());
        dto.setActivityDescription(entity.getActivityDescription());

        // LocalDate → LocalDateTime
        dto.setFollowUpDate(
                entity.getFollowUpDate() != null ? entity.getFollowUpDate().atStartOfDay() : null
        );

        dto.setNextFollowUpDate(
                entity.getNextFollowUpDate() != null ? entity.getNextFollowUpDate().atStartOfDay() : null
        );

        // Audit fields
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        dto.setDeviceId(entity.getDeviceId());
        dto.setIpAddress(entity.getIpAddress());
        dto.setActiveFlag(entity.getActiveFlag());

        return dto;
    }

    private void mapDtoToEntity(FollowUpActivityDTO dto, FollowUpActivity entity) {

        if (dto.getEventLeadId() != null)
            entity.setEventLeadId(dto.getEventLeadId());

        if (dto.getActivityType() != null)
            entity.setActivityType(dto.getActivityType());

        if (dto.getActivityDescription() != null)
            entity.setActivityDescription(dto.getActivityDescription());

        // LocalDateTime → LocalDate
        if (dto.getFollowUpDate() != null)
            entity.setFollowUpDate(dto.getFollowUpDate().toLocalDate());

        if (dto.getNextFollowUpDate() != null)
            entity.setNextFollowUpDate(dto.getNextFollowUpDate().toLocalDate());

        // Audit fields
        if (dto.getInsertUser() != null)
            entity.setInsertUser(dto.getInsertUser());

        if (dto.getInsertDate() != null)
            entity.setInsertDate(dto.getInsertDate());

        if (dto.getUpdateUser() != null)
            entity.setUpdateUser(dto.getUpdateUser());

        if (dto.getUpdateDate() != null)
            entity.setUpdateDate(dto.getUpdateDate());

        if (dto.getDeviceId() != null)
            entity.setDeviceId(dto.getDeviceId());

        if (dto.getIpAddress() != null)
            entity.setIpAddress(dto.getIpAddress());

        if (dto.getActiveFlag() != null)
            entity.setActiveFlag(dto.getActiveFlag());
    }
}
