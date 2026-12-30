package com.heptanesia.gorealla.dto.property;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PropertyGroupDTO {
    private String groupName;
    private List<PropertyDefinitionDTO> properties;
    private Integer displayOrder;
    
    // Getters and Setters
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    
    public List<PropertyDefinitionDTO> getProperties() {
        return properties;
    }
    
    public void setProperties(List<PropertyDefinitionDTO> properties) {
        this.properties = properties;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}