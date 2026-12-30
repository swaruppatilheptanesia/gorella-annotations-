package com.heptanesia.gorealla.dto.notification;

// ===== TEMPLATE TYPE ENUM =====
public enum TemplateType {
    // Node-related templates
    NODE_PROGRESS("Node Progress Update"),
    NODE_STATUS_CHANGE("Node Status Change"),
    NODE_CREATION("Node Created"),
    NODE_COMPLETION("Node Completed"),
    
    // Task-related templates
    TASK_ASSIGNMENT("Task Assignment"),
    TASK_STATUS_CHANGE("Task Status Change"),
    TASK_COMPLETION("Task Completion"),
    TASK_OVERDUE("Task Overdue"),
    
    // Assignment-related templates
    ASSIGNMENT_CREATED("Assignment Created"),
    ASSIGNMENT_CHANGED("Assignment Changed"),
    ASSIGNMENT_ENDED("Assignment Ended"),
    
    // Note-related templates
    NOTE_CREATED("Note Created"),
    NOTE_IMPORTANT("Important Note"),
    NOTE_MENTION("Note Mention"),
    
    // Gallery-related templates
    MEDIA_UPLOADED("Media Uploaded"),
    MEDIA_UPDATED("Media Updated"),
    
    // Chat-related templates
    CHAT_MESSAGE("Chat Message"),
    CHAT_MENTION("Chat Mention"),
    
    // System templates
    SYSTEM_ALERT("System Alert"),
    SYSTEM_MAINTENANCE("System Maintenance"),
    WELCOME_MESSAGE("Welcome Message"),
    
    // Custom templates
    CUSTOM("Custom Template");

    private final String description;

    TemplateType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
