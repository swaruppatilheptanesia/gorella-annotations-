package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadActivityLogDTO;

import java.util.List;

public interface LeadActivityLogService {
    
    // Basic CRUD operations
    LeadActivityLogDTO createLeadActivityLog(LeadActivityLogDTO leadActivityLogDTO);
    LeadActivityLogDTO getLeadActivityLogById(String recCode);
    void deleteLeadActivityLog(String recCode, String userId);
    
    // Event lead queries
    List<LeadActivityLogDTO> getActivitiesByEventLead(String eventLeadId);
}
