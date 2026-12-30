package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.LeadsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LeadsService {
    
    // Basic CRUD operations
    LeadsDTO createLead(LeadsDTO leadsDTO);
    LeadsDTO updateLead(String recCode, LeadsDTO leadsDTO);
    LeadsDTO getLeadById(String recCode);
    Page<LeadsDTO> getAllLeads(Pageable pageable);
    void deleteLead(String recCode, String userId);
    
    // Deduplication queries
    LeadsDTO getLeadByEmail(String email);
    LeadsDTO getLeadByMobile(String mobile);
    LeadsDTO getLeadByEmailOrMobile(String identifier);
    LeadsDTO getLeadByEmailHash(String emailHash);
    LeadsDTO getLeadByMobileHash(String mobileHash);
    List<LeadsDTO> getPotentialDuplicates(String fullName, String companyName);
    
    // Company-based queries
    List<LeadsDTO> getLeadsByCompany(String companyName);
    Page<LeadsDTO> getLeadsByCompany(String companyName, Pageable pageable);
    List<String> getDistinctCompanies();
    List<Object[]> getCountByCompany();
    
    // Search queries
    Page<LeadsDTO> searchLeads(String searchTerm, Pageable pageable);
    List<LeadsDTO> fulltextSearchLeads(String searchTerm);
    Page<LeadsDTO> searchLeadsWithFilters(
            String searchTerm,
            String companyName,
            String industry,
            String city,
            String originalSource,
            Pageable pageable
    );
    
    // Location-based queries
    List<LeadsDTO> getLeadsByCity(String city);
    Page<LeadsDTO> getLeadsByCity(String city, Pageable pageable);
    List<LeadsDTO> getLeadsByState(String state);
    List<LeadsDTO> getLeadsByCountry(String country);
    List<String> getDistinctCities();
    List<String> getDistinctStates();
    
    // Industry-based queries
    List<LeadsDTO> getLeadsByIndustry(String industry);
    Page<LeadsDTO> getLeadsByIndustry(String industry, Pageable pageable);
    List<String> getDistinctIndustries();
    List<Object[]> getCountByIndustry();
    
    // Source-based queries
    List<LeadsDTO> getLeadsByOriginalSource(String originalSource);
    List<Object[]> getCountByOriginalSource();
    List<LeadsDTO> getLeadsByFirstCapturedEvent(String eventId);
    Page<LeadsDTO> getLeadsByFirstCapturedEvent(String eventId, Pageable pageable);
    
    // Designation queries
    List<LeadsDTO> getLeadsByDesignation(String designation);
    List<String> getDistinctDesignations();
    
    // Update operations
    void updateLeadNotes(String recCode, String leadNotes, String userId);
    
    // Validation
    boolean isEmailExists(String email);
    boolean isMobileExists(String mobile);
    boolean isEmailOrMobileExists(String email, String mobile);
    boolean isLeadExistsByNameAndCompany(String fullName, String companyName, String excludeId);
    
    // Statistics
    Object[] getLeadsSummary();
    List<Object[]> getSourceBreakdown();
}
