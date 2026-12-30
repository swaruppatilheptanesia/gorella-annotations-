package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.EventTeamsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.EventTeamsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EventTeamsServiceImpl implements EventTeamsService {
    
    private static final Logger logger = LoggerFactory.getLogger(EventTeamsServiceImpl.class);
    
    @Autowired
    private EventTeamsRepository eventTeamsRepository;
    
    @Autowired
    private EventsRepository eventsRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ExternalPeopleRepository externalPeopleRepository;
    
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
    public EventTeamsDTO createEventTeamMember(EventTeamsDTO eventTeamsDTO) {
        logger.info("Creating new event team assignment for event: {}", eventTeamsDTO.getEventId());
        
        validateEventTeam(eventTeamsDTO);
        
        EventTeams eventTeam = new EventTeams();
        mapDtoToEntity(eventTeamsDTO, eventTeam);
        eventTeam.setInsertUser(getCurrentUserId());
        
        EventTeams savedTeam = eventTeamsRepository.save(eventTeam);
        
        return mapEntityToDto(savedTeam);
    }
    
    @Override
    public EventTeamsDTO updateEventTeamMember(String recCode, EventTeamsDTO eventTeamsDTO) {
        logger.info("Updating event team: {}", recCode);
        
        EventTeams eventTeam = getEventTeamEntityById(recCode);
        
        validateEventTeam(eventTeamsDTO);
        
        mapDtoToEntity(eventTeamsDTO, eventTeam);
        eventTeam.setUpdateUser(getCurrentUserId());
        
        EventTeams updatedTeam = eventTeamsRepository.save(eventTeam);
        
        return mapEntityToDto(updatedTeam);
    }
    
    @Override
    public EventTeamsDTO getEventTeamMemberById(String recCode) {
        EventTeams eventTeam = getEventTeamEntityById(recCode);
        return mapEntityToDto(eventTeam);
    }
    
    @Override
    public Page<EventTeamsDTO> getAllEventTeamMembers(Pageable pageable) {
        return eventTeamsRepository.findAll(pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteEventTeamMember(String recCode, String userId) {
        logger.info("Deleting event team: {}", recCode);
        
        EventTeams eventTeam = getEventTeamEntityById(recCode);
        eventTeam.setActiveFlag(false);
        eventTeam.setUpdateUser(userId);
        eventTeamsRepository.save(eventTeam);
    }
    
    @Override
    public List<EventTeamsDTO> getTeamMembersByEvent(String eventId) {
        return eventTeamsRepository.findByEventIdAndActiveFlag(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventTeamsDTO> getTeamMembersByEvent(String eventId, Pageable pageable) {
        return eventTeamsRepository.findByEventIdAndActiveFlag(eventId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventTeamsDTO> getActiveTeamMembersByEvent(String eventId) {
        return eventTeamsRepository.findByEventIdAndIsActiveAndActiveFlag(eventId, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventTeamsDTO> getActiveTeamMembersByEvent(String eventId, Pageable pageable) {
        return eventTeamsRepository.findByEventIdAndIsActiveAndActiveFlag(eventId, true, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventTeamsDTO> getEventsByMember(String memberId) {
        return eventTeamsRepository.findByMemberId(memberId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventTeamsDTO> getActiveEventsByMember(String memberId) {
        return eventTeamsRepository.findByMemberIdAndIsActive(memberId, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public EventTeamsDTO getEventTeamByEventAndMember(String eventId, String memberId) {
        EventTeams eventTeam = eventTeamsRepository.findByEventIdAndMemberId(eventId, memberId, true)
                .orElseThrow(() -> new ResourceNotFoundException("EventTeam not found for event " + eventId + " and member " + memberId, memberId));
        return mapEntityToDto(eventTeam);
    }
    
    @Override
    public List<EventTeamsDTO> getTeamMembersByEventAndRole(String eventId, String eventRole) {
        return eventTeamsRepository.findByEventIdAndEventRoleAndIsActiveAndActiveFlag(eventId, eventRole, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventTeamsDTO> getHeadsByEvent(String eventId) {
        return eventTeamsRepository.findHeadsByEvent(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventTeamsDTO> getSupervisorsByEvent(String eventId) {
        return eventTeamsRepository.findSupervisorsByEvent(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventTeamsDTO> getSalesRepsByEvent(String eventId) {
        return eventTeamsRepository.findSalesRepsByEvent(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object[]> getCountByRole(String eventId) {
        return eventTeamsRepository.countMembersByRole(eventId, true);
    }
    
    @Override
    public List<EventTeamsDTO> getTeamMembersByEventAndMemberType(String eventId, String memberType) {
        return eventTeamsRepository.findByEventIdAndMemberTypeAndIsActiveAndActiveFlag(eventId, memberType, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object[]> getCountByMemberType(String eventId) {
        return eventTeamsRepository.countMembersByType(eventId, true);
    }
    
    @Override
    public List<EventTeamsDTO> getActiveEventsByUser(String userId) {
        return eventTeamsRepository.findByUserIdAndIsActiveAndActiveFlag(userId, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventTeamsDTO> getActiveEventsByUser(String userId, Pageable pageable) {
        return eventTeamsRepository.findByUserIdAndIsActiveAndActiveFlag(userId, true, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventTeamsDTO> getActiveEventsByExternalPerson(String externalPersonId) {
        return eventTeamsRepository.findByExternalPersonIdAndIsActiveAndActiveFlag(externalPersonId, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<EventTeamsDTO> getActiveEventsByExternalPerson(String externalPersonId, Pageable pageable) {
        return eventTeamsRepository.findByExternalPersonIdAndIsActiveAndActiveFlag(externalPersonId, true, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<EventTeamsDTO> getTeamMembersByEventAndAssignmentDateRange(
            String eventId,
            LocalDate startDate,
            LocalDate endDate) {
        return eventTeamsRepository.findByEventIdAndAssignmentDateBetween(eventId, startDate, endDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<EventTeamsDTO> getRecentAssignments(String eventId, LocalDate sinceDate) {
        return eventTeamsRepository.findRecentAssignments(eventId, sinceDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void deactivateTeamMember(String recCode, LocalDate removedDate, String userId) {
        EventTeams eventTeam = getEventTeamEntityById(recCode);
        eventTeam.setIsActive(false);
        eventTeam.setRemovedDate(removedDate);
        eventTeam.setUpdateUser(userId);
        eventTeamsRepository.save(eventTeam);
    }
    
    @Override
    public void updateEventRole(String recCode, String eventRole, String userId) {
        EventTeams eventTeam = getEventTeamEntityById(recCode);
        eventTeam.setEventRole(eventRole);
        eventTeam.setUpdateUser(userId);
        eventTeamsRepository.save(eventTeam);
    }
    
    @Override
    public void updateTargets(String recCode, Integer targetLeads, String targetQuality, String userId) {
        EventTeams eventTeam = getEventTeamEntityById(recCode);
        eventTeam.setTargetLeads(targetLeads);
        eventTeam.setTargetQuality(targetQuality);
        eventTeam.setUpdateUser(userId);
        eventTeamsRepository.save(eventTeam);
    }
    
    @Override
    public boolean isMemberAlreadyAssignedToEvent(String eventId, String memberId) {
        return eventTeamsRepository.existsByEventIdAndMemberId(eventId, memberId);
    }
    
    @Override
    public boolean memberHasRoleInEvent(String eventId, String memberId, String role) {
        return eventTeamsRepository.memberHasRoleInEvent(eventId, memberId, role);
    }
    
    @Override
    public Object[] getTeamSummary(String eventId) {
        return eventTeamsRepository.getTeamSummary(eventId, true);
    }
    
    // Helper methods
    
    private EventTeams getEventTeamEntityById(String recCode) {
        return eventTeamsRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("EventTeam", recCode));
    }
    
    private void validateEventTeam(EventTeamsDTO dto) {
        if (!eventsRepository.existsById(dto.getEventId())) {
            throw new ResourceNotFoundException("Event", dto.getEventId());
        }
        
        if ("User".equals(dto.getMemberType())) {
            if (dto.getUserId() == null) {
                throw new ValidationException("UserId is required when MemberType is User");
            }
            if (!userRepository.existsById(dto.getUserId())) {
                throw new ResourceNotFoundException("User", dto.getUserId());
            }
        } else if ("ExternalPerson".equals(dto.getMemberType())) {
            if (dto.getExternalPersonId() == null) {
                throw new ValidationException("ExternalPersonId is required when MemberType is ExternalPerson");
            }
            if (!externalPeopleRepository.existsById(dto.getExternalPersonId())) {
                throw new ResourceNotFoundException("ExternalPerson", dto.getExternalPersonId());
            }
        } else {
            throw new ValidationException("Invalid MemberType: " + dto.getMemberType());
        }
    }
    
    private EventTeamsDTO mapEntityToDto(EventTeams entity) {
        EventTeamsDTO dto = new EventTeamsDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventId(entity.getEventId());
        dto.setMemberType(entity.getMemberType());
        dto.setUserId(entity.getUserId());
        dto.setExternalPersonId(entity.getExternalPersonId());
        dto.setEventRole(entity.getEventRole());
        dto.setAssignmentDate(entity.getAssignmentDate());
        dto.setRemovedDate(entity.getRemovedDate());
        dto.setIsActive(entity.getIsActive());
        dto.setAssignmentNotes(entity.getAssignmentNotes());
        dto.setTargetLeads(entity.getTargetLeads());
        dto.setTargetQuality(entity.getTargetQuality());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        if (entity.getEvent() != null) {
            dto.setEventName(entity.getEvent().getEventName());
        }
        
        if (entity.getUser() != null) {
            dto.setUserName(entity.getUser().getShortName());
        } else if (entity.getExternalPerson() != null) {
            dto.setExternalPersonName(entity.getExternalPerson().getShortName());
        }
        
        return dto;
    }
    
    private void mapDtoToEntity(EventTeamsDTO dto, EventTeams entity) {
        if (dto.getEventId() != null) entity.setEventId(dto.getEventId());
        if (dto.getMemberType() != null) entity.setMemberType(dto.getMemberType());
        if (dto.getUserId() != null) entity.setUserId(dto.getUserId());
        if (dto.getExternalPersonId() != null) entity.setExternalPersonId(dto.getExternalPersonId());
        if (dto.getEventRole() != null) entity.setEventRole(dto.getEventRole());
        if (dto.getAssignmentDate() != null) entity.setAssignmentDate(dto.getAssignmentDate());
        if (dto.getRemovedDate() != null) entity.setRemovedDate(dto.getRemovedDate());
        if (dto.getIsActive() != null) entity.setIsActive(dto.getIsActive());
        if (dto.getAssignmentNotes() != null) entity.setAssignmentNotes(dto.getAssignmentNotes());
        if (dto.getTargetLeads() != null) entity.setTargetLeads(dto.getTargetLeads());
        if (dto.getTargetQuality() != null) entity.setTargetQuality(dto.getTargetQuality());
    }
}