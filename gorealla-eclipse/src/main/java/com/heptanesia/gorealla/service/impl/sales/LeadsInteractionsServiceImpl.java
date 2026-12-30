package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadInteractionsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.LeadInteractions;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadInteractionsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@Transactional
public class LeadsInteractionsServiceImpl implements LeadInteractionsService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadsInteractionsServiceImpl.class);
    
    @Autowired
    private LeadInteractionsRepository leadInteractionsRepository;
    
    @Autowired
    private EventLeadsRepository eventLeadsRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ExternalPeopleRepository externalPeopleRepository;
    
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
    
    @Override
    public LeadInteractionsDTO createLeadInteraction(LeadInteractionsDTO leadInteractionsDTO) {
        logger.info("Creating new lead interaction for event lead: {}", leadInteractionsDTO.getEventLeadId());
        
        validateLeadInteraction(leadInteractionsDTO);
        
        LeadInteractions interaction = new LeadInteractions();
        mapDtoToEntity(leadInteractionsDTO, interaction);
        interaction.setInsertUser(getCurrentUserId());
        
        LeadInteractions savedInteraction = leadInteractionsRepository.save(interaction);
        
        return mapEntityToDto(savedInteraction);
    }
    
    @Override
    public LeadInteractionsDTO updateLeadInteraction(String recCode, LeadInteractionsDTO leadInteractionsDTO) {
        logger.info("Updating lead interaction: {}", recCode);
        
        LeadInteractions interaction = getLeadInteractionEntityById(recCode);
        
        mapDtoToEntity(leadInteractionsDTO, interaction);
        interaction.setUpdateUser(getCurrentUserId());
        
        LeadInteractions updatedInteraction = leadInteractionsRepository.save(interaction);
        
        return mapEntityToDto(updatedInteraction);
    }
    
    @Override
    public LeadInteractionsDTO getLeadInteractionById(String recCode) {
        LeadInteractions interaction = getLeadInteractionEntityById(recCode);
        return mapEntityToDto(interaction);
    }
    
    @Override
    public LeadInteractionsDTO getLeadInteractionByIdWithDetails(String recCode) {
        LeadInteractions interaction = leadInteractionsRepository.findByIdWithDetails(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadInteraction", recCode));
        return mapEntityToDto(interaction);
    }
    
    @Override
    public Page<LeadInteractionsDTO> getAllLeadInteractions(Pageable pageable) {
        return leadInteractionsRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteLeadInteraction(String recCode, String userId) {
        logger.info("Deleting lead interaction: {}", recCode);
        
        LeadInteractions interaction = getLeadInteractionEntityById(recCode);
        interaction.setActiveFlag(false);
        interaction.setUpdateUser(userId);
        leadInteractionsRepository.save(interaction);
    }
    
    @Override
    public List<LeadInteractionsDTO> getInteractionsByEventLead(String eventLeadId) {
        return leadInteractionsRepository.findByEventLeadId(eventLeadId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadInteractionsDTO> getInteractionsByEventLead(String eventLeadId, Pageable pageable) {
        return leadInteractionsRepository.findByEventLeadIdAndActiveFlag(eventLeadId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<LeadInteractionsDTO> getInteractionsByEventLeadAndStatus(String eventLeadId, String interactionStatus) {
        return leadInteractionsRepository.findByEventLeadIdAndInteractionStatusAndActiveFlag(
                eventLeadId, interactionStatus, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadInteractionsDTO> getActiveInteractions(String eventLeadId) {
        return leadInteractionsRepository.findByEventLeadIdAndInteractionStatusAndActiveFlag(
                eventLeadId, "Active", true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadInteractionsDTO> getCompletedInteractions(String eventLeadId) {
        return leadInteractionsRepository.findByEventLeadIdAndInteractionStatusAndActiveFlag(
                eventLeadId, "Completed", true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadInteractionsDTO> getInteractionsByTeamMember(String memberId) {
        return leadInteractionsRepository.findByTeamMemberId(memberId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadInteractionsDTO> getInteractionsByTeamMember(String memberId, Pageable pageable) {
        return leadInteractionsRepository.findByTeamMemberId(memberId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<LeadInteractionsDTO> getActiveInteractionsByTeamMember(String memberId) {
        return leadInteractionsRepository.findActiveByTeamMemberId(memberId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadInteractionsDTO> getInteractionsByEventLeadAndType(String eventLeadId, String interactionType) {
        return leadInteractionsRepository.findByEventLeadIdAndInteractionTypeAndActiveFlag(
                eventLeadId, interactionType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadInteractionsDTO> getInteractionsByDateRange(String eventLeadId, LocalDateTime startDate, LocalDateTime endDate) {
        return leadInteractionsRepository.findByDateRange(eventLeadId, startDate, endDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<LeadInteractionsDTO> getRecentInteractions(String eventLeadId, LocalDateTime sinceDate) {
        return leadInteractionsRepository.findRecentInteractions(eventLeadId, sinceDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
 
    
    // Helper methods
    
    private LeadInteractions getLeadInteractionEntityById(String recCode) {
        return leadInteractionsRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("LeadInteraction", recCode));
    }
    
    private void validateLeadInteraction(LeadInteractionsDTO dto) {
        if (!eventLeadsRepository.existsById(dto.getEventLeadId())) {
            throw new ResourceNotFoundException("EventLead", dto.getEventLeadId());
        }
        
        if ("User".equals(dto.getTeamMemberType())) {
            if (dto.getUserId() == null) {
                throw new ValidationException("UserId is required when TeamMemberType is User");
            }
            if (!userRepository.existsById(dto.getUserId())) {
                throw new ResourceNotFoundException("User", dto.getUserId());
            }
        } else if ("ExternalPerson".equals(dto.getTeamMemberType())) {
            if (dto.getExternalPersonId() == null) {
                throw new ValidationException("ExternalPersonId is required when TeamMemberType is ExternalPerson");
            }
            if (!externalPeopleRepository.existsById(dto.getExternalPersonId())) {
                throw new ResourceNotFoundException("ExternalPerson", dto.getExternalPersonId());
            }
        }
    }
    
    private LeadInteractionsDTO mapEntityToDto(LeadInteractions entity) {
        LeadInteractionsDTO dto = new LeadInteractionsDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEventLeadId(entity.getEventLeadId());
        dto.setInteractionType(entity.getInteractionType());
        dto.setInteractionStatus(entity.getInteractionStatus());
        dto.setTeamMemberType(entity.getTeamMemberType());
        dto.setUserId(entity.getUserId());
        dto.setExternalPersonId(entity.getExternalPersonId());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setDuration(entity.getDuration());
        dto.setMessageCount(entity.getMessageCount());
        dto.setQuestionsAsked(entity.getQuestionsAsked());
        dto.setQuestionsAnswered(entity.getQuestionsAnswered());
        dto.setMediaUploaded(entity.getMediaUploaded());
        dto.setAudioNotesCount(entity.getAudioNotesCount());
        dto.setCompletionQuality(entity.getCompletionQuality());
        dto.setMissedMandatoryQuestions(entity.getMissedMandatoryQuestions());
        dto.setInteractionLocation(entity.getInteractionLocation());
        dto.setDeviceType(entity.getDeviceType());
        dto.setInteractionNotes(entity.getInteractionNotes());
        dto.setSummaryHistory(entity.getSummaryHistory());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Set team member name from relationships
//        if (entity.getUser() != null) {
//            dto.setTeamMemberName(entity.getUser().getShortName());
//        } else if (entity.getExternalPerson() != null) {
//            dto.setTeamMemberName(entity.getExternalPerson().getShortName());
//        }
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadInteractionsDTO dto, LeadInteractions entity) {
        if (dto.getEventLeadId() != null) entity.setEventLeadId(dto.getEventLeadId());
        if (dto.getInteractionType() != null) entity.setInteractionType(dto.getInteractionType());
        if (dto.getInteractionStatus() != null) entity.setInteractionStatus(dto.getInteractionStatus());
        if (dto.getTeamMemberType() != null) entity.setTeamMemberType(dto.getTeamMemberType());
        if (dto.getUserId() != null) entity.setUserId(dto.getUserId());
        if (dto.getExternalPersonId() != null) entity.setExternalPersonId(dto.getExternalPersonId());
        if (dto.getStartTime() != null) entity.setStartTime(dto.getStartTime());
        if (dto.getEndTime() != null) entity.setEndTime(dto.getEndTime());
        if (dto.getDuration() != null) entity.setDuration(dto.getDuration());
        if (dto.getMessageCount() != null) entity.setMessageCount(dto.getMessageCount());
        if (dto.getQuestionsAsked() != null) entity.setQuestionsAsked(dto.getQuestionsAsked());
        if (dto.getQuestionsAnswered() != null) entity.setQuestionsAnswered(dto.getQuestionsAnswered());
        if (dto.getMediaUploaded() != null) entity.setMediaUploaded(dto.getMediaUploaded());
        if (dto.getAudioNotesCount() != null) entity.setAudioNotesCount(dto.getAudioNotesCount());
        if (dto.getCompletionQuality() != null) entity.setCompletionQuality(dto.getCompletionQuality());
        if (dto.getMissedMandatoryQuestions() != null) entity.setMissedMandatoryQuestions(dto.getMissedMandatoryQuestions());
        if (dto.getInteractionLocation() != null) entity.setInteractionLocation(dto.getInteractionLocation());
        if (dto.getDeviceType() != null) entity.setDeviceType(dto.getDeviceType());
        if (dto.getInteractionNotes() != null) entity.setInteractionNotes(dto.getInteractionNotes());
        if (dto.getSummaryHistory() != null) {
            entity.setSummaryHistory(dto.getSummaryHistory());
        }
    }

	@Override
	public LeadInteractionsDTO getLatestInteraction(String eventLeadId, Pageable pageable) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadInteractionsDTO> getInteractionsByEventLeadAndQuality(String eventLeadId,
			String completionQuality) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadInteractionsDTO> getHighQualityInteractions(String eventLeadId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadInteractionsDTO> getLongInteractions(String eventLeadId, Integer minDuration) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadInteractionsDTO> getInteractionsWithMissedQuestions(String eventLeadId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void completeInteraction(String recCode, LocalDateTime endTime, Integer duration, String quality,
			String userId) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void updateCounters(String recCode, Integer messageCount, Integer questionsAsked, Integer questionsAnswered,
			Integer mediaUploaded, Integer audioNotesCount) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void incrementMessageCount(String recCode) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Object[] getInteractionSummary(String eventLeadId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Object[]> getCountByStatus(String eventLeadId) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * Create LeadInteraction specifically for chat conversations
	 * Sets appropriate defaults for conversation-based interactions
	 */
	@Override
	public LeadInteractionsDTO createForConversation(String eventLeadId, String teamMemberType, String teamMemberId) {
	    logger.info("Creating interaction for conversation: eventLeadId={}, teamMemberType={}, teamMemberId={}", 
	               eventLeadId, teamMemberType, teamMemberId);
	    
	    try {
	        // Validate that EventLead exists
	        if (!eventLeadsRepository.existsById(eventLeadId)) {
	            throw new ResourceNotFoundException("EventLead not found with ID: " + eventLeadId, teamMemberId);
	        }
	        
	        // Create new LeadInteraction entity
	        LeadInteractions interaction = new LeadInteractions();
	        
	        // Set basic fields
	        interaction.setEventLeadId(eventLeadId);
	        interaction.setInteractionType("Initial Contact");
	        interaction.setInteractionStatus("Active");
	        
	        // Set team member info
	        interaction.setTeamMemberType(teamMemberType); // "User" or "ExternalPerson"
	        if ("User".equals(teamMemberType)) {
	            interaction.setUserId(teamMemberId);
	        } else if ("ExternalPerson".equals(teamMemberType)) {
	            interaction.setExternalPersonId(teamMemberId);
	        }
	        
	        // Set timestamps
	        interaction.setStartTime(LocalDateTime.now());
	        
	        // Set counters
	        interaction.setMessageCount(0);
	        interaction.setQuestionsAsked(0);
	        interaction.setQuestionsAnswered(0);
	        interaction.setMediaUploaded(0);
	        interaction.setAudioNotesCount(0);
	        interaction.setMissedMandatoryQuestions(0);
	        
	        // Set flags
	        interaction.setActiveFlag(true);
	        
	        // Set audit fields
	        interaction.setInsertUser(teamMemberId);
	        interaction.setInsertDate(LocalDateTime.now());
	        interaction.setRecCode(UUID.randomUUID().toString());
	        
	        // Save to database
	        LeadInteractions savedInteraction = leadInteractionsRepository.save(interaction);
	        
	        // Convert to DTO
	        LeadInteractionsDTO dto = mapEntityToDto(savedInteraction);
	        
	        logger.info("Interaction created successfully with ID: {}", savedInteraction.getRecCode());
	        
	        return dto;
	        
	    } catch (ResourceNotFoundException e) {
	        throw e;
	    } catch (Exception e) {
	        logger.error("Error creating interaction for conversation: ", e);
	        throw new ServerErrorException("Failed to create interaction: " + e.getMessage());
	    }
	}

	/**
	 * Update the summary field of an interaction
	 */
	@Override
	public LeadInteractionsDTO updateSummary(String interactionId, String summary) {
	    logger.info("Updating summary for interaction: {}", interactionId);
	    
	    try {
	        // Get existing interaction
	        LeadInteractions interaction = leadInteractionsRepository.findByRecCodeAndActiveFlag(
	            interactionId, true
	        ).orElseThrow(() -> new ResourceNotFoundException(
	            "Interaction not found with ID: " + interactionId, summary
	        ));
	        
	        // Update summary
	        interaction.setInteractionNotes(summary); // Using interactionNotes field for summary
	        interaction.setUpdateDate(LocalDateTime.now());
	        
	        // Save
	        LeadInteractions updated = leadInteractionsRepository.save(interaction);
	        
	        // Convert to DTO
	        LeadInteractionsDTO dto = mapEntityToDto(updated);
	        
	        logger.info("Interaction summary updated successfully");
	        
	        return dto;
	        
	    } catch (ResourceNotFoundException e) {
	        throw e;
	    } catch (Exception e) {
	        logger.error("Error updating interaction summary: ", e);
	        throw new ServerErrorException("Failed to update interaction summary: " + e.getMessage());
	    }
	}

	/**
	 * Get the interaction for a specific EventLead
	 * Returns the most recent or active interaction
	 */
	@Override
	public LeadInteractionsDTO getByEventLeadId(String eventLeadId) {
	    logger.info("Getting interaction for EventLead: {}", eventLeadId);
	    
	    try {
	        // Get interactions for this EventLead
	        List<LeadInteractions> interactions = leadInteractionsRepository.findByEventLeadId(
	            eventLeadId, true
	        );
	        
	        if (interactions == null || interactions.isEmpty()) {
	            logger.warn("No interactions found for EventLead: {}", eventLeadId);
	            return null;
	        }
	        
	        // Return the first one (most recent due to ORDER BY in repository)
	        LeadInteractions interaction = interactions.get(0);
	        
	        // Convert to DTO
	        LeadInteractionsDTO dto = mapEntityToDto(interaction);
	        
	        logger.info("Found interaction: {}", interaction.getRecCode());
	        
	        return dto;
	        
	    } catch (Exception e) {
	        logger.error("Error getting interaction by EventLeadId: ", e);
	        throw new ServerErrorException("Failed to get interaction: " + e.getMessage());
	    }
	}
}
