package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.Stakeholders;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StakeholdersRepository extends JpaRepository<Stakeholders, String> {
	
    // Find by recCode
    Optional<Stakeholders> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
	
	// Find preferred stakeholders (for StakeholderServiceImpl.getPreferredStakeholders)
	List<Stakeholders> findByIsPreferredAndActiveFlagOrderByRatingDesc(Boolean isPreferred, Boolean activeFlag);

	// Search stakeholders by company name or contact name (for StakeholderServiceImpl.searchStakeholders)
	@Query("SELECT s FROM Stakeholders s WHERE " +
	       "(LOWER(s.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	       "LOWER(s.contactPersonName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	       "s.phone LIKE CONCAT('%', :searchTerm, '%') OR " +
	       "LOWER(s.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
	       "AND s.activeFlag = :activeFlag")
	List<Stakeholders> searchByCompanyNameOrContactName(@Param("searchTerm") String searchTerm, 
	                                                   @Param("activeFlag") Boolean activeFlag);

	// Find stakeholders by type (non-pageable version for StakeholderServiceImpl.getStakeholdersByType)
	List<Stakeholders> findByStakeholderTypeAndActiveFlag(String stakeholderType, Boolean activeFlag);

	// Find top rated stakeholders with limit (for StakeholderServiceImpl.getTopRatedStakeholders)
	@Query("SELECT s FROM Stakeholders s WHERE s.activeFlag = true " +
	       "ORDER BY s.rating DESC, s.companyName ASC")
	List<Stakeholders> findTopRatedStakeholders(Pageable pageable);

	// Additional methods that might be needed:

	// Find stakeholders by specialization (non-pageable)
	List<Stakeholders> findBySpecializationAndActiveFlag(String specialization, Boolean activeFlag);

	// Find stakeholders by rating range
	@Query("SELECT s FROM Stakeholders s WHERE s.rating BETWEEN :minRating AND :maxRating " +
	       "AND s.activeFlag = :activeFlag ORDER BY s.rating DESC")
	List<Stakeholders> findByRatingBetweenAndActiveFlag(@Param("minRating") BigDecimal minRating,
	                                                   @Param("maxRating") BigDecimal maxRating,
	                                                   @Param("activeFlag") Boolean activeFlag);

	// Get stakeholder count by type
	@Query("SELECT s.stakeholderType, COUNT(s) FROM Stakeholders s " +
	       "WHERE s.activeFlag = :activeFlag GROUP BY s.stakeholderType")
	List<Object[]> countByStakeholderTypeAndActiveFlag(@Param("activeFlag") Boolean activeFlag);

	// Find stakeholders by type and specialization (non-pageable)
	@Query("SELECT s FROM Stakeholders s WHERE " +
	       "(:type IS NULL OR s.stakeholderType = :type) AND " +
	       "(:specialization IS NULL OR s.specialization = :specialization) AND " +
	       "s.activeFlag = :activeFlag " +
	       "ORDER BY s.isPreferred DESC, s.rating DESC")
	List<Stakeholders> findByTypeAndSpecializationNonPageable(@Param("type") String type,
	                                                         @Param("specialization") String specialization,
	                                                         @Param("activeFlag") Boolean activeFlag);

	// Get all unique specializations
	@Query("SELECT DISTINCT s.specialization FROM Stakeholders s " +
	       "WHERE s.specialization IS NOT NULL AND s.activeFlag = true " +
	       "ORDER BY s.specialization")
	List<String> findAllUniqueSpecializations();

	// Get all unique stakeholder types
	@Query("SELECT DISTINCT s.stakeholderType FROM Stakeholders s " +
	       "WHERE s.stakeholderType IS NOT NULL AND s.activeFlag = true " +
	       "ORDER BY s.stakeholderType")
	List<String> findAllUniqueStakeholderTypes();

	// Calculate average rating for a stakeholder (if you have rating history)
	@Query("SELECT AVG(s.rating) FROM Stakeholders s WHERE s.recCode = :stakeholderId AND s.activeFlag = true")
	BigDecimal calculateAverageRating(@Param("stakeholderId") String stakeholderId);

	// Find top performers by contract value or completion rate
	@Query("SELECT s FROM Stakeholders s " +
	       "LEFT JOIN NodeAssignments na ON na.stakeholder.recCode = s.recCode " +
	       "WHERE s.activeFlag = true AND na.activeFlag = true " +
	       "GROUP BY s.recCode " +
	       "ORDER BY SUM(na.contractAmount) DESC, s.rating DESC")
	List<Stakeholders> findTopPerformersByContractValue(Pageable pageable);
        
    // Find by email for authentication
    Optional<Stakeholders> findByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    // Find by phone for authentication  
    Optional<Stakeholders> findByPhoneAndActiveFlag(String phone, Boolean activeFlag);
    
    // ===== Cross-table Email Validation =====
    
    // Check if email exists in stakeholders table (for preventing duplicate emails across User/Stakeholder tables)
    boolean existsByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    // Check if phone exists in stakeholders table
    boolean existsByPhoneAndActiveFlag(String phone, Boolean activeFlag);
    
    // Check if email exists excluding current stakeholder (for updates)
    @Query("SELECT COUNT(s) > 0 FROM Stakeholders s WHERE s.email = :email AND s.activeFlag = :activeFlag AND s.recCode != :excludeId")
    boolean existsByEmailAndActiveFlagAndRecCodeNot(@Param("email") String email, 
                                                   @Param("activeFlag") Boolean activeFlag, 
                                                   @Param("excludeId") String excludeId);
    
    // Check if phone exists excluding current stakeholder (for updates)
    @Query("SELECT COUNT(s) > 0 FROM Stakeholders s WHERE s.phone = :phone AND s.activeFlag = :activeFlag AND s.recCode != :excludeId")
    boolean existsByPhoneAndActiveFlagAndRecCodeNot(@Param("phone") String phone, 
                                                   @Param("activeFlag") Boolean activeFlag, 
                                                   @Param("excludeId") String excludeId);
    
    // ===== Existing Query Methods =====
    
    // Find by stakeholder type
    Page<Stakeholders> findByStakeholderTypeAndActiveFlag(String stakeholderType, Boolean activeFlag, Pageable pageable);
    
    // Find by specialization
    Page<Stakeholders> findBySpecializationAndActiveFlag(String specialization, Boolean activeFlag, Pageable pageable);
    
    // Find by rating range
    @Query("SELECT s FROM Stakeholders s WHERE s.rating BETWEEN :minRating AND :maxRating " +
           "AND s.activeFlag = :activeFlag ORDER BY s.rating DESC")
    List<Stakeholders> findByRatingRange(@Param("minRating") BigDecimal minRating,
                                        @Param("maxRating") BigDecimal maxRating,
                                        @Param("activeFlag") Boolean activeFlag);
    
    // Search stakeholders
    @Query("SELECT s FROM Stakeholders s WHERE " +
           "(LOWER(s.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.contactPersonName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "s.phone LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND s.activeFlag = :activeFlag")
    Page<Stakeholders> searchStakeholders(@Param("searchTerm") String searchTerm,
                                         @Param("activeFlag") Boolean activeFlag,
                                         Pageable pageable);
    
    // Find by type and specialization
    @Query("SELECT s FROM Stakeholders s WHERE " +
           "(:type IS NULL OR s.stakeholderType = :type) AND " +
           "(:specialization IS NULL OR s.specialization = :specialization) AND " +
           "s.activeFlag = :activeFlag " +
           "ORDER BY s.isPreferred DESC, s.rating DESC")
    Page<Stakeholders> findByTypeAndSpecialization(@Param("type") String type,
                                                  @Param("specialization") String specialization,
                                                  @Param("activeFlag") Boolean activeFlag,
                                                  Pageable pageable);
    
    // Get top rated by type
    @Query("SELECT s FROM Stakeholders s WHERE s.stakeholderType = :type " +
           "AND s.activeFlag = true ORDER BY s.rating DESC")
    List<Stakeholders> findTopRatedByType(@Param("type") String type, Pageable pageable);
}