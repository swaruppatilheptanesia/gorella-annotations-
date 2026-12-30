package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.Leads;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadsRepository extends JpaRepository<Leads, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<Leads> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find by email (for deduplication)
    Optional<Leads> findByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    // Find by mobile (for deduplication)
    Optional<Leads> findByMobileAndActiveFlag(String mobile, Boolean activeFlag);
    
    Page<Leads> findByActiveFlag(Boolean activeFlag, Pageable pageable);
    
    // Find by email or mobile (unified lookup)
    @Query("SELECT l FROM Leads l WHERE " +
           "(l.email = :identifier OR l.mobile = :identifier) " +
           "AND l.activeFlag = :activeFlag")
    Optional<Leads> findByEmailOrMobile(
            @Param("identifier") String identifier,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== DEDUPLICATION QUERIES (CRITICAL) =====
    
    // Check if email already exists
    boolean existsByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    // Check if mobile already exists
    boolean existsByMobileAndActiveFlag(String mobile, Boolean activeFlag);
    
    // Find by email hash (for fuzzy deduplication)
    Optional<Leads> findByEmailHashAndActiveFlag(String emailHash, Boolean activeFlag);
    
    // Find by mobile hash (for fuzzy deduplication)
    Optional<Leads> findByMobileHashAndActiveFlag(String mobileHash, Boolean activeFlag);
    
    // Check if lead exists by email or mobile (for deduplication check)
    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM Leads l WHERE " +
           "(l.email = :email OR l.mobile = :mobile) " +
           "AND l.activeFlag = true")
    boolean existsByEmailOrMobile(
            @Param("email") String email,
            @Param("mobile") String mobile);
    
    // Find potential duplicates by name and company
    @Query("SELECT l FROM Leads l WHERE " +
           "LOWER(l.fullName) = LOWER(:fullName) " +
           "AND LOWER(l.companyName) = LOWER(:companyName) " +
           "AND l.activeFlag = :activeFlag")
    List<Leads> findPotentialDuplicates(
            @Param("fullName") String fullName,
            @Param("companyName") String companyName,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== COMPANY-BASED QUERIES =====
    
    // Find by company name
    List<Leads> findByCompanyNameAndActiveFlag(String companyName, Boolean activeFlag);
    
    Page<Leads> findByCompanyNameAndActiveFlag(String companyName, Boolean activeFlag, Pageable pageable);
    
    // Get distinct companies
    @Query("SELECT DISTINCT l.companyName FROM Leads l WHERE " +
           "l.companyName IS NOT NULL " +
           "AND l.activeFlag = :activeFlag " +
           "ORDER BY l.companyName")
    List<String> findDistinctCompanies(@Param("activeFlag") Boolean activeFlag);
    
    // Count leads by company
    @Query("SELECT l.companyName, COUNT(l) FROM Leads l WHERE " +
           "l.activeFlag = :activeFlag " +
           "AND l.companyName IS NOT NULL " +
           "GROUP BY l.companyName " +
           "ORDER BY COUNT(l) DESC")
    List<Object[]> countByCompany(@Param("activeFlag") Boolean activeFlag);
    
    // ===== SEARCH QUERIES =====
    
    // Search by name, email, mobile, or company
    @Query("SELECT l FROM Leads l WHERE " +
           "(LOWER(l.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(l.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "l.mobile LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(l.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(l.designation) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND l.activeFlag = :activeFlag")
    Page<Leads> searchLeads(
            @Param("searchTerm") String searchTerm,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Fulltext search (requires FULLTEXT index)
    @Query(value = "SELECT * FROM Leads l WHERE " +
           "MATCH(l.FullName, l.CompanyName, l.Email) AGAINST(:searchTerm IN NATURAL LANGUAGE MODE) " +
           "AND l.ActiveFlag = :activeFlag",
           nativeQuery = true)
    List<Leads> fulltextSearch(
            @Param("searchTerm") String searchTerm,
            @Param("activeFlag") Boolean activeFlag);
    
    // Advanced search with filters
    @Query("SELECT l FROM Leads l WHERE " +
           "l.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(l.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(l.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:companyName IS NULL OR LOWER(l.companyName) = LOWER(:companyName)) " +
           "AND (:industry IS NULL OR l.industry = :industry) " +
           "AND (:city IS NULL OR LOWER(l.city) = LOWER(:city)) " +
           "AND (:originalSource IS NULL OR l.originalSource = :originalSource)")
    Page<Leads> searchWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("companyName") String companyName,
            @Param("industry") String industry,
            @Param("city") String city,
            @Param("originalSource") String originalSource,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // ===== LOCATION-BASED QUERIES =====
    
    // Find by city
    List<Leads> findByCityAndActiveFlag(String city, Boolean activeFlag);
    
    Page<Leads> findByCityAndActiveFlag(String city, Boolean activeFlag, Pageable pageable);
    
    // Find by state
    List<Leads> findByStateAndActiveFlag(String state, Boolean activeFlag);
    
    // Find by country
    List<Leads> findByCountryAndActiveFlag(String country, Boolean activeFlag);
    
    // Get distinct cities
    @Query("SELECT DISTINCT l.city FROM Leads l WHERE " +
           "l.city IS NOT NULL " +
           "AND l.activeFlag = :activeFlag " +
           "ORDER BY l.city")
    List<String> findDistinctCities(@Param("activeFlag") Boolean activeFlag);
    
    // Get distinct states
    @Query("SELECT DISTINCT l.state FROM Leads l WHERE " +
           "l.state IS NOT NULL " +
           "AND l.activeFlag = :activeFlag " +
           "ORDER BY l.state")
    List<String> findDistinctStates(@Param("activeFlag") Boolean activeFlag);
    
    // ===== INDUSTRY-BASED QUERIES =====
    
    // Find by industry
    List<Leads> findByIndustryAndActiveFlag(String industry, Boolean activeFlag);
    
    Page<Leads> findByIndustryAndActiveFlag(String industry, Boolean activeFlag, Pageable pageable);
    
    // Get distinct industries
    @Query("SELECT DISTINCT l.industry FROM Leads l WHERE " +
           "l.industry IS NOT NULL " +
           "AND l.activeFlag = :activeFlag " +
           "ORDER BY l.industry")
    List<String> findDistinctIndustries(@Param("activeFlag") Boolean activeFlag);
    
    // Count by industry
    @Query("SELECT l.industry, COUNT(l) FROM Leads l WHERE " +
           "l.activeFlag = :activeFlag " +
           "AND l.industry IS NOT NULL " +
           "GROUP BY l.industry " +
           "ORDER BY COUNT(l) DESC")
    List<Object[]> countByIndustry(@Param("activeFlag") Boolean activeFlag);
    
    // ===== ORIGINAL SOURCE QUERIES =====
    
    // Find by original source
    List<Leads> findByOriginalSourceAndActiveFlag(String originalSource, Boolean activeFlag);
    
    // Count by original source
    @Query("SELECT l.originalSource, COUNT(l) FROM Leads l WHERE " +
           "l.activeFlag = :activeFlag " +
           "GROUP BY l.originalSource")
    List<Object[]> countByOriginalSource(@Param("activeFlag") Boolean activeFlag);
    
    // Find leads captured at specific event
    List<Leads> findByFirstCapturedEventIdAndActiveFlag(String eventId, Boolean activeFlag);
    
    Page<Leads> findByFirstCapturedEventIdAndActiveFlag(String eventId, Boolean activeFlag, Pageable pageable);
    
    // ===== DESIGNATION-BASED QUERIES =====
    
    // Find by designation
    List<Leads> findByDesignationAndActiveFlag(String designation, Boolean activeFlag);
    
    // Get distinct designations
    @Query("SELECT DISTINCT l.designation FROM Leads l WHERE " +
           "l.designation IS NOT NULL " +
           "AND l.activeFlag = :activeFlag " +
           "ORDER BY l.designation")
    List<String> findDistinctDesignations(@Param("activeFlag") Boolean activeFlag);
    
    // ===== ADVANCED QUERIES WITH JOINS =====
    
    // Find lead with first captured event details
    @Query("SELECT l FROM Leads l " +
           "LEFT JOIN FETCH l.firstCapturedEvent " +
           "WHERE l.recCode = :leadId " +
           "AND l.activeFlag = :activeFlag")
    Optional<Leads> findByIdWithEventDetails(
            @Param("leadId") String leadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Update lead notes
    @Modifying
    @Query("UPDATE Leads l SET " +
           "l.leadNotes = :leadNotes, " +
           "l.updateDate = CURRENT_TIMESTAMP, " +
           "l.updateUser = :userId " +
           "WHERE l.recCode = :leadId")
    void updateLeadNotes(
            @Param("leadId") String leadId,
            @Param("leadNotes") String leadNotes,
            @Param("userId") String userId);
    
    // ===== STATISTICS =====
    
    // Get leads summary
    @Query("SELECT " +
           "COUNT(l) as totalLeads, " +
           "COUNT(DISTINCT l.companyName) as uniqueCompanies, " +
           "COUNT(DISTINCT l.city) as uniqueCities, " +
           "COUNT(DISTINCT l.industry) as uniqueIndustries " +
           "FROM Leads l WHERE l.activeFlag = :activeFlag")
    Object[] getLeadsSummary(@Param("activeFlag") Boolean activeFlag);
    
    // Get leads by source breakdown
    @Query("SELECT l.originalSource, COUNT(l), " +
           "COUNT(CASE WHEN l.originalSource = 'OCR' THEN 1 END) as ocrCount, " +
           "COUNT(CASE WHEN l.originalSource = 'Manual' THEN 1 END) as manualCount " +
           "FROM Leads l WHERE l.activeFlag = :activeFlag " +
           "GROUP BY l.originalSource")
    List<Object[]> getSourceBreakdown(@Param("activeFlag") Boolean activeFlag);
    
    // ===== VALIDATION QUERIES =====
    
    // Check if lead name exists in company (for validation)
    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM Leads l WHERE " +
           "LOWER(l.fullName) = LOWER(:fullName) " +
           "AND LOWER(l.companyName) = LOWER(:companyName) " +
           "AND l.recCode != :excludeId " +
           "AND l.activeFlag = true")
    boolean existsByNameAndCompany(
            @Param("fullName") String fullName,
            @Param("companyName") String companyName,
            @Param("excludeId") String excludeId);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE Leads l SET " +
           "l.activeFlag = false, " +
           "l.updateDate = CURRENT_TIMESTAMP, " +
           "l.updateUser = :userId " +
           "WHERE l.recCode = :leadId")
    void softDelete(
            @Param("leadId") String leadId,
            @Param("userId") String userId);
}