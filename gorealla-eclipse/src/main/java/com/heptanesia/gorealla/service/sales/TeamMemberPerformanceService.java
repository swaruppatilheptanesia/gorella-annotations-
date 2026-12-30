package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.TeamMemberPerformanceDTO;

import java.util.List;

public interface TeamMemberPerformanceService {
    
    // Basic CRUD operations
    TeamMemberPerformanceDTO createTeamMemberPerformance(TeamMemberPerformanceDTO teamMemberPerformanceDTO);
    TeamMemberPerformanceDTO updateTeamMemberPerformance(String recCode, TeamMemberPerformanceDTO teamMemberPerformanceDTO);
    TeamMemberPerformanceDTO getTeamMemberPerformanceById(String recCode);
    void deleteTeamMemberPerformance(String recCode, String userId);
    
    // Event and period queries
    List<TeamMemberPerformanceDTO> getPerformanceByEventAndPeriod(String eventId, String periodType);
}
