package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.EventTeamsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface EventTeamsService {
    
    // Basic CRUD operations
    EventTeamsDTO createEventTeamMember(EventTeamsDTO eventTeamsDTO);
    EventTeamsDTO updateEventTeamMember(String recCode, EventTeamsDTO eventTeamsDTO);
    EventTeamsDTO getEventTeamMemberById(String recCode);
    Page<EventTeamsDTO> getAllEventTeamMembers(Pageable pageable);
    void deleteEventTeamMember(String recCode, String userId);
    
    // Event-based queries
    List<EventTeamsDTO> getTeamMembersByEvent(String eventId);
    Page<EventTeamsDTO> getTeamMembersByEvent(String eventId, Pageable pageable);
    List<EventTeamsDTO> getActiveTeamMembersByEvent(String eventId);
    Page<EventTeamsDTO> getActiveTeamMembersByEvent(String eventId, Pageable pageable);
    
    // Unified member queries (User or ExternalPerson)
    List<EventTeamsDTO> getEventsByMember(String memberId);
    List<EventTeamsDTO> getActiveEventsByMember(String memberId);
    EventTeamsDTO getEventTeamByEventAndMember(String eventId, String memberId);
    
    // Role-based queries
    List<EventTeamsDTO> getTeamMembersByEventAndRole(String eventId, String eventRole);
    List<EventTeamsDTO> getHeadsByEvent(String eventId);
    List<EventTeamsDTO> getSupervisorsByEvent(String eventId);
    List<EventTeamsDTO> getSalesRepsByEvent(String eventId);
    List<Object[]> getCountByRole(String eventId);
    
    // Member type queries
    List<EventTeamsDTO> getTeamMembersByEventAndMemberType(String eventId, String memberType);
    List<Object[]> getCountByMemberType(String eventId);
    
    // User-specific queries
    List<EventTeamsDTO> getActiveEventsByUser(String userId);
    Page<EventTeamsDTO> getActiveEventsByUser(String userId, Pageable pageable);
    
    // ExternalPerson-specific queries
    List<EventTeamsDTO> getActiveEventsByExternalPerson(String externalPersonId);
    Page<EventTeamsDTO> getActiveEventsByExternalPerson(String externalPersonId, Pageable pageable);
    
    // Assignment date queries
    List<EventTeamsDTO> getTeamMembersByEventAndAssignmentDateRange(
            String eventId,
            LocalDate startDate,
            LocalDate endDate
    );
    List<EventTeamsDTO> getRecentAssignments(String eventId, LocalDate sinceDate);
    
    // Team member operations
    void deactivateTeamMember(String recCode, LocalDate removedDate, String userId);
    void updateEventRole(String recCode, String eventRole, String userId);
    void updateTargets(String recCode, Integer targetLeads, String targetQuality, String userId);
    
    // Validation
    boolean isMemberAlreadyAssignedToEvent(String eventId, String memberId);
    boolean memberHasRoleInEvent(String eventId, String memberId, String role);
    
    // Statistics
    Object[] getTeamSummary(String eventId);
}
