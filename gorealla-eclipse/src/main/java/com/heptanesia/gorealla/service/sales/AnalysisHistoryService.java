package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.AnalysisHistoryDTO;

import java.util.List;

public interface AnalysisHistoryService {
    
    // Basic CRUD operations
    AnalysisHistoryDTO createAnalysisHistory(AnalysisHistoryDTO analysisHistoryDTO);
    AnalysisHistoryDTO getAnalysisHistoryById(String recCode);
    void deleteAnalysisHistory(String recCode, String userId);
    
    // Event lead queries
    List<AnalysisHistoryDTO> getHistoryByEventLead(String eventLeadId);
}
