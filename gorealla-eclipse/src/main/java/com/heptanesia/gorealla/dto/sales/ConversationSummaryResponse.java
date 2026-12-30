package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for conversation summary generation
 * Contains structured data for AI summarization
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConversationSummaryResponse {
    
    private String eventLeadId;
    private String interactionId;
    
    // Previous summaries history
    private List<SummaryEntry> previousSummaries;
    
    // New messages to summarize
    private List<LeadMessagesDTO> newMessages;
    
    // Metadata
    private Integer totalMessages;
    private Integer newMessageCount;
    private LocalDateTime lastSummaryTimestamp;
    private LocalDateTime firstNewMessageTimestamp;
    private LocalDateTime lastNewMessageTimestamp;
    
    // Structured text for AI
    private String structuredChatData;
    
    public ConversationSummaryResponse() {
    }
    
    // Inner class for summary entries
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SummaryEntry {
        private String summary;
        private LocalDateTime timestamp;
        private Integer messageCount;
        private String messageIdRange;
        
        public SummaryEntry() {
        }
        
        public SummaryEntry(String summary, LocalDateTime timestamp, Integer messageCount, String messageIdRange) {
            this.summary = summary;
            this.timestamp = timestamp;
            this.messageCount = messageCount;
            this.messageIdRange = messageIdRange;
        }
        
        // Getters and Setters
        public String getSummary() {
            return summary;
        }
        
        public void setSummary(String summary) {
            this.summary = summary;
        }
        
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
        
        public Integer getMessageCount() {
            return messageCount;
        }
        
        public void setMessageCount(Integer messageCount) {
            this.messageCount = messageCount;
        }
        
        public String getMessageIdRange() {
            return messageIdRange;
        }
        
        public void setMessageIdRange(String messageIdRange) {
            this.messageIdRange = messageIdRange;
        }
    }
    
    // Getters and Setters
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public String getInteractionId() {
        return interactionId;
    }
    
    public void setInteractionId(String interactionId) {
        this.interactionId = interactionId;
    }
    
    public List<SummaryEntry> getPreviousSummaries() {
        return previousSummaries;
    }
    
    public void setPreviousSummaries(List<SummaryEntry> previousSummaries) {
        this.previousSummaries = previousSummaries;
    }
    
    public List<LeadMessagesDTO> getNewMessages() {
        return newMessages;
    }
    
    public void setNewMessages(List<LeadMessagesDTO> newMessages) {
        this.newMessages = newMessages;
    }
    
    public Integer getTotalMessages() {
        return totalMessages;
    }
    
    public void setTotalMessages(Integer totalMessages) {
        this.totalMessages = totalMessages;
    }
    
    public Integer getNewMessageCount() {
        return newMessageCount;
    }
    
    public void setNewMessageCount(Integer newMessageCount) {
        this.newMessageCount = newMessageCount;
    }
    
    public LocalDateTime getLastSummaryTimestamp() {
        return lastSummaryTimestamp;
    }
    
    public void setLastSummaryTimestamp(LocalDateTime lastSummaryTimestamp) {
        this.lastSummaryTimestamp = lastSummaryTimestamp;
    }
    
    public LocalDateTime getFirstNewMessageTimestamp() {
        return firstNewMessageTimestamp;
    }
    
    public void setFirstNewMessageTimestamp(LocalDateTime firstNewMessageTimestamp) {
        this.firstNewMessageTimestamp = firstNewMessageTimestamp;
    }
    
    public LocalDateTime getLastNewMessageTimestamp() {
        return lastNewMessageTimestamp;
    }
    
    public void setLastNewMessageTimestamp(LocalDateTime lastNewMessageTimestamp) {
        this.lastNewMessageTimestamp = lastNewMessageTimestamp;
    }
    
    public String getStructuredChatData() {
        return structuredChatData;
    }
    
    public void setStructuredChatData(String structuredChatData) {
        this.structuredChatData = structuredChatData;
    }
}