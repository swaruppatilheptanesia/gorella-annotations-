package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ChecklistQuestions", indexes = {
    @Index(name = "idx_template_questions", columnList = "ChecklistTemplateId,DisplayOrder,ActiveFlag"),
    @Index(name = "idx_event_questions", columnList = "EventId,DisplayOrder,ActiveFlag"),
    @Index(name = "idx_question_type", columnList = "QuestionType,ActiveFlag"),
    @Index(name = "idx_required_questions", columnList = "IsRequired,DisplayOrder"),
    @Index(name = "idx_ai_analyzed", columnList = "IsAIAnalyzed,QuestionWeight DESC")
})
public class ChecklistQuestions extends BaseEntity {
    
    @Column(name = "SourceType", length = 20, nullable = false)
    private String sourceType; // Template, Event
    
    @Column(name = "ChecklistTemplateId", length = 36)
    private String checklistTemplateId;
    
    @Column(name = "EventId", length = 36)
    private String eventId;
    
    @Column(name = "QuestionText", columnDefinition = "TEXT", nullable = false)
    private String questionText;
    
    @Column(name = "QuestionType", length = 20, nullable = false)
    private String questionType; // Text, Number, Date, SingleChoice, MultipleChoice
    
    @Column(name = "IsRequired")
    private Boolean isRequired = false;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    @Column(name = "ChoiceOptions", columnDefinition = "JSON")
    private String choiceOptions;
    
    @Column(name = "ValidationRules", columnDefinition = "JSON")
    private String validationRules;
    
    @Column(name = "HelpText", columnDefinition = "TEXT")
    private String helpText;
    
    @Column(name = "PlaceholderText", length = 200)
    private String placeholderText;
    
    @Column(name = "QuestionWeight", precision = 5, scale = 2)
    private BigDecimal questionWeight = new BigDecimal("1.00");
    
    @Column(name = "ScoringRules", columnDefinition = "JSON")
    private String scoringRules;
    
    @Column(name = "QuestionCategory", length = 50)
    private String questionCategory;
    
    @Column(name = "IsAIAnalyzed")
    private Boolean isAIAnalyzed = true;
    
    @Column(name = "QuestionVersion")
    private Integer questionVersion = 1;
    
    @Column(name = "ModifiedAfterEventStart")
    private Boolean modifiedAfterEventStart = false;
    
    public ChecklistQuestions() {
        super();
    }
    
    // Getters and Setters (abbreviated for space)
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    
    public String getChecklistTemplateId() { return checklistTemplateId; }
    public void setChecklistTemplateId(String checklistTemplateId) { this.checklistTemplateId = checklistTemplateId; }
    
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }
    
    public Boolean getIsRequired() { return isRequired; }
    public void setIsRequired(Boolean isRequired) { this.isRequired = isRequired; }
    
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    
    public String getChoiceOptions() { return choiceOptions; }
    public void setChoiceOptions(String choiceOptions) { this.choiceOptions = choiceOptions; }
    
    public String getValidationRules() { return validationRules; }
    public void setValidationRules(String validationRules) { this.validationRules = validationRules; }
    
    public String getHelpText() { return helpText; }
    public void setHelpText(String helpText) { this.helpText = helpText; }
    
    public String getPlaceholderText() { return placeholderText; }
    public void setPlaceholderText(String placeholderText) { this.placeholderText = placeholderText; }
    
    public BigDecimal getQuestionWeight() { return questionWeight; }
    public void setQuestionWeight(BigDecimal questionWeight) { this.questionWeight = questionWeight; }
    
    public String getScoringRules() { return scoringRules; }
    public void setScoringRules(String scoringRules) { this.scoringRules = scoringRules; }
    
    public String getQuestionCategory() { return questionCategory; }
    public void setQuestionCategory(String questionCategory) { this.questionCategory = questionCategory; }
    
    public Boolean getIsAIAnalyzed() { return isAIAnalyzed; }
    public void setIsAIAnalyzed(Boolean isAIAnalyzed) { this.isAIAnalyzed = isAIAnalyzed; }
    
    public Integer getQuestionVersion() { return questionVersion; }
    public void setQuestionVersion(Integer questionVersion) { this.questionVersion = questionVersion; }
    
    public Boolean getModifiedAfterEventStart() { return modifiedAfterEventStart; }
    public void setModifiedAfterEventStart(Boolean modifiedAfterEventStart) { this.modifiedAfterEventStart = modifiedAfterEventStart; }
}
