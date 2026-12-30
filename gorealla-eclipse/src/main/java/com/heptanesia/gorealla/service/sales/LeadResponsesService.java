package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadResponsesDTO;

import java.util.List;

public interface LeadResponsesService {
    
    // Basic CRUD operations
    LeadResponsesDTO createLeadResponse(LeadResponsesDTO leadResponsesDTO);
    LeadResponsesDTO updateLeadResponse(String recCode, LeadResponsesDTO leadResponsesDTO);
    LeadResponsesDTO getLeadResponseById(String recCode);
    void deleteLeadResponse(String recCode, String userId);
    
    // Event lead queries
    List<LeadResponsesDTO> getResponsesByEventLead(String eventLeadId);
    
    // Interaction queries
    List<LeadResponsesDTO> getResponsesByInteraction(String interactionId);
    
    // Question queries
    LeadResponsesDTO getResponseByEventLeadAndQuestion(String eventLeadId, String questionId);
    List<LeadResponsesDTO> getResponsesByQuestion(String questionId);
    
    // Response type queries
    List<LeadResponsesDTO> getResponsesByEventLeadAndType(String eventLeadId, String responseType);
    
    // Edit status queries
    List<LeadResponsesDTO> getEditedResponses(String eventLeadId);
    
    // Source queries
    List<LeadResponsesDTO> getResponsesByEventLeadAndSource(String eventLeadId, String responseSource);
    
    // Quality queries
    List<LeadResponsesDTO> getResponsesByEventLeadAndQuality(String eventLeadId, String responseQuality);
    
    // Count operations
    long countResponsesByEventLead(String eventLeadId);
    long countDistinctQuestionsAnswered(String eventLeadId);
}
