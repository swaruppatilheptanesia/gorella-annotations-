package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "ChecklistTemplates",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_template_name", columnNames = {"TemplateName", "ActiveFlag"})
    },
    indexes = {
        @Index(name = "idx_industry", columnList = "Industry,ActiveFlag"),
        @Index(name = "idx_system_templates", columnList = "IsSystemTemplate,ActiveFlag"),
        @Index(name = "idx_usage_count", columnList = "UsageCount DESC")
    })
public class ChecklistTemplates extends BaseEntity {
    
    @Column(name = "TemplateName", length = 150, nullable = false)
    private String templateName;
    
    @Column(name = "TemplateDescription", columnDefinition = "TEXT")
    private String templateDescription;
    
    @Column(name = "Industry", length = 100)
    private String industry;
    
    @Column(name = "EventTypeTarget", length = 50)
    private String eventTypeTarget;
    
    @Column(name = "IsSystemTemplate")
    private Boolean isSystemTemplate = false;
    
    @Column(name = "UsageCount")
    private Integer usageCount = 0;
    
    @Column(name = "AverageCompletionTime")
    private Integer averageCompletionTime;
    
    @Column(name = "TemplateVersion")
    private Integer templateVersion = 1;
    
    public ChecklistTemplates() {
        super();
    }
    
    // Getters and Setters
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    
    public String getTemplateDescription() { return templateDescription; }
    public void setTemplateDescription(String templateDescription) { this.templateDescription = templateDescription; }
    
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    
    public String getEventTypeTarget() { return eventTypeTarget; }
    public void setEventTypeTarget(String eventTypeTarget) { this.eventTypeTarget = eventTypeTarget; }
    
    public Boolean getIsSystemTemplate() { return isSystemTemplate; }
    public void setIsSystemTemplate(Boolean isSystemTemplate) { this.isSystemTemplate = isSystemTemplate; }
    
    public Integer getUsageCount() { return usageCount; }
    public void setUsageCount(Integer usageCount) { this.usageCount = usageCount; }
    
    public Integer getAverageCompletionTime() { return averageCompletionTime; }
    public void setAverageCompletionTime(Integer averageCompletionTime) { this.averageCompletionTime = averageCompletionTime; }
    
    public Integer getTemplateVersion() { return templateVersion; }
    public void setTemplateVersion(Integer templateVersion) { this.templateVersion = templateVersion; }
}
