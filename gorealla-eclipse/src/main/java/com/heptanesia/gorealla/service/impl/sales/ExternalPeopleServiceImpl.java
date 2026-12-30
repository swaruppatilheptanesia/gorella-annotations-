package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.ExternalPeopleDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.ExternalPeople;
import com.heptanesia.gorealla.repository.ExternalPeopleRepository;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.ExternalPeopleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public  class ExternalPeopleServiceImpl implements ExternalPeopleService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExternalPeopleServiceImpl.class);
    
    @Autowired
    private ExternalPeopleRepository externalPeopleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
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
    public ExternalPeopleDTO createExternalPerson(ExternalPeopleDTO externalPeopleDTO) {
        logger.info("Creating new external person: {}", externalPeopleDTO.getEmail());
        
        validateExternalPerson(externalPeopleDTO, null);
        
        ExternalPeople externalPerson = new ExternalPeople();
        mapDtoToEntity(externalPeopleDTO, externalPerson);
        
        if (externalPeopleDTO.getPassword() != null) {
            externalPerson.setPassword(passwordEncoder.encode(externalPeopleDTO.getPassword()));
        }
        
        externalPerson.setInsertUser(getCurrentUserId());
        
        ExternalPeople savedPerson = externalPeopleRepository.save(externalPerson);
        
        return mapEntityToDto(savedPerson);
    }
    
    @Override
    public ExternalPeopleDTO updateExternalPerson(String recCode, ExternalPeopleDTO externalPeopleDTO) {
        logger.info("Updating external person: {}", recCode);
        
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        
        validateExternalPerson(externalPeopleDTO, recCode);
        
        mapDtoToEntity(externalPeopleDTO, externalPerson);
        
        if (externalPeopleDTO.getPassword() != null && !externalPeopleDTO.getPassword().isEmpty()) {
            externalPerson.setPassword(passwordEncoder.encode(externalPeopleDTO.getPassword()));
        }
        
        externalPerson.setUpdateUser(getCurrentUserId());
        
        ExternalPeople updatedPerson = externalPeopleRepository.save(externalPerson);
        
        return mapEntityToDto(updatedPerson);
    }
    
    @Override
    public ExternalPeopleDTO getExternalPersonById(String recCode) {
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        return mapEntityToDto(externalPerson);
    }
    
    @Override
    public ExternalPeopleDTO getExternalPersonByEmail(String email) {
        ExternalPeople externalPerson = externalPeopleRepository.findByEmailAndActiveFlag(email, true)
                .orElseThrow(() -> new ResourceNotFoundException("ExternalPerson with email", email));
        return mapEntityToDto(externalPerson);
    }
    
    @Override
    public ExternalPeopleDTO getExternalPersonByMobile(String mobile) {
        ExternalPeople externalPerson = externalPeopleRepository.findByMobileAndActiveFlag(mobile, true)
                .orElseThrow(() -> new ResourceNotFoundException("ExternalPerson with mobile", mobile));
        return mapEntityToDto(externalPerson);
    }
    
    @Override
    public ExternalPeopleDTO getExternalPersonByMobileOrEmail(String identifier) {
        ExternalPeople externalPerson = externalPeopleRepository.findByMobileOrEmailAndActiveFlag(identifier, true)
                .orElseThrow(() -> new ResourceNotFoundException("ExternalPerson", identifier));
        return mapEntityToDto(externalPerson);
    }
    
    @Override
    public Page<ExternalPeopleDTO> getAllExternalPeople(Pageable pageable) {
        return externalPeopleRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void deleteExternalPerson(String recCode, String userId) {
        logger.info("Deleting external person: {}", recCode);
        
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        externalPerson.setActiveFlag(false);
        externalPerson.setUpdateUser(userId);
        externalPeopleRepository.save(externalPerson);
    }
    
    @Override
    public Page<ExternalPeopleDTO> searchExternalPeople(String searchTerm, Pageable pageable) {
        return externalPeopleRepository.searchExternalPeople(searchTerm, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<ExternalPeopleDTO> getExternalPeopleByCompany(String companyName) {
        return externalPeopleRepository.findByCompanyNameAndActiveFlag(companyName, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ExternalPeopleDTO> getExternalPeopleByStatus(String status, Pageable pageable) {
        return externalPeopleRepository.findByPersonStatusAndActiveFlag(status, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<ExternalPeopleDTO> getExternalPeopleByStatus(String personStatus) {
        return externalPeopleRepository.findByPersonStatusAndActiveFlag(personStatus, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ExternalPeopleDTO> getActiveExternalPeople() {
        return externalPeopleRepository.findActiveExternalPeople(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ExternalPeopleDTO> searchExternalPeopleWithFilters(
            String searchTerm,
            String personStatus,
            String companyName,
            Pageable pageable) {
        return externalPeopleRepository.searchWithFilters(searchTerm, personStatus, companyName, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<ExternalPeopleDTO> getExternalPeopleByCompany(String companyName, Pageable pageable) {
        return externalPeopleRepository.findByCompanyNameAndActiveFlag(companyName, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<Object[]> getCountByCompany() {
        return externalPeopleRepository.countByCompany(true);
    }
    
    @Override
    public void clearOTP(String recCode) {
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        externalPerson.clearOTP();
        externalPeopleRepository.save(externalPerson);
    }
    
    @Override
    public void resetLoginAttempts(String recCode) {
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        externalPerson.resetLoginAttempts();
        externalPeopleRepository.save(externalPerson);
    }
    
    @Override
    public void lockAccount(String recCode, LocalDateTime accountLockedUntil) {
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        externalPerson.setIsAccountLocked(true);
        externalPerson.setAccountLockedUntil(accountLockedUntil);
        externalPeopleRepository.save(externalPerson);
    }
    
    @Override
    public void unlockAccount(String recCode) {
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        externalPerson.setIsAccountLocked(false);
        externalPerson.setAccountLockedUntil(null);
        externalPerson.resetLoginAttempts();
        externalPeopleRepository.save(externalPerson);
    }
    
    @Override
    public List<ExternalPeopleDTO> getExternalPeopleWithExpiredOTP(LocalDateTime currentTime) {
        return externalPeopleRepository.findWithExpiredOTP(currentTime)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ExternalPeopleDTO> getUnverifiedExternalPeople() {
        return externalPeopleRepository.findUnverified(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Object[] getVerificationStatistics() {
        return externalPeopleRepository.getVerificationStatistics(true);
    }
    
    @Override
    public void updatePersonStatus(String recCode, String personStatus, String userId) {
        ExternalPeople externalPerson = getExternalPersonEntityById(recCode);
        externalPerson.setPersonStatus(personStatus);
        externalPerson.setUpdateUser(userId);
        externalPeopleRepository.save(externalPerson);
    }
    
    @Override
    public boolean isEmailExistsExcluding(String email, String excludeId) {
        ExternalPeople existing = externalPeopleRepository.findByEmailAndActiveFlag(email, true).orElse(null);
        return existing != null && !existing.getRecCode().equals(excludeId);
    }
    
    @Override
    public boolean isMobileExistsExcluding(String mobile, String excludeId) {
        ExternalPeople existing = externalPeopleRepository.findByMobileAndActiveFlag(mobile, true).orElse(null);
        return existing != null && !existing.getRecCode().equals(excludeId);
    }
    
    @Override
    public boolean isEmailExistsInAnyUserTable(String email) {
        return externalPeopleRepository.existsEmailInAnyUserTable(email);
    }
    
    @Override
    public boolean isEmailExistsInAnyUserTableExcluding(String email, String excludeId) {
        // Check in User table
        if (userRepository.existsByEmailAndActiveFlag(email, true)) {
            return true;
        }
        // Check in ExternalPeople table excluding current record
        return isEmailExistsExcluding(email, excludeId);
    }
    
    @Override
    public boolean isMobileExistsInAnyUserTable(String mobile) {
        return externalPeopleRepository.existsMobileInAnyUserTable(mobile);
    }
    
    @Override
    public List<Object[]> getCountByStatus() {
        return externalPeopleRepository.countByStatus(true);
    }
    
    @Override
    public Object[] getSummaryStatistics() {
        return externalPeopleRepository.getSummaryStatistics(true);
    }
    
    @Override
    public boolean isEmailExists(String email) {
        return externalPeopleRepository.existsByEmailAndActiveFlag(email, true);
    }
    
    @Override
    public boolean isMobileExists(String mobile) {
        return externalPeopleRepository.existsByMobileAndActiveFlag(mobile, true);
    }
    
    
    public boolean isEmailExistsInUserOrExternalPerson(String email) {
        return userRepository.existsByEmailAndActiveFlag(email, true) ||
               externalPeopleRepository.existsByEmailAndActiveFlag(email, true);
    }
    
    
    public boolean isMobileExistsInUserOrExternalPerson(String mobile) {
        return userRepository.existsByMobileAndActiveFlag(mobile, true) ||
               externalPeopleRepository.existsByMobileAndActiveFlag(mobile, true);
    }
    
    @Override
    public List<String> getDistinctCompanies() {
        return externalPeopleRepository.findDistinctCompanies(true);
    }
    
    // Helper methods
    
    private ExternalPeople getExternalPersonEntityById(String recCode) {
        return externalPeopleRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("ExternalPerson", recCode));
    }
    
    private void validateExternalPerson(ExternalPeopleDTO dto, String excludeId) {
        // Email validation
        if (dto.getEmail() != null) {
            if (excludeId == null) {
                // Creating new - check if email exists
                if (isEmailExistsInUserOrExternalPerson(dto.getEmail())) {
                    throw new DuplicateResourceException("Email already exists in User or ExternalPerson", "email", dto.getEmail());
                }
            } else {
                // Updating - check if email exists for different record
                ExternalPeople existing = externalPeopleRepository.findByEmailAndActiveFlag(dto.getEmail(), true).orElse(null);
                if (existing != null && !existing.getRecCode().equals(excludeId)) {
                    throw new DuplicateResourceException("Email already exists", "email", dto.getEmail());
                }
                // Also check in User table
                if (userRepository.existsByEmailAndActiveFlag(dto.getEmail(), true)) {
                    throw new DuplicateResourceException("Email already exists in User table", "email", dto.getEmail());
                }
            }
        }
        
        // Mobile validation
        if (dto.getMobile() != null) {
            if (excludeId == null) {
                // Creating new - check if mobile exists
                if (isMobileExistsInUserOrExternalPerson(dto.getMobile())) {
                    throw new DuplicateResourceException("Mobile already exists in User or ExternalPerson", "mobile", dto.getMobile());
                }
            } else {
                // Updating - check if mobile exists for different record
                ExternalPeople existing = externalPeopleRepository.findByMobileAndActiveFlag(dto.getMobile(), true).orElse(null);
                if (existing != null && !existing.getRecCode().equals(excludeId)) {
                    throw new DuplicateResourceException("Mobile already exists", "mobile", dto.getMobile());
                }
                // Also check in User table
                if (userRepository.existsByMobileAndActiveFlag(dto.getMobile(), true)) {
                    throw new DuplicateResourceException("Mobile already exists in User table", "mobile", dto.getMobile());
                }
            }
        }
    }
    
    private ExternalPeopleDTO mapEntityToDto(ExternalPeople entity) {
        ExternalPeopleDTO dto = new ExternalPeopleDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setEmail(entity.getEmail());
        dto.setMobile(entity.getMobile());
        dto.setFullName(entity.getFullName());
        dto.setShortName(entity.getShortName());
        dto.setCompanyName(entity.getCompanyName());
        dto.setDesignation(entity.getDesignation());
        dto.setAlternateEmail(entity.getAlternateEmail());
        dto.setAlternateMobile(entity.getAlternateMobile());
        dto.setAddress(entity.getAddress());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setCountry(entity.getCountry());
        
        // Map profilePicture to profileImageUrl if DTO has this field
        if (entity.getProfilePicture() != null) {
            dto.setProfilePicture(entity.getProfilePicture());
        }
        
        // Map personStatus to status/isActive if DTO needs it
        dto.setPersonStatus(entity.getPersonStatus());
        
        dto.setLastLoginDate(entity.getLastLoginDate());
        dto.setIsEmailVerified(entity.getIsEmailVerified());
        dto.setIsMobileVerified(entity.getIsMobileVerified());
        dto.setTimezone(entity.getTimezone());
        dto.setLanguage(entity.getLanguage());
        
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(ExternalPeopleDTO dto, ExternalPeople entity) {
        if (dto.getEmail() != null) entity.setEmail(dto.getEmail());
        if (dto.getMobile() != null) entity.setMobile(dto.getMobile());
        if (dto.getFullName() != null) entity.setFullName(dto.getFullName());
        if (dto.getShortName() != null) entity.setShortName(dto.getShortName());
        if (dto.getCompanyName() != null) entity.setCompanyName(dto.getCompanyName());
        if (dto.getDesignation() != null) entity.setDesignation(dto.getDesignation());
        if (dto.getAlternateEmail() != null) entity.setAlternateEmail(dto.getAlternateEmail());
        if (dto.getAlternateMobile() != null) entity.setAlternateMobile(dto.getAlternateMobile());
        if (dto.getAddress() != null) entity.setAddress(dto.getAddress());
        if (dto.getCity() != null) entity.setCity(dto.getCity());
        if (dto.getState() != null) entity.setState(dto.getState());
        if (dto.getCountry() != null) entity.setCountry(dto.getCountry());
        
        // Map profilePicture from DTO
        if (dto.getProfilePicture() != null) {
            entity.setProfilePicture(dto.getProfilePicture());
        }
        
        // Map personStatus from DTO
        if (dto.getPersonStatus() != null) {
            entity.setPersonStatus(dto.getPersonStatus());
        }
        
        if (dto.getTimezone() != null) entity.setTimezone(dto.getTimezone());
        if (dto.getLanguage() != null) entity.setLanguage(dto.getLanguage());
    }

	@Override
	public void updateLastLogin(String recCode, LocalDateTime lastLoginDate) {
		// TODO Auto-generated method stub
		
	}
}