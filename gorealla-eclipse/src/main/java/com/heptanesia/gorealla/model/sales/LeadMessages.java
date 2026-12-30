package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "LeadMessages", indexes = {
    @Index(name = "idx_interaction_messages", columnList = "InteractionId,MessageTimestamp ASC"),
    @Index(name = "idx_message_type", columnList = "MessageType,MessageTimestamp DESC"),
    @Index(name = "idx_sender", columnList = "SenderType,SenderId,MessageTimestamp DESC"),
    @Index(name = "idx_parent_message", columnList = "ParentMessageId,MessageTimestamp ASC"),
    @Index(name = "idx_ai_processed", columnList = "IsProcessedByAI,MessageTimestamp DESC")
})
public class LeadMessages extends BaseEntity {
    
    @Column(name = "InteractionId", length = 36, nullable = false)
    private String interactionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InteractionId", insertable = false, updatable = false)
    private LeadInteractions interaction;
    
    @Column(name = "MessageType", length = 20, nullable = false)
    private String messageType; // Text, Audio, Image, System
    
    @Column(name = "MessageContent", columnDefinition = "TEXT")
    private String messageContent;
    
    @Column(name = "SenderType", length = 20, nullable = false)
    private String senderType; // TeamMember, ChatBot, System
    
    @Column(name = "SenderId", length = 36)
    private String senderId;
    
    @Column(name = "MediaType", length = 500)
    private String mediaType;
    
    @Column(name = "MediaPath", length = 500)
    private String mediaPath;
    
    @Column(name = "MediaSize")
    private Long mediaSize;
    
    @Column(name = "MediaDuration")
    private Integer mediaDuration;
    
    @Column(name = "MediaThumbnailPath", length = 500)
    private String mediaThumbnailPath;
    
    @Column(name = "MessageTimestamp")
    private LocalDateTime messageTimestamp;
    
    @Column(name = "IsEdited")
    private Boolean isEdited = false;
    
    @Column(name = "EditedTimestamp")
    private LocalDateTime editedTimestamp;
    
    @Column(name = "IsDeleted")
    private Boolean isDeleted = false;
    
    @Column(name = "DeletedTimestamp")
    private LocalDateTime deletedTimestamp;
    
    @Column(name = "ParentMessageId", length = 36)
    private String parentMessageId;
    
    @Column(name = "IsProcessedByAI")
    private Boolean isProcessedByAI = false;
    
    @Column(name = "AISentimentScore", precision = 5, scale = 2)
    private BigDecimal aiSentimentScore;
    
    @Column(name = "AIExtractedKeywords", columnDefinition = "JSON")
    private String aiExtractedKeywords;
    
    @Column(name= "MessageMetadata")
    private String messageMetadata;
    
    public LeadMessages() {
        super();
        this.messageTimestamp = LocalDateTime.now();
    }
    
    // Getters/Setters abbreviated
    public String getInteractionId() { return interactionId; }
    public void setInteractionId(String interactionId) { this.interactionId = interactionId; }
    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }
    public String getMessageContent() { return messageContent; }
    public void setMessageContent(String messageContent) { this.messageContent = messageContent; }
    public String getSenderType() { return senderType; }
    public void setSenderType(String senderType) { this.senderType = senderType; }
    public LocalDateTime getMessageTimestamp() { return messageTimestamp; }
    public void setMessageTimestamp(LocalDateTime messageTimestamp) { this.messageTimestamp = messageTimestamp; }
    public Boolean getIsProcessedByAI() { return isProcessedByAI; }
    public void setIsProcessedByAI(Boolean isProcessedByAI) { this.isProcessedByAI = isProcessedByAI; }

	public LeadInteractions getInteraction() {
		return interaction;
	}

	public void setInteraction(LeadInteractions interaction) {
		this.interaction = interaction;
	}

	public String getSenderId() {
		return senderId;
	}

	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}

	public String getMediaType() {
		return mediaType;
	}

	public void setMediaType(String mediaType) {
		this.mediaType = mediaType;
	}

	public String getMediaPath() {
		return mediaPath;
	}

	public void setMediaPath(String mediaPath) {
		this.mediaPath = mediaPath;
	}

	public Long getMediaSize() {
		return mediaSize;
	}

	public void setMediaSize(Long mediaSize) {
		this.mediaSize = mediaSize;
	}

	public Integer getMediaDuration() {
		return mediaDuration;
	}

	public void setMediaDuration(Integer mediaDuration) {
		this.mediaDuration = mediaDuration;
	}

	public String getMediaThumbnailPath() {
		return mediaThumbnailPath;
	}

	public void setMediaThumbnailPath(String mediaThumbnailPath) {
		this.mediaThumbnailPath = mediaThumbnailPath;
	}

	public Boolean getIsEdited() {
		return isEdited;
	}

	public void setIsEdited(Boolean isEdited) {
		this.isEdited = isEdited;
	}

	public LocalDateTime getEditedTimestamp() {
		return editedTimestamp;
	}

	public void setEditedTimestamp(LocalDateTime editedTimestamp) {
		this.editedTimestamp = editedTimestamp;
	}

	public Boolean getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	public LocalDateTime getDeletedTimestamp() {
		return deletedTimestamp;
	}

	public void setDeletedTimestamp(LocalDateTime deletedTimestamp) {
		this.deletedTimestamp = deletedTimestamp;
	}

	public String getParentMessageId() {
		return parentMessageId;
	}

	public void setParentMessageId(String parentMessageId) {
		this.parentMessageId = parentMessageId;
	}

	public BigDecimal getAiSentimentScore() {
		return aiSentimentScore;
	}

	public void setAiSentimentScore(BigDecimal aiSentimentScore) {
		this.aiSentimentScore = aiSentimentScore;
	}

	public String getAiExtractedKeywords() {
		return aiExtractedKeywords;
	}

	public void setAiExtractedKeywords(String aiExtractedKeywords) {
		this.aiExtractedKeywords = aiExtractedKeywords;
	}
    
	
	public String getMessageMetadata() { 
	    return messageMetadata; 
	}

	public void setMessageMetadata(String messageMetadata) { 
	    this.messageMetadata = messageMetadata; 
	}
    
    
}
