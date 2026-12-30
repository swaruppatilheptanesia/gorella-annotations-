package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.LeadsDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.Leads;
import com.heptanesia.gorealla.repository.LeadsRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.LeadsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeadsServiceImpl implements LeadsService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeadsServiceImpl.class);
    
    @Autowired
    private LeadsRepository leadsRepository;
    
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
    public LeadsDTO createLead(LeadsDTO leadsDTO) {
        logger.info("Creating new lead: {}", leadsDTO.getEmail());
        
        validateLead(leadsDTO, null);
        
        Leads lead = new Leads();
        mapDtoToEntity(leadsDTO, lead);
        
        if (leadsDTO.getEmail() != null) {
            lead.setEmailHash(generateHash(leadsDTO.getEmail()));
        }
        if (leadsDTO.getMobile() != null) {
            lead.setMobileHash(generateHash(leadsDTO.getMobile()));
        }
        
        lead.setInsertUser(getCurrentUserId());
        
        Leads savedLead = leadsRepository.save(lead);
        
        return mapEntityToDto(savedLead);
    }
    
    @Override
    public LeadsDTO updateLead(String recCode, LeadsDTO leadsDTO) {
        logger.info("Updating lead: {}", recCode);
        
        Leads lead = getLeadEntityById(recCode);
        
        validateLead(leadsDTO, recCode);
        
        mapDtoToEntity(leadsDTO, lead);
        
        if (leadsDTO.getEmail() != null && !leadsDTO.getEmail().equals(lead.getEmail())) {
            lead.setEmailHash(generateHash(leadsDTO.getEmail()));
        }
        if (leadsDTO.getMobile() != null && !leadsDTO.getMobile().equals(lead.getMobile())) {
            lead.setMobileHash(generateHash(leadsDTO.getMobile()));
        }
        
        lead.setUpdateUser(getCurrentUserId());
        
        Leads updatedLead = leadsRepository.save(lead);
        
        return mapEntityToDto(updatedLead);
    }
    
    @Override
    public LeadsDTO getLeadById(String recCode) {
        Leads lead = getLeadEntityById(recCode);
        return mapEntityToDto(lead);
    }
    
    @Override
    public LeadsDTO getLeadByEmail(String email) {
        Leads lead = leadsRepository.findByEmailAndActiveFlag(email, true)
                .orElseThrow(() -> new ResourceNotFoundException("Lead with email", email));
        return mapEntityToDto(lead);
    }
    
    @Override
    public LeadsDTO getLeadByMobile(String mobile) {
        Leads lead = leadsRepository.findByMobileAndActiveFlag(mobile, true)
                .orElseThrow(() -> new ResourceNotFoundException("Lead with mobile", mobile));
        return mapEntityToDto(lead);
    }
    
    
    @Override
    public Page<LeadsDTO> getAllLeads(Pageable pageable) {
        return leadsRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteLead(String recCode, String userId) {
        logger.info("Deleting lead: {}", recCode);
        
        Leads lead = getLeadEntityById(recCode);
        lead.setActiveFlag(false);
        lead.setUpdateUser(userId);
        leadsRepository.save(lead);
    }
    
    @Override
    public Page<LeadsDTO> searchLeads(String searchTerm, Pageable pageable) {
        return leadsRepository.searchLeads(searchTerm, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<LeadsDTO> getLeadsByCompany(String companyName) {
        return leadsRepository.findByCompanyNameAndActiveFlag(companyName, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadsDTO> getLeadsByCompany(String companyName, Pageable pageable) {
        return leadsRepository.findByCompanyNameAndActiveFlag(companyName, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<LeadsDTO> getLeadsByIndustry(String industry) {
        return leadsRepository.findByIndustryAndActiveFlag(industry, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadsDTO> getLeadsByIndustry(String industry, Pageable pageable) {
        return leadsRepository.findByIndustryAndActiveFlag(industry, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<String> getDistinctIndustries() {
        return leadsRepository.findDistinctIndustries(true);
    }
    
    @Override
    public List<Object[]> getCountByIndustry() {
        return leadsRepository.countByIndustry(true);
    }
    
    @Override
    public List<LeadsDTO> getLeadsByOriginalSource(String originalSource) {
        return leadsRepository.findByOriginalSourceAndActiveFlag(originalSource, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object[]> getCountByOriginalSource() {
        return leadsRepository.countByOriginalSource(true);
    }
    
    @Override
    public List<LeadsDTO> getLeadsByFirstCapturedEvent(String eventId) {
        return leadsRepository.findByFirstCapturedEventIdAndActiveFlag(eventId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<LeadsDTO> getLeadsByFirstCapturedEvent(String eventId, Pageable pageable) {
        return leadsRepository.findByFirstCapturedEventIdAndActiveFlag(eventId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<LeadsDTO> getLeadsByDesignation(String designation) {
        return leadsRepository.findByDesignationAndActiveFlag(designation, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<String> getDistinctDesignations() {
        return leadsRepository.findDistinctDesignations(true);
    }
    
    @Override
    public void updateLeadNotes(String recCode, String leadNotes, String userId) {
        Leads lead = getLeadEntityById(recCode);
        lead.setLeadNotes(leadNotes);
        lead.setUpdateUser(userId);
        leadsRepository.save(lead);
    }
    
    @Override
    public boolean isEmailExists(String email) {
        return leadsRepository.existsByEmailAndActiveFlag(email, true);
    }
    
    @Override
    public boolean isMobileExists(String mobile) {
        return leadsRepository.existsByMobileAndActiveFlag(mobile, true);
    }
    
    @Override
    public boolean isEmailOrMobileExists(String email, String mobile) {
        return leadsRepository.existsByEmailOrMobile(email, mobile);
    }
    
    @Override
    public boolean isLeadExistsByNameAndCompany(String fullName, String companyName, String excludeId) {
        if (excludeId != null && !excludeId.isEmpty()) {
            return leadsRepository.existsByNameAndCompany(
                    fullName, companyName, excludeId);
        }
        return leadsRepository.existsByNameAndCompany(fullName, companyName, excludeId);
    }
    
    @Override
    public Object[] getLeadsSummary() {
        return leadsRepository.getLeadsSummary(true);
    }
    
    @Override
    public List<Object[]> getSourceBreakdown() {
        return leadsRepository.getSourceBreakdown(true);
    }
    
    // Helper methods
    
    private Leads getLeadEntityById(String recCode) {
        return leadsRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", recCode));
    }
    
    private void validateLead(LeadsDTO dto, String excludeId) {
        if (dto.getEmail() != null) {
            boolean emailExists;
            if (excludeId != null) {
                emailExists = leadsRepository.existsByEmailAndActiveFlag(
                        dto.getEmail(), true);
            } else {
                emailExists = leadsRepository.existsByEmailAndActiveFlag(dto.getEmail(), true);
            }
            
            if (emailExists) {
                throw new DuplicateResourceException("Lead", "email", dto.getEmail());
            }
        }
        
        if (dto.getMobile() != null) {
            boolean mobileExists;
            if (excludeId != null) {
                mobileExists = leadsRepository.existsByMobileAndActiveFlag(
                        dto.getMobile(), true);
            } else {
                mobileExists = leadsRepository.existsByMobileAndActiveFlag(dto.getMobile(), true);
            }
            
            if (mobileExists) {
                throw new DuplicateResourceException("Lead", "mobile", dto.getMobile());
            }
        }
    }
    
    private String generateHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.toLowerCase().trim().getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error("Error generating hash", e);
            return null;
        }
    }
    
    private LeadsDTO mapEntityToDto(Leads entity) {
        LeadsDTO dto = new LeadsDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setFullName(entity.getFullName());
        dto.setEmail(entity.getEmail());
        dto.setMobile(entity.getMobile());
        dto.setAlternateMobile(entity.getAlternateMobile());
        dto.setCompanyName(entity.getCompanyName());
        dto.setDesignation(entity.getDesignation());
        dto.setDepartment(entity.getDepartment());
        dto.setIndustry(entity.getIndustry());
        dto.setLinkedInProfile(entity.getLinkedInProfile());
        dto.setWebsite(entity.getWebsite());
        dto.setAddress(entity.getAddress());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setCountry(entity.getCountry());
        dto.setOriginalSource(entity.getOriginalSource());
        dto.setFirstCapturedEventId(entity.getFirstCapturedEventId());
        dto.setLeadTags(entity.getLeadTags());
        dto.setLeadNotes(entity.getLeadNotes());
        dto.setEmailHash(entity.getEmailHash());
        dto.setMobileHash(entity.getMobileHash());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        if (entity.getFirstCapturedEvent() != null) {
            dto.setFirstCapturedEventName(entity.getFirstCapturedEvent().getEventName());
        }
        
        return dto;
    }
    
    private void mapDtoToEntity(LeadsDTO dto, Leads entity) {
        if (dto.getFullName() != null) entity.setFullName(dto.getFullName());
        if (dto.getEmail() != null) entity.setEmail(dto.getEmail());
        if (dto.getMobile() != null) entity.setMobile(dto.getMobile());
        if (dto.getAlternateMobile() != null) entity.setAlternateMobile(dto.getAlternateMobile());
        if (dto.getCompanyName() != null) entity.setCompanyName(dto.getCompanyName());
        if (dto.getDesignation() != null) entity.setDesignation(dto.getDesignation());
        if (dto.getDepartment() != null) entity.setDepartment(dto.getDepartment());
        if (dto.getIndustry() != null) entity.setIndustry(dto.getIndustry());
        if (dto.getLinkedInProfile() != null) entity.setLinkedInProfile(dto.getLinkedInProfile());
        if (dto.getWebsite() != null) entity.setWebsite(dto.getWebsite());
        if (dto.getAddress() != null) entity.setAddress(dto.getAddress());
        if (dto.getCity() != null) entity.setCity(dto.getCity());
        if (dto.getState() != null) entity.setState(dto.getState());
        if (dto.getCountry() != null) entity.setCountry(dto.getCountry());
        if (dto.getOriginalSource() != null) entity.setOriginalSource(dto.getOriginalSource());
        if (dto.getFirstCapturedEventId() != null) entity.setFirstCapturedEventId(dto.getFirstCapturedEventId());
        if (dto.getLeadTags() != null) entity.setLeadTags(dto.getLeadTags());
        if (dto.getLeadNotes() != null) entity.setLeadNotes(dto.getLeadNotes());
    }

	@Override
	public LeadsDTO getLeadByEmailOrMobile(String identifier) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public LeadsDTO getLeadByEmailHash(String emailHash) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public LeadsDTO getLeadByMobileHash(String mobileHash) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadsDTO> getPotentialDuplicates(String fullName, String companyName) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<String> getDistinctCompanies() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Object[]> getCountByCompany() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadsDTO> fulltextSearchLeads(String searchTerm) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Page<LeadsDTO> searchLeadsWithFilters(String searchTerm, String companyName, String industry, String city,
			String originalSource, Pageable pageable) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadsDTO> getLeadsByCity(String city) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Page<LeadsDTO> getLeadsByCity(String city, Pageable pageable) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadsDTO> getLeadsByState(String state) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LeadsDTO> getLeadsByCountry(String country) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<String> getDistinctCities() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<String> getDistinctStates() {
		// TODO Auto-generated method stub
		return null;
	}
}