package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.ExternalPeopleDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface ExternalPeopleService {
    
    // Basic CRUD operations
    ExternalPeopleDTO createExternalPerson(ExternalPeopleDTO externalPeopleDTO);
    ExternalPeopleDTO updateExternalPerson(String recCode, ExternalPeopleDTO externalPeopleDTO);
    ExternalPeopleDTO getExternalPersonById(String recCode);
    Page<ExternalPeopleDTO> getAllExternalPeople(Pageable pageable);
    void deleteExternalPerson(String recCode, String userId);
    
    // Authentication queries
    ExternalPeopleDTO getExternalPersonByEmail(String email);
    ExternalPeopleDTO getExternalPersonByMobile(String mobile);
    ExternalPeopleDTO getExternalPersonByMobileOrEmail(String identifier);
    
    // Status-based queries
    Page<ExternalPeopleDTO> getExternalPeopleByStatus(String personStatus, Pageable pageable);
    List<ExternalPeopleDTO> getExternalPeopleByStatus(String personStatus);
    List<ExternalPeopleDTO> getActiveExternalPeople();
    
    // Search queries
    Page<ExternalPeopleDTO> searchExternalPeople(String searchTerm, Pageable pageable);
    Page<ExternalPeopleDTO> searchExternalPeopleWithFilters(
            String searchTerm,
            String personStatus,
            String companyName,
            Pageable pageable
    );
    
    // Company-based queries
    Page<ExternalPeopleDTO> getExternalPeopleByCompany(String companyName, Pageable pageable);
    List<ExternalPeopleDTO> getExternalPeopleByCompany(String companyName);
    List<String> getDistinctCompanies();
    List<Object[]> getCountByCompany();
    
    // OTP & Authentication operations
    void updateLastLogin(String recCode, LocalDateTime lastLoginDate);
    void clearOTP(String recCode);
    void resetLoginAttempts(String recCode);
    void lockAccount(String recCode, LocalDateTime accountLockedUntil);
    void unlockAccount(String recCode);
    List<ExternalPeopleDTO> getExternalPeopleWithExpiredOTP(LocalDateTime currentTime);
    
    // Verification operations
    List<ExternalPeopleDTO> getUnverifiedExternalPeople();
    Object[] getVerificationStatistics();
    
    // Status management
    void updatePersonStatus(String recCode, String personStatus, String userId);
    
    // Validation
    boolean isEmailExists(String email);
    boolean isMobileExists(String mobile);
    boolean isEmailExistsExcluding(String email, String excludeId);
    boolean isMobileExistsExcluding(String mobile, String excludeId);
    boolean isEmailExistsInAnyUserTable(String email);
    boolean isEmailExistsInAnyUserTableExcluding(String email, String excludeId);
    boolean isMobileExistsInAnyUserTable(String mobile);
    
    // Statistics
    List<Object[]> getCountByStatus();
    Object[] getSummaryStatistics();
}
