package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.ChecklistQuestionsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.ChecklistQuestions;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.ChecklistQuestionsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChecklistQuestionsServiceImpl implements ChecklistQuestionsService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChecklistQuestionsServiceImpl.class);
    
    @Autowired
    private ChecklistQuestionsRepository checklistQuestionsRepository;
    
    @Autowired
    private ChecklistTemplatesRepository checklistTemplatesRepository;
    
    @Autowired
    private EventsRepository eventsRepository;
    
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
    
    // ===== BASIC CRUD OPERATIONS =====
    
    @Override
    public ChecklistQuestionsDTO createChecklistQuestion(ChecklistQuestionsDTO checklistQuestionsDTO) {
        logger.info("Creating new checklist question for sourceType: {}", checklistQuestionsDTO.getSourceType());
        
        validateChecklistQuestion(checklistQuestionsDTO);
        
        ChecklistQuestions question = new ChecklistQuestions();
        mapDtoToEntity(checklistQuestionsDTO, question);
        question.setInsertUser(getCurrentUserId());
        
        ChecklistQuestions savedQuestion = checklistQuestionsRepository.save(question);
        
        return mapEntityToDto(savedQuestion);
    }
    
    @Override
    public ChecklistQuestionsDTO updateChecklistQuestion(String recCode, ChecklistQuestionsDTO checklistQuestionsDTO) {
        logger.info("Updating checklist question: {}", recCode);
        
        ChecklistQuestions question = getChecklistQuestionEntityById(recCode);
        
        mapDtoToEntity(checklistQuestionsDTO, question);
        question.setUpdateUser(getCurrentUserId());
        
        ChecklistQuestions updatedQuestion = checklistQuestionsRepository.save(question);
        
        return mapEntityToDto(updatedQuestion);
    }
    
    @Override
    public ChecklistQuestionsDTO getChecklistQuestionById(String recCode) {
        ChecklistQuestions question = getChecklistQuestionEntityById(recCode);
        return mapEntityToDto(question);
    }
    
    @Override
    public void deleteChecklistQuestion(String recCode, String userId) {
        logger.info("Deleting checklist question: {}", recCode);
        
        ChecklistQuestions question = getChecklistQuestionEntityById(recCode);
        question.setActiveFlag(false);
        question.setUpdateUser(userId);
        checklistQuestionsRepository.save(question);
    }
    
    // ===== TEMPLATE QUESTIONS =====
    
    @Override
    public List<ChecklistQuestionsDTO> getQuestionsByTemplate(String templateId) {
        return checklistQuestionsRepository.findByTemplateId(templateId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countQuestionsByTemplate(String templateId) {
        return checklistQuestionsRepository.countByTemplateId(templateId, true);
    }
    
    // ===== EVENT QUESTIONS =====
    
    @Override
    public List<ChecklistQuestionsDTO> getQuestionsByEvent(String eventId) {
        return checklistQuestionsRepository.findByEventId(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ChecklistQuestionsDTO> getRequiredQuestionsByEvent(String eventId) {
        return checklistQuestionsRepository.findRequiredByEventId(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countQuestionsByEvent(String eventId) {
        return checklistQuestionsRepository.countByEventId(eventId, true);
    }
    
    @Override
    public long countRequiredQuestionsByEvent(String eventId) {
        return checklistQuestionsRepository.countRequiredByEventId(eventId, true);
    }
    
    // ===== QUESTION TYPE QUERIES =====
    
    @Override
    public List<ChecklistQuestionsDTO> getQuestionsByEventAndType(String eventId, String questionType) {
        return checklistQuestionsRepository.findByEventIdAndQuestionTypeAndActiveFlag(eventId, questionType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object[]> getCountByQuestionType(String eventId) {
        return checklistQuestionsRepository.countByQuestionType(eventId, true);
    }
    
    // ===== REQUIRED/OPTIONAL QUERIES =====
    
    @Override
    public List<ChecklistQuestionsDTO> getQuestionsByEventAndRequired(String eventId, Boolean isRequired) {
        return checklistQuestionsRepository.findByEventIdAndIsRequiredAndActiveFlag(eventId, isRequired, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // ===== AI ANALYSIS QUERIES =====
    
    @Override
    public List<ChecklistQuestionsDTO> getAIAnalyzedQuestionsByEvent(String eventId) {
        return checklistQuestionsRepository.findAIAnalyzedByEventId(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ChecklistQuestionsDTO> getHighWeightedQuestions(String eventId, BigDecimal minWeight) {
        return checklistQuestionsRepository.findHighWeightedQuestions(eventId, minWeight, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // ===== CATEGORY-BASED QUERIES =====
    
    @Override
    public List<ChecklistQuestionsDTO> getQuestionsByEventAndCategory(String eventId, String questionCategory) {
        return checklistQuestionsRepository.findByEventIdAndQuestionCategoryAndActiveFlag(eventId, questionCategory, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<String> getDistinctCategories(String eventId) {
        return checklistQuestionsRepository.findDistinctCategories(eventId, true);
    }
    
    @Override
    public List<Object[]> getCountByCategory(String eventId) {
        return checklistQuestionsRepository.countByCategory(eventId, true);
    }
    
    // ===== VERSION TRACKING =====
    
    @Override
    public List<ChecklistQuestionsDTO> getQuestionsModifiedAfterEventStart(String eventId) {
        return checklistQuestionsRepository.findModifiedAfterEventStart(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ChecklistQuestionsDTO> getQuestionsByVersion(String eventId, Integer version) {
        return checklistQuestionsRepository.findByVersion(eventId, version, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // ===== DISPLAY ORDER OPERATIONS =====
    
    @Override
    public Integer getMaxDisplayOrder(String eventId) {
        return checklistQuestionsRepository.getMaxDisplayOrder(eventId, true);
    }
    
    @Override
    public Integer getMaxDisplayOrderForTemplate(String templateId) {
        return checklistQuestionsRepository.getMaxDisplayOrderForTemplate(templateId, true);
    }
    
    @Override
    public void updateDisplayOrder(String recCode, Integer displayOrder, String userId) {
        checklistQuestionsRepository.updateDisplayOrder(recCode, displayOrder, userId);
    }
    
    @Override
    public void shiftDisplayOrders(String eventId, Integer fromOrder) {
        checklistQuestionsRepository.shiftDisplayOrders(eventId, fromOrder);
    }
    
    @Override
    public void updateQuestionWeight(String recCode, BigDecimal weight, String userId) {
        checklistQuestionsRepository.updateQuestionWeight(recCode, weight, userId);
    }
    
    @Override
    public void markAsModifiedAfterEventStart(String recCode, String userId) {
        checklistQuestionsRepository.markAsModifiedAfterEventStart(recCode, userId);
    }
    
    // ===== BULK OPERATIONS =====
    
    @Override
    public void deleteQuestionsByEvent(String eventId, String userId) {
        logger.info("Deleting all questions for event: {}", eventId);
        checklistQuestionsRepository.softDeleteByEventId(eventId, userId);
    }
    
    @Override
    public void deleteQuestionsByTemplate(String templateId, String userId) {
        logger.info("Deleting all questions for template: {}", templateId);
        checklistQuestionsRepository.softDeleteByTemplateId(templateId, userId);
    }
    
    // ===== STATISTICS =====
    
    @Override
    public Object[] getQuestionSummary(String eventId) {
        return checklistQuestionsRepository.getQuestionSummary(eventId, true);
    }
    
    // ===== HELPER METHODS =====
    
    private ChecklistQuestions getChecklistQuestionEntityById(String recCode) {
        return checklistQuestionsRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistQuestion", recCode));
    }
    
    private void validateChecklistQuestion(ChecklistQuestionsDTO dto) {
        if ("Template".equals(dto.getSourceType())) {
            if (dto.getChecklistTemplateId() == null) {
                throw new ValidationException("ChecklistTemplateId is required when SourceType is Template");
            }
            if (!checklistTemplatesRepository.existsById(dto.getChecklistTemplateId())) {
                throw new ResourceNotFoundException("ChecklistTemplate", dto.getChecklistTemplateId());
            }
        } else if ("Event".equals(dto.getSourceType())) {
            if (dto.getEventId() == null) {
                throw new ValidationException("EventId is required when SourceType is Event");
            }
            if (!eventsRepository.existsById(dto.getEventId())) {
                throw new ResourceNotFoundException("Event", dto.getEventId());
            }
        } else {
            throw new ValidationException("Invalid SourceType: " + dto.getSourceType());
        }
        
        if (List.of("SingleChoice", "MultipleChoice").contains(dto.getQuestionType())) {
            if (dto.getChoiceOptions() == null || dto.getChoiceOptions().isEmpty()) {
                throw new ValidationException("ChoiceOptions are required for SingleChoice and MultipleChoice questions");
            }
        }
    }
    
    private ChecklistQuestionsDTO mapEntityToDto(ChecklistQuestions entity) {
        ChecklistQuestionsDTO dto = new ChecklistQuestionsDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setSourceType(entity.getSourceType());
        dto.setChecklistTemplateId(entity.getChecklistTemplateId());
        dto.setEventId(entity.getEventId());
        dto.setQuestionText(entity.getQuestionText());
        dto.setQuestionType(entity.getQuestionType());
        dto.setIsRequired(entity.getIsRequired());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setChoiceOptions(entity.getChoiceOptions());
        dto.setValidationRules(entity.getValidationRules());
        dto.setHelpText(entity.getHelpText());
        dto.setPlaceholderText(entity.getPlaceholderText());
        dto.setQuestionWeight(entity.getQuestionWeight());
        dto.setScoringRules(entity.getScoringRules());
        dto.setQuestionCategory(entity.getQuestionCategory());
        dto.setIsAIAnalyzed(entity.getIsAIAnalyzed());
        dto.setQuestionVersion(entity.getQuestionVersion());
        dto.setModifiedAfterEventStart(entity.getModifiedAfterEventStart());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(ChecklistQuestionsDTO dto, ChecklistQuestions entity) {
        if (dto.getSourceType() != null) entity.setSourceType(dto.getSourceType());
        if (dto.getChecklistTemplateId() != null) entity.setChecklistTemplateId(dto.getChecklistTemplateId());
        if (dto.getEventId() != null) entity.setEventId(dto.getEventId());
        if (dto.getQuestionText() != null) entity.setQuestionText(dto.getQuestionText());
        if (dto.getQuestionType() != null) entity.setQuestionType(dto.getQuestionType());
        if (dto.getIsRequired() != null) entity.setIsRequired(dto.getIsRequired());
        if (dto.getDisplayOrder() != null) entity.setDisplayOrder(dto.getDisplayOrder());
        if (dto.getChoiceOptions() != null) entity.setChoiceOptions(dto.getChoiceOptions());
        if (dto.getValidationRules() != null) entity.setValidationRules(dto.getValidationRules());
        if (dto.getHelpText() != null) entity.setHelpText(dto.getHelpText());
        if (dto.getPlaceholderText() != null) entity.setPlaceholderText(dto.getPlaceholderText());
        if (dto.getQuestionWeight() != null) entity.setQuestionWeight(dto.getQuestionWeight());
        if (dto.getScoringRules() != null) entity.setScoringRules(dto.getScoringRules());
        if (dto.getQuestionCategory() != null) entity.setQuestionCategory(dto.getQuestionCategory());
        if (dto.getIsAIAnalyzed() != null) entity.setIsAIAnalyzed(dto.getIsAIAnalyzed());
        if (dto.getQuestionVersion() != null) entity.setQuestionVersion(dto.getQuestionVersion());
        if (dto.getModifiedAfterEventStart() != null) entity.setModifiedAfterEventStart(dto.getModifiedAfterEventStart());
    }
}