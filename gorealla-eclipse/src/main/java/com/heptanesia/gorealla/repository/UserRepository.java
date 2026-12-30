package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.User;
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
public interface UserRepository extends JpaRepository<User, String> {
    
    // ===== Authentication Methods =====
	
    // Find by recCode
    Optional<User> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find by short name
    Optional<User> findByShortNameAndActiveFlag(String shortName, Boolean activeFlag);
    
    // Find by mobile
    Optional<User> findByMobileAndActiveFlag(String mobile, Boolean activeFlag);
    
    // Find by email
    Optional<User> findByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    // Find by mobile or email
    @Query("SELECT u FROM User u WHERE (u.mobile = :identifier OR u.email = :identifier) AND u.activeFlag = :activeFlag")
    Optional<User> findByMobileOrEmailAndActiveFlag(@Param("identifier") String identifier, @Param("activeFlag") Boolean activeFlag);
    
    // ===== Cross-table Email Validation =====
    
    // Check existence in users table only
    boolean existsByMobileAndActiveFlag(String mobile, Boolean activeFlag);
    boolean existsByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    // Check if email exists excluding current user (for updates)
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.email = :email AND u.activeFlag = :activeFlag AND u.recCode != :excludeId")
    boolean existsByEmailAndActiveFlagAndRecCodeNot(@Param("email") String email, 
                                                   @Param("activeFlag") Boolean activeFlag, 
                                                   @Param("excludeId") String excludeId);
    
    // Check if mobile exists excluding current user (for updates)
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.mobile = :mobile AND u.activeFlag = :activeFlag AND u.recCode != :excludeId")
    boolean existsByMobileAndActiveFlagAndRecCodeNot(@Param("mobile") String mobile, 
                                                    @Param("activeFlag") Boolean activeFlag, 
                                                    @Param("excludeId") String excludeId);
    
    // Cross-table email validation: Check if email exists across BOTH User and Stakeholder tables
    @Query("SELECT CASE " +
           "WHEN EXISTS (SELECT 1 FROM User u WHERE u.email = :email AND u.activeFlag = true) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM Stakeholders s WHERE s.email = :email AND s.activeFlag = true) THEN true " +
           "ELSE false END")
    boolean existsEmailInEitherTable(@Param("email") String email);
    
    // Cross-table email validation excluding current user
    @Query("SELECT CASE " +
           "WHEN EXISTS (SELECT 1 FROM User u WHERE u.email = :email AND u.activeFlag = true AND u.recCode != :excludeUserId) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM Stakeholders s WHERE s.email = :email AND s.activeFlag = true) THEN true " +
           "ELSE false END")
    boolean existsEmailInEitherTableExcludingUser(@Param("email") String email, @Param("excludeUserId") String excludeUserId);
    
    // Cross-table email validation excluding current stakeholder
    @Query("SELECT CASE " +
           "WHEN EXISTS (SELECT 1 FROM User u WHERE u.email = :email AND u.activeFlag = true) THEN true " +
           "WHEN EXISTS (SELECT 1 FROM Stakeholders s WHERE s.email = :email AND s.activeFlag = true AND s.recCode != :excludeStakeholderId) THEN true " +
           "ELSE false END")
    boolean existsEmailInEitherTableExcludingStakeholder(@Param("email") String email, @Param("excludeStakeholderId") String excludeStakeholderId);
    
    // ===== Existing Query Methods =====
    
    // Find by role
    Page<User> findByUserRoleAndActiveFlag(String userRole, Boolean activeFlag, Pageable pageable);
    
    // Find users by role (pageable version)
    Page<User> findByUserRoleAndActiveFlagAndUserStatus(String userRole, Boolean activeFlag, String userStatus, Pageable pageable);
    
    // Find active project managers (for UserServiceImpl.getProjectManagers)
    @Query("SELECT u FROM User u WHERE u.userRole = 'ProjectManager' " +
           "AND u.userStatus = 'Active' AND u.activeFlag = true " +
           "ORDER BY u.fullName")
    List<User> findActiveProjectManagers();
    
    // Search users by name or email (for UserServiceImpl.searchUsers)
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.shortName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND u.activeFlag = :activeFlag")
    List<User> searchByNameOrEmail(@Param("searchTerm") String searchTerm, @Param("activeFlag") Boolean activeFlag);

    
    // Find by status
    Page<User> findByUserStatusAndActiveFlag(String userStatus, Boolean activeFlag, Pageable pageable);
    
    // Find by role and status
    Page<User> findByUserRoleAndUserStatusAndActiveFlag(String userRole, String userStatus, Boolean activeFlag, Pageable pageable);
    
    // Search users
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.shortName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "u.mobile LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND u.activeFlag = :activeFlag")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, @Param("activeFlag") Boolean activeFlag, Pageable pageable);
    
    // Search users (pageable version for controller)
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.shortName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "u.mobile LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND u.activeFlag = :activeFlag")
    Page<User> searchByNameOrEmailPageable(@Param("searchTerm") String searchTerm, 
                                          @Param("activeFlag") Boolean activeFlag, 
                                          Pageable pageable);
    
    // Find users with expired OTP
    @Query("SELECT u FROM User u WHERE u.otpExpiry IS NOT NULL AND u.otpExpiry < :currentTime AND u.activeFlag = true")
    List<User> findUsersWithExpiredOTP(@Param("currentTime") LocalDateTime currentTime);
    
    // Find users by role
    List<User> findByUserRoleAndActiveFlag(String userRole, Boolean activeFlag);
    
    // Update last login
    @Modifying
    @Query("UPDATE User u SET u.lastLoginDate = :lastLoginDate, u.updateDate = CURRENT_TIMESTAMP WHERE u.recCode = :userId")
    void updateLastLogin(@Param("userId") String userId, @Param("lastLoginDate") LocalDateTime lastLoginDate);
    
    // Clear OTP
    @Modifying  
    @Query("UPDATE User u SET u.otp = null, u.otpExpiry = null, u.updateDate = CURRENT_TIMESTAMP WHERE u.recCode = :userId")
    void clearOTP(@Param("userId") String userId);
    
    // Reset failed login attempts
    @Modifying
    @Query("UPDATE User u SET u.loginAttempts = 0, u.updateDate = CURRENT_TIMESTAMP WHERE u.recCode = :userId")
    void resetLoginAttempts(@Param("userId") String userId);
    
    // Lock user account
    @Modifying
    @Query("UPDATE User u SET u.isAccountLocked = true, u.accountLockedUntil = :accountLockedUntil, u.updateDate = CURRENT_TIMESTAMP WHERE u.recCode = :userId")
    void lockUser(@Param("userId") String userId, @Param("accountLockedUntil") LocalDateTime accountLockedUntil);
    
 // Batch operations for performance
    @Modifying
    @Query("UPDATE User u SET u.lastLoginDate = :lastLoginDate, u.updateDate = CURRENT_TIMESTAMP " +
           "WHERE u.recCode = :userId")
    void updateLastLoginDate(@Param("userId") String userId, @Param("lastLoginDate") LocalDateTime lastLoginDate);

    @Modifying
    @Query("UPDATE User u SET u.otp = null, u.otpExpiry = null, u.updateDate = CURRENT_TIMESTAMP " +
           "WHERE u.recCode = :userId")
    void clearOTPForUser(@Param("userId") String userId);
}