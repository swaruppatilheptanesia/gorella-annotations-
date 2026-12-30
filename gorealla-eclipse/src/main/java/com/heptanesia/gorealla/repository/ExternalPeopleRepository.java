package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.ExternalPeople;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExternalPeopleRepository extends JpaRepository<ExternalPeople, String> {
    
    // ===== AUTHENTICATION FINDERS (Following Stakeholder Pattern) =====
	
	Page<ExternalPeople> findByActiveFlag(boolean activeFlag,Pageable pageable);
    
    Optional<ExternalPeople> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    Optional<ExternalPeople> findByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    Optional<ExternalPeople> findByMobileAndActiveFlag(String mobile, Boolean activeFlag);
    
    // Find by mobile or email (unified login)
    @Query("SELECT ep FROM ExternalPeople ep WHERE " +
           "(ep.mobile = :identifier OR ep.email = :identifier) " +
           "AND ep.activeFlag = :activeFlag")
    Optional<ExternalPeople> findByMobileOrEmailAndActiveFlag(
            @Param("identifier") String identifier,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== CROSS-TABLE EMAIL/MOBILE VALIDATION =====
    
    // Check if email exists in ExternalPeople table only
    boolean existsByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    boolean existsByMobileAndActiveFlag(String mobile, Boolean activeFlag);
    
    // Check if email exists excluding current external person (for updates)
    @Query("SELECT COUNT(ep) > 0 FROM ExternalPeople ep WHERE " +
           "ep.email = :email " +
           "AND ep.activeFlag = :activeFlag " +
           "AND ep.recCode != :excludeId")
    boolean existsByEmailAndActiveFlagAndRecCodeNot(
            @Param("email") String email,
            @Param("activeFlag") Boolean activeFlag,
            @Param("excludeId") String excludeId);
    
    // Check if mobile exists excluding current external person (for updates)
    @Query("SELECT COUNT(ep) > 0 FROM ExternalPeople ep WHERE " +
           "ep.mobile = :mobile " +
           "AND ep.activeFlag = :activeFlag " +
           "AND ep.recCode != :excludeId")
    boolean existsByMobileAndActiveFlagAndRecCodeNot(
            @Param("mobile") String mobile,
            @Param("activeFlag") Boolean activeFlag,
            @Param("excludeId") String excludeId);
    
    // Cross-table validation: Check if email exists in Users, Stakeholders, OR ExternalPeople
    @Query("SELECT CASE " +
           "WHEN EXISTS (SELECT 1 FROM User u WHERE u.email = :email AND u.activeFlag = true) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM Stakeholders s WHERE s.email = :email AND s.activeFlag = true) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM ExternalPeople ep WHERE ep.email = :email AND ep.activeFlag = true) THEN true " +
           "ELSE false END")
    boolean existsEmailInAnyUserTable(@Param("email") String email);
    
    // Cross-table validation excluding current external person
    @Query("SELECT CASE " +
           "WHEN EXISTS (SELECT 1 FROM User u WHERE u.email = :email AND u.activeFlag = true) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM Stakeholders s WHERE s.email = :email AND s.activeFlag = true) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM ExternalPeople ep WHERE ep.email = :email AND ep.activeFlag = true AND ep.recCode != :excludeId) THEN true " +
           "ELSE false END")
    boolean existsEmailInAnyUserTableExcludingExternal(
            @Param("email") String email,
            @Param("excludeId") String excludeId);
    
    // Cross-table mobile validation
    @Query("SELECT CASE " +
           "WHEN EXISTS (SELECT 1 FROM User u WHERE u.mobile = :mobile AND u.activeFlag = true) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM ExternalPeople ep WHERE ep.mobile = :mobile AND ep.activeFlag = true) THEN true " +
           "ELSE false END")
    boolean existsMobileInAnyUserTable(@Param("mobile") String mobile);
    
    // ===== STATUS-BASED QUERIES =====
    
    Page<ExternalPeople> findByPersonStatusAndActiveFlag(
            String personStatus,
            Boolean activeFlag,
            Pageable pageable);
    
    List<ExternalPeople> findByPersonStatusAndActiveFlag(
            String personStatus,
            Boolean activeFlag);
    
    // Find active external people
    @Query("SELECT ep FROM ExternalPeople ep WHERE " +
           "ep.personStatus = 'Active' " +
           "AND ep.activeFlag = :activeFlag " +
           "ORDER BY ep.fullName")
    List<ExternalPeople> findActiveExternalPeople(@Param("activeFlag") Boolean activeFlag);
    
    // ===== SEARCH QUERIES =====
    
    // Search by name, email, mobile, or company
    @Query("SELECT ep FROM ExternalPeople ep WHERE " +
           "(LOWER(ep.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ep.shortName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ep.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "ep.mobile LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(ep.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND ep.activeFlag = :activeFlag")
    Page<ExternalPeople> searchExternalPeople(
            @Param("searchTerm") String searchTerm,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Advanced search with filters
    @Query("SELECT ep FROM ExternalPeople ep WHERE " +
           "ep.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(ep.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(ep.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(ep.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:personStatus IS NULL OR ep.personStatus = :personStatus) " +
           "AND (:companyName IS NULL OR LOWER(ep.companyName) = LOWER(:companyName))")
    Page<ExternalPeople> searchWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("personStatus") String personStatus,
            @Param("companyName") String companyName,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // ===== COMPANY-BASED QUERIES =====
    
    // Find by company name
    Page<ExternalPeople> findByCompanyNameAndActiveFlag(
            String companyName,
            Boolean activeFlag,
            Pageable pageable);
    
    List<ExternalPeople> findByCompanyNameAndActiveFlag(
            String companyName,
            Boolean activeFlag);
    
    // Get distinct companies
    @Query("SELECT DISTINCT ep.companyName FROM ExternalPeople ep WHERE " +
           "ep.companyName IS NOT NULL " +
           "AND ep.activeFlag = :activeFlag " +
           "ORDER BY ep.companyName")
    List<String> findDistinctCompanies(@Param("activeFlag") Boolean activeFlag);
    
    // Count by company
    @Query("SELECT ep.companyName, COUNT(ep) FROM ExternalPeople ep WHERE " +
           "ep.activeFlag = :activeFlag " +
           "AND ep.companyName IS NOT NULL " +
           "GROUP BY ep.companyName")
    List<Object[]> countByCompany(@Param("activeFlag") Boolean activeFlag);
    
    // ===== OTP & AUTHENTICATION MANAGEMENT =====
    
    // Find external people with expired OTP
    @Query("SELECT ep FROM ExternalPeople ep WHERE " +
           "ep.otpExpiry IS NOT NULL " +
           "AND ep.otpExpiry < :currentTime " +
           "AND ep.activeFlag = true")
    List<ExternalPeople> findWithExpiredOTP(@Param("currentTime") LocalDateTime currentTime);
    
    // Update last login
    @Modifying
    @Query("UPDATE ExternalPeople ep SET " +
           "ep.lastLoginDate = :lastLoginDate, " +
           "ep.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ep.recCode = :externalPersonId")
    void updateLastLogin(
            @Param("externalPersonId") String externalPersonId,
            @Param("lastLoginDate") LocalDateTime lastLoginDate);
    
    // Clear OTP
    @Modifying
    @Query("UPDATE ExternalPeople ep SET " +
           "ep.otp = null, " +
           "ep.otpExpiry = null, " +
           "ep.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ep.recCode = :externalPersonId")
    void clearOTP(@Param("externalPersonId") String externalPersonId);
    
    // Reset failed login attempts
    @Modifying
    @Query("UPDATE ExternalPeople ep SET " +
           "ep.loginAttempts = 0, " +
           "ep.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ep.recCode = :externalPersonId")
    void resetLoginAttempts(@Param("externalPersonId") String externalPersonId);
    
    // Lock account
    @Modifying
    @Query("UPDATE ExternalPeople ep SET " +
           "ep.isAccountLocked = true, " +
           "ep.accountLockedUntil = :accountLockedUntil, " +
           "ep.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ep.recCode = :externalPersonId")
    void lockAccount(
            @Param("externalPersonId") String externalPersonId,
            @Param("accountLockedUntil") LocalDateTime accountLockedUntil);
    
    // Unlock account
    @Modifying
    @Query("UPDATE ExternalPeople ep SET " +
           "ep.isAccountLocked = false, " +
           "ep.accountLockedUntil = null, " +
           "ep.loginAttempts = 0, " +
           "ep.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ep.recCode = :externalPersonId")
    void unlockAccount(@Param("externalPersonId") String externalPersonId);
    
    // ===== VERIFICATION STATUS =====
    
    // Find unverified external people
    @Query("SELECT ep FROM ExternalPeople ep WHERE " +
           "(ep.isEmailVerified = false OR ep.isMobileVerified = false) " +
           "AND ep.activeFlag = :activeFlag")
    List<ExternalPeople> findUnverified(@Param("activeFlag") Boolean activeFlag);
    
    // Count verification status
    @Query("SELECT " +
           "COUNT(CASE WHEN ep.isEmailVerified = true THEN 1 END) as emailVerified, " +
           "COUNT(CASE WHEN ep.isMobileVerified = true THEN 1 END) as mobileVerified, " +
           "COUNT(CASE WHEN ep.isEmailVerified = true AND ep.isMobileVerified = true THEN 1 END) as bothVerified " +
           "FROM ExternalPeople ep WHERE ep.activeFlag = :activeFlag")
    Object[] getVerificationStatistics(@Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Update person status
    @Modifying
    @Query("UPDATE ExternalPeople ep SET " +
           "ep.personStatus = :personStatus, " +
           "ep.updateDate = CURRENT_TIMESTAMP, " +
           "ep.updateUser = :userId " +
           "WHERE ep.recCode = :externalPersonId")
    void updatePersonStatus(
            @Param("externalPersonId") String externalPersonId,
            @Param("personStatus") String personStatus,
            @Param("userId") String userId);
    
    // ===== STATISTICS =====
    
    // Count by status
    @Query("SELECT ep.personStatus, COUNT(ep) FROM ExternalPeople ep WHERE " +
           "ep.activeFlag = :activeFlag " +
           "GROUP BY ep.personStatus")
    List<Object[]> countByStatus(@Param("activeFlag") Boolean activeFlag);
    
    // Get external people summary
    @Query("SELECT " +
           "COUNT(ep) as total, " +
           "COUNT(CASE WHEN ep.personStatus = 'Active' THEN 1 END) as active, " +
           "COUNT(CASE WHEN ep.personStatus = 'Suspended' THEN 1 END) as suspended, " +
           "COUNT(CASE WHEN ep.personStatus = 'Inactive' THEN 1 END) as inactive " +
           "FROM ExternalPeople ep WHERE ep.activeFlag = :activeFlag")
    Object[] getSummaryStatistics(@Param("activeFlag") Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE ExternalPeople ep SET " +
           "ep.activeFlag = false, " +
           "ep.updateDate = CURRENT_TIMESTAMP, " +
           "ep.updateUser = :userId " +
           "WHERE ep.recCode = :externalPersonId")
    void softDelete(
            @Param("externalPersonId") String externalPersonId,
            @Param("userId") String userId);
}