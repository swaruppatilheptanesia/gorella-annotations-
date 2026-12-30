package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadAnalysisDTO;

import java.util.List;

public interface LeadAnalysisService {
    
    // Basic CRUD operations
    LeadAnalysisDTO createLeadAnalysis(LeadAnalysisDTO leadAnalysisDTO);
    LeadAnalysisDTO updateLeadAnalysis(String recCode, LeadAnalysisDTO leadAnalysisDTO);
    LeadAnalysisDTO getLeadAnalysisById(String recCode);
    void deleteLeadAnalysis(String recCode, String userId);
    
    // Event lead queries
    List<LeadAnalysisDTO> getAnalysesByEventLead(String eventLeadId);
    
    // Latest analysis queries
    LeadAnalysisDTO getLatestAnalysis(String eventLeadId);
    
    // Version queries
    LeadAnalysisDTO getAnalysisByVersion(String eventLeadId, Integer analysisVersion);
    
    // Buying intent queries
    List<LeadAnalysisDTO> getAnalysesByBuyingIntent(String buyingIntent);
    
    // Statistics
    Object[] getAnalysisSummary(String eventLeadId);
}
