package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.ChecklistQuestionsDTO;

import java.math.BigDecimal;
import java.util.List;

public interface ChecklistQuestionsService {
    
    // Basic CRUD operations
    ChecklistQuestionsDTO createChecklistQuestion(ChecklistQuestionsDTO checklistQuestionsDTO);
    ChecklistQuestionsDTO updateChecklistQuestion(String recCode, ChecklistQuestionsDTO checklistQuestionsDTO);
    ChecklistQuestionsDTO getChecklistQuestionById(String recCode);
    void deleteChecklistQuestion(String recCode, String userId);
    
    // Template questions
    List<ChecklistQuestionsDTO> getQuestionsByTemplate(String templateId);
    long countQuestionsByTemplate(String templateId);
    
    // Event questions
    List<ChecklistQuestionsDTO> getQuestionsByEvent(String eventId);
    List<ChecklistQuestionsDTO> getRequiredQuestionsByEvent(String eventId);
    long countQuestionsByEvent(String eventId);
    long countRequiredQuestionsByEvent(String eventId);
    
    // Question type queries
    List<ChecklistQuestionsDTO> getQuestionsByEventAndType(String eventId, String questionType);
    List<Object[]> getCountByQuestionType(String eventId);
    
    // Required/Optional queries
    List<ChecklistQuestionsDTO> getQuestionsByEventAndRequired(String eventId, Boolean isRequired);
    
    // AI analysis queries
    List<ChecklistQuestionsDTO> getAIAnalyzedQuestionsByEvent(String eventId);
    List<ChecklistQuestionsDTO> getHighWeightedQuestions(String eventId, BigDecimal minWeight);
    
    // Category-based queries
    List<ChecklistQuestionsDTO> getQuestionsByEventAndCategory(String eventId, String questionCategory);
    List<String> getDistinctCategories(String eventId);
    List<Object[]> getCountByCategory(String eventId);
    
    // Version tracking
    List<ChecklistQuestionsDTO> getQuestionsModifiedAfterEventStart(String eventId);
    List<ChecklistQuestionsDTO> getQuestionsByVersion(String eventId, Integer version);
    
    // Display order operations
    Integer getMaxDisplayOrder(String eventId);
    Integer getMaxDisplayOrderForTemplate(String templateId);
    void updateDisplayOrder(String recCode, Integer displayOrder, String userId);
    void shiftDisplayOrders(String eventId, Integer fromOrder);
    void updateQuestionWeight(String recCode, BigDecimal weight, String userId);
    void markAsModifiedAfterEventStart(String recCode, String userId);
    
    // Bulk operations
    void deleteQuestionsByEvent(String eventId, String userId);
    void deleteQuestionsByTemplate(String templateId, String userId);
    
    // Statistics
    Object[] getQuestionSummary(String eventId);
}
