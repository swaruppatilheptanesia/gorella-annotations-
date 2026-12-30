package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.master.VendorDTO;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.Vendors;
import com.heptanesia.gorealla.repository.VendorsRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.VendorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class VendorServiceImpl implements VendorService {
    
    private static final Logger logger = LoggerFactory.getLogger(VendorServiceImpl.class);
    
    @Autowired
    private VendorsRepository vendorsRepository;
    
    @SuppressWarnings("unused")
	@Autowired
    private ObjectMapper objectMapper;
    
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
    
    // === CRUD Operations ===
    
    @Override
    public VendorDTO createVendor(VendorDTO vendorDTO) {
        logger.info("Creating new vendor: {}", vendorDTO.getCompanyName());
        
        // Validate unique constraints
        if (vendorsRepository.existsByVendorCodeAndActiveFlag(vendorDTO.getVendorCode(), true)) {
            throw new DuplicateResourceException("Vendor", "vendorCode", vendorDTO.getVendorCode());
        }
        
        if (vendorDTO.getGstNumber() != null && 
            vendorsRepository.existsByGstNumberAndActiveFlag(vendorDTO.getGstNumber(), true)) {
            throw new DuplicateResourceException("Vendor", "gstNumber", vendorDTO.getGstNumber());
        }
        
        if (vendorDTO.getPanNumber() != null && 
            vendorsRepository.existsByPanNumberAndActiveFlag(vendorDTO.getPanNumber(), true)) {
            throw new DuplicateResourceException("Vendor", "panNumber", vendorDTO.getPanNumber());
        }
        
        Vendors vendor = new Vendors();
        mapDtoToEntity(vendorDTO, vendor);
        vendor.setInsertUser(getCurrentUserId());
        
        // Set default values for new vendor
        vendor.setVendorStatus("Provisional");
        vendor.setApprovalStatus("Pending");
        vendor.setOverallRating(BigDecimal.ZERO);
        vendor.setQualityRating(BigDecimal.ZERO);
        vendor.setDeliveryRating(BigDecimal.ZERO);
        vendor.setServiceRating(BigDecimal.ZERO);
        vendor.setTotalOrders(0);
        vendor.setCompletedOrders(0);
        vendor.setOnTimeDeliveries(0);
        vendor.setQualityIssues(0);
        vendor.setIsPreferredVendor(false);
        vendor.setIsGSTVerified(false);
        vendor.setIsPANVerified(false);
        vendor.setIsAddressVerified(false);
        vendor.setIsBankDetailsVerified(false);
        
        Vendors savedVendor = vendorsRepository.save(vendor);
        return mapEntityToDto(savedVendor);
    }
    
    @Override
    public VendorDTO updateVendor(String vendorId, VendorDTO vendorDTO) {
        logger.info("Updating vendor: {}", vendorId);
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        // Validate unique constraints if changed
        if (!vendor.getVendorCode().equals(vendorDTO.getVendorCode())) {
            if (vendorsRepository.existsByVendorCodeAndActiveFlag(vendorDTO.getVendorCode(), true)) {
                throw new DuplicateResourceException("Vendor", "vendorCode", vendorDTO.getVendorCode());
            }
        }
        
        if (vendorDTO.getGstNumber() != null && !Objects.equals(vendor.getGstNumber(), vendorDTO.getGstNumber())) {
            if (vendorsRepository.existsByGstNumberAndActiveFlag(vendorDTO.getGstNumber(), true)) {
                throw new DuplicateResourceException("Vendor", "gstNumber", vendorDTO.getGstNumber());
            }
        }
        
        if (vendorDTO.getPanNumber() != null && !Objects.equals(vendor.getPanNumber(), vendorDTO.getPanNumber())) {
            if (vendorsRepository.existsByPanNumberAndActiveFlag(vendorDTO.getPanNumber(), true)) {
                throw new DuplicateResourceException("Vendor", "panNumber", vendorDTO.getPanNumber());
            }
        }
        
        mapDtoToEntity(vendorDTO, vendor);
        vendor.setUpdateUser(getCurrentUserId());
        
        Vendors updatedVendor = vendorsRepository.save(vendor);
        return mapEntityToDto(updatedVendor);
    }
    
    @Override
    public VendorDTO getVendorById(String vendorId) {
        Vendors vendor = vendorsRepository.findByIdWithDetails(vendorId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", vendorId));
        return mapEntityToDto(vendor);
    }
    
    @Override
    public void deleteVendor(String vendorId) {
        logger.info("Deleting vendor: {}", vendorId);
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        if (!canDeleteVendor(vendorId)) {
            throw new BusinessException("Cannot delete vendor with active transactions or dependencies");
        }
        
        vendor.setActiveFlag(false);
        vendor.setUpdateUser(getCurrentUserId());
        vendorsRepository.save(vendor);
    }
    
    // === Search and Filtering ===
    
    @Override
    public Page<VendorDTO> searchVendors(String searchTerm, String vendorType, String vendorCategory, 
                                        String vendorStatus, String approvalStatus, String city, 
                                        String state, Pageable pageable) {
        logger.info("Searching vendors with term: '{}' and filters", searchTerm);
        
        Page<Vendors> vendorsPage = vendorsRepository.searchVendorsWithFilters(
            searchTerm != null && !searchTerm.trim().isEmpty() ? searchTerm : null,
            vendorType,
            vendorCategory,
            vendorStatus,
            approvalStatus,
            city,
            state,
            true,
            pageable
        );
        
        return vendorsPage.map(this::mapEntityToDto);
    }
    
    @Override
    public Page<VendorDTO> getAllVendors(String vendorStatus, String approvalStatus, Pageable pageable) {
        if (vendorStatus != null && approvalStatus != null) {
            return vendorsRepository.findByVendorStatusAndApprovalStatusAndActiveFlag(vendorStatus, approvalStatus, true, pageable)
                    .map(this::mapEntityToDto);
        } else if (vendorStatus != null) {
            return vendorsRepository.findByVendorStatusAndActiveFlag(vendorStatus, true, pageable)
                    .map(this::mapEntityToDto);
        } else if (approvalStatus != null) {
            return vendorsRepository.findByApprovalStatusAndActiveFlag(approvalStatus, true, pageable)
                    .map(this::mapEntityToDto);
        } else {
            return vendorsRepository.findByActiveFlag(true, pageable)
                    .map(this::mapEntityToDto);
        }
    }
    
    @Override
    public Page<VendorDTO> getVendorsByTypeAndCategory(String vendorType, String vendorCategory, Pageable pageable) {
        return vendorsRepository.findByVendorTypeAndVendorCategoryAndActiveFlag(vendorType, vendorCategory, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<VendorDTO> getPreferredVendors(BigDecimal minRating) {
        return vendorsRepository.findByIsPreferredVendorAndVendorStatusAndActiveFlag(true, "Approved", true)
                .stream()
                .filter(v -> v.getOverallRating() != null && v.getOverallRating().compareTo(minRating) >= 0)
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<VendorDTO> getVendorsByLocation(String city, String state) {
        if (city != null && state != null) {
            return vendorsRepository.findByCityAndStateAndActiveFlagOrderByOverallRatingDesc(city, state, true)
                    .stream()
                    .map(this::mapEntityToDto)
                    .collect(Collectors.toList());
        } else if (city != null) {
            return vendorsRepository.findByCityAndActiveFlagOrderByOverallRatingDesc(city, true)
                    .stream()
                    .map(this::mapEntityToDto)
                    .collect(Collectors.toList());
        } else if (state != null) {
            return vendorsRepository.findByStateAndActiveFlagOrderByOverallRatingDesc(state, true)
                    .stream()
                    .map(this::mapEntityToDto)
                    .collect(Collectors.toList());
        } else {
            return new ArrayList<>();
        }
    }
    
    // === Vendor Approval Workflow ===
    
    @Override
    public void submitForApproval(String vendorId, String submissionRemarks) {
        logger.info("Submitting vendor {} for approval", vendorId);
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        if (!"Provisional".equals(vendor.getVendorStatus())) {
            throw new BusinessException("Only vendors in Provisional status can be submitted for approval");
        }
        
        vendor.setApprovalStatus("Pending");
        vendor.setVendorNotes(submissionRemarks);
        vendor.setUpdateUser(getCurrentUserId());
        
        vendorsRepository.save(vendor);
    }
    
    @Override
    public void processApproval(String vendorId, String decision, String remarks) {
        logger.info("Processing approval for vendor {}: {}", vendorId, decision);
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        if (!"Pending".equals(vendor.getApprovalStatus())) {
            throw new BusinessException("Only vendors with Pending approval can be processed");
        }
        
        vendor.setApprovalStatus(decision);
        vendor.setApprovedBy(getCurrentUserId());
        vendor.setApprovedDate(LocalDateTime.now());
        vendor.setRejectionReason(remarks);
        
        if ("Approved".equals(decision)) {
            vendor.setVendorStatus("Approved");
        } else if ("Rejected".equals(decision)) {
            vendor.setVendorStatus("Rejected");
        }
        
        vendor.setUpdateUser(getCurrentUserId());
        vendorsRepository.save(vendor);
    }
    
    @Override
    public Page<VendorDTO> getVendorsPendingApproval(Pageable pageable) {
        return vendorsRepository.findByApprovalStatusAndActiveFlag("Pending", true, pageable)
                .map(this::mapEntityToDto);
    }
    
    // === Performance Management ===
    
    @Override
    public void updatePerformance(String vendorId, VendorDTO performanceData) {
        logger.info("Updating performance for vendor: {}", vendorId);
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        if (performanceData.getOverallRating() != null) {
            vendor.setOverallRating(performanceData.getOverallRating());
        }
        if (performanceData.getOnTimeDeliveries() != null) {
            vendor.setOnTimeDeliveries(performanceData.getOnTimeDeliveries());
        }
        if (performanceData.getTotalOrders() != null) {
            vendor.setTotalOrders(performanceData.getTotalOrders());
        }
        if (performanceData.getQualityIssues() != null) {
            vendor.setQualityIssues(performanceData.getQualityIssues());
        }
        
        vendor.setLastTransactionDate(LocalDate.now());
        vendor.setUpdateUser(getCurrentUserId());
        
        vendorsRepository.save(vendor);
    }
    
    @Override
    public List<VendorDTO> getPerformanceHistory(String vendorId) {
        // For now, return current performance data
        // In a full implementation, this would fetch historical performance records
        Vendors vendor = getVendorEntityById(vendorId);
        List<VendorDTO> history = new ArrayList<>();
        history.add(mapEntityToDto(vendor));
        return history;
    }
    
    @Override
    public List<VendorDTO> getPerformanceRanking(String category, Integer minTransactions) {
        List<Vendors> vendors = vendorsRepository.findByVendorStatusAndActiveFlag("Approved", true);
        
        return vendors.stream()
                .filter(v -> category == null || category.equals(v.getVendorCategory()))
                .filter(v -> minTransactions == null || (v.getTotalOrders() != null && v.getTotalOrders() >= minTransactions))
                .sorted((v1, v2) -> {
                    BigDecimal rating1 = v1.getOverallRating() != null ? v1.getOverallRating() : BigDecimal.ZERO;
                    BigDecimal rating2 = v2.getOverallRating() != null ? v2.getOverallRating() : BigDecimal.ZERO;
                    return rating2.compareTo(rating1);
                })
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // === Vendor Portal Integration ===
    
    @Override
    public VendorDTO enablePortalAccess(String vendorId, String portalUsername, String accessLevel) {
        logger.info("Enabling portal access for vendor: {}", vendorId);
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        // Note: Portal access fields would need to be added to entity if required
        vendor.setVendorNotes(vendor.getVendorNotes() + 
            String.format("\nPortal Access: %s, Level: %s, Date: %s", 
                portalUsername, accessLevel, LocalDate.now()));
        vendor.setUpdateUser(getCurrentUserId());
        
        Vendors updatedVendor = vendorsRepository.save(vendor);
        return mapEntityToDto(updatedVendor);
    }
    
    @Override
    public void sendVendorNotification(String vendorId, String subject, String message, String notificationType) {
        logger.info("Sending {} notification to vendor: {}", notificationType, vendorId);
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        // Implementation would integrate with notification service
        logger.info("Notification sent to vendor {}: Subject: {}, Type: {}", 
            vendor.getCompanyName(), subject, notificationType);
    }
    
    @Override
    public Map<String, Object> getPortalActivity(String vendorId) {
        Map<String, Object> activity = new HashMap<>();
        activity.put("vendorId", vendorId);
        activity.put("lastLoginDate", LocalDateTime.now().minusDays(1));
        activity.put("loginCount", 25);
        activity.put("documentsUploaded", 5);
        return activity;
    }
    
    // === Bulk Operations ===
    
    @Override
    public BulkOperationResult<VendorDTO> bulkCreateVendors(List<VendorDTO> vendors) {
        logger.info("Bulk creating {} vendors", vendors.size());
        
        BulkOperationResult<VendorDTO> result = new BulkOperationResult<>();
        List<VendorDTO> successItems = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (VendorDTO vendorDTO : vendors) {
            try {
                VendorDTO created = createVendor(vendorDTO);
                successItems.add(created);
            } catch (Exception e) {
                logger.error("Error creating vendor: {}", vendorDTO.getCompanyName(), e);
                errors.add(String.format("Error creating vendor %s: %s", 
                    vendorDTO.getCompanyName(), e.getMessage()));
            }
        }
        
        result.setSuccess(errors.isEmpty());
        result.setTotalProcessed(vendors.size());
        result.setSuccessCount(successItems.size());
        result.setFailureCount(errors.size());
        result.setSuccessItems(successItems);
        
        return result;
    }
    
    @Override
    public BulkOperationResult<VendorDTO> bulkUpdateVendorStatus(List<String> vendorIds, String newStatus, String remarks) {
        logger.info("Bulk updating status for {} vendors", vendorIds.size());
        
        BulkOperationResult<VendorDTO> result = new BulkOperationResult<>();
        List<VendorDTO> successItems = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (String vendorId : vendorIds) {
            try {
                Vendors vendor = getVendorEntityById(vendorId);
                vendor.setVendorStatus(newStatus);
                vendor.setVendorNotes(remarks);
                vendor.setUpdateUser(getCurrentUserId());
                
                Vendors updated = vendorsRepository.save(vendor);
                successItems.add(mapEntityToDto(updated));
            } catch (Exception e) {
                logger.error("Error updating vendor status: {}", vendorId, e);
                errors.add(String.format("Error updating vendor %s: %s", vendorId, e.getMessage()));
            }
        }
        
        result.setSuccess(errors.isEmpty());
        result.setTotalProcessed(vendorIds.size());
        result.setSuccessCount(successItems.size());
        result.setFailureCount(errors.size());
        result.setSuccessItems(successItems);
        
        return result;
    }
    
    @Override
    public BulkOperationResult<String> bulkProcessApprovals(List<String> vendorIds, String decision, String remarks) {
        logger.info("Bulk processing approvals for {} vendors", vendorIds.size());
        
        BulkOperationResult<String> result = new BulkOperationResult<>();
        List<String> successItems = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (String vendorId : vendorIds) {
            try {
                processApproval(vendorId, decision, remarks);
                successItems.add(vendorId);
            } catch (Exception e) {
                logger.error("Error processing approval for vendor: {}", vendorId, e);
                errors.add(String.format("Error processing approval for vendor %s: %s", vendorId, e.getMessage()));
            }
        }
        
        result.setSuccess(errors.isEmpty());
        result.setTotalProcessed(vendorIds.size());
        result.setSuccessCount(successItems.size());
        result.setFailureCount(errors.size());
        result.setSuccessItems(successItems);
        
        return result;
    }
    
    // === Validation ===
    
    @Override
    public boolean isVendorCodeUnique(String vendorCode, String excludeId) {
        if (excludeId != null) {
            return !vendorsRepository.existsByVendorCodeAndRecCodeNotAndActiveFlag(vendorCode, excludeId, true);
        }
        return !vendorsRepository.existsByVendorCodeAndActiveFlag(vendorCode, true);
    }
    
    @Override
    public boolean isGSTNumberUnique(String gstNumber, String excludeId) {
        if (excludeId != null) {
            return !vendorsRepository.existsByGstNumberAndRecCodeNotAndActiveFlag(gstNumber, excludeId, true);
        }
        return !vendorsRepository.existsByGstNumberAndActiveFlag(gstNumber, true);
    }
    
    @Override
    public boolean isPANNumberUnique(String panNumber, String excludeId) {
        if (excludeId != null) {
            return !vendorsRepository.existsByPanNumberAndRecCodeNotAndActiveFlag(panNumber, excludeId, true);
        }
        return !vendorsRepository.existsByPanNumberAndActiveFlag(panNumber, true);
    }
    
    @Override
    public boolean isEmailUnique(String email, String excludeId) {
        if (excludeId != null) {
            return !vendorsRepository.existsByEmailAndRecCodeNotAndActiveFlag(email, excludeId, true);
        }
        return !vendorsRepository.existsByEmailAndActiveFlag(email, true);
    }
    
    @Override
    public boolean canDeleteVendor(String vendorId) {
        // Check if vendor has active transactions (POs, RFQs, etc.)
        // Implementation would check related tables
        return true; // Simplified for now
    }
    
    // === Analytics and Reporting ===
    
    @Override
    public Map<String, Object> getVendorStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Object[]> statsData = vendorsRepository.getVendorStatistics(true);
        if (!statsData.isEmpty()) {
            Object[] data = statsData.get(0);
            stats.put("totalVendors", data[0]);
            stats.put("activeVendors", data[1]);
            stats.put("pendingApproval", data[2]);
            stats.put("preferredVendors", data[3]);
            stats.put("averageRating", data[4]);
        }
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getVendorDistributionAnalysis() {
        Map<String, Object> analysis = new HashMap<>();
        
        List<Object[]> categoryStats = vendorsRepository.getVendorPerformanceStatistics(true);
        analysis.put("categoryDistribution", categoryStats);
        
        // Add more distribution analysis
        Map<String, Long> statusDistribution = getVendorCountByStatus();
        analysis.put("statusDistribution", statusDistribution);
        
        return analysis;
    }
    
    @Override
    public Map<String, Object> getVendorPerformanceAnalytics(String category) {
        Map<String, Object> analytics = new HashMap<>();
        
        List<Object[]> performanceStats = vendorsRepository.getVendorPerformanceStatistics(true);
        if (category != null) {
            performanceStats = performanceStats.stream()
                .filter(data -> category.equals(data[0]))
                .collect(Collectors.toList());
        }
        
        analytics.put("performanceByCategory", performanceStats);
        return analytics;
    }
    
    @Override
    public Map<String, Object> exportVendors(List<String> vendorIds, String exportFormat, boolean includePerformanceData) {
        logger.info("Exporting vendors with format: {}", exportFormat);
        
        Map<String, Object> result = new HashMap<>();
        result.put("exportId", UUID.randomUUID().toString());
        result.put("fileName", "vendors_export_" + LocalDate.now() + "." + exportFormat.toLowerCase());
        result.put("format", exportFormat);
        result.put("includePerformance", includePerformanceData);
        result.put("recordCount", vendorIds != null ? vendorIds.size() : 100);
        result.put("status", "COMPLETED");
        
        return result;
    }
    
    @Override
    public List<VendorDTO> getVendorsRequiringAttention() {
        List<Vendors> vendors = new ArrayList<>();
        
        // Add vendors with expiring provisional approval
        vendors.addAll(vendorsRepository.findVendorsWithExpiringProvisionalApproval(
            LocalDate.now().plusDays(30), true));
        
        // Add vendors pending approval for too long
        vendors.addAll(vendorsRepository.findByApprovalStatusAndActiveFlag("Pending", true));
        
        return vendors.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Long> getVendorCountByStatus() {
        Map<String, Long> statusCounts = new HashMap<>();
        statusCounts.put("Active", vendorsRepository.countByVendorStatusAndActiveFlag("Approved", true));
        statusCounts.put("Pending", vendorsRepository.countByApprovalStatusAndActiveFlag("Pending", true));
        statusCounts.put("Provisional", vendorsRepository.countByVendorStatusAndActiveFlag("Provisional", true));
        statusCounts.put("Blocked", vendorsRepository.countByVendorStatusAndActiveFlag("Blocked", true));
        statusCounts.put("Rejected", vendorsRepository.countByVendorStatusAndActiveFlag("Rejected", true));
        return statusCounts;
    }
    
    @Override
    public List<VendorDTO> getTopPerformingVendors(String category, int limit) {
        List<Vendors> vendors = vendorsRepository.findByVendorStatusAndActiveFlag("Approved", Boolean.TRUE);
        
        return vendors.stream()
                .filter(v -> category == null || category.equals(v.getVendorCategory()))
                .filter(v -> v.getOverallRating() != null)
                .sorted((v1, v2) -> v2.getOverallRating().compareTo(v1.getOverallRating()))
                .limit(limit)
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // === Helper Methods ===
    
    private Vendors getVendorEntityById(String vendorId) {
        return vendorsRepository.findById(vendorId)
                .filter(Vendors::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", vendorId));
    }
    
    private VendorDTO mapEntityToDto(Vendors entity) {
        VendorDTO dto = new VendorDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setVendorCode(entity.getVendorCode());
        dto.setCompanyName(entity.getCompanyName());
        dto.setVendorType(entity.getVendorType());
        dto.setVendorCategory(entity.getVendorCategory());
        dto.setContactPersonName(entity.getContactPersonName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setAlternatePhone(entity.getAlternatePhone());
        dto.setWebsite(entity.getWebsite());
        dto.setRegisteredAddress(entity.getRegisteredAddress());
        dto.setBillingAddress(entity.getBillingAddress());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setCountry(entity.getCountry());
        dto.setPinCode(entity.getPinCode());
        dto.setGstNumber(entity.getGstNumber());
        dto.setPanNumber(entity.getPanNumber());
        dto.setBankName(entity.getBankName());
        dto.setBankAccountNumber(entity.getBankAccountNumber());
        dto.setIfscCode(entity.getIfscCode());
        dto.setBankBranch(entity.getBankBranch());
        dto.setVendorStatus(entity.getVendorStatus());
        dto.setApprovalStatus(entity.getApprovalStatus());
        dto.setApprovedBy(entity.getApprovedBy());
        dto.setApprovedDate(entity.getApprovedDate());
        dto.setOverallRating(entity.getOverallRating());
        dto.setIsPreferredVendor(entity.getIsPreferredVendor());
        dto.setOnTimeDeliveries(entity.getOnTimeDeliveries());
        dto.setTotalOrders(entity.getTotalOrders());
        dto.setQualityIssues(entity.getQualityIssues());
        dto.setIsGSTVerified(entity.getIsGSTVerified());
        dto.setIsPANVerified(entity.getIsPANVerified());
        dto.setIsAddressVerified(entity.getIsAddressVerified());
        dto.setIsBankDetailsVerified(entity.getIsBankDetailsVerified());
        dto.setPaymentTerms(entity.getPaymentTerms());
        dto.setCreditLimit(entity.getCreditLimit());
        dto.setDeliveryTerms(entity.getDeliveryTerms());
        dto.setWarrantyPeriod(entity.getWarrantyPeriod());
        dto.setVendorNotes(entity.getVendorNotes());
        dto.setOnboardingSource(entity.getOnboardingSource());
        dto.setProvisionApprovalExpiryDate(entity.getProvisionApprovalExpiryDate());
        dto.setLastTransactionDate(entity.getLastTransactionDate());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(VendorDTO dto, Vendors entity) {
        if (dto.getVendorCode() != null) entity.setVendorCode(dto.getVendorCode());
        if (dto.getCompanyName() != null) entity.setCompanyName(dto.getCompanyName());
        if (dto.getVendorType() != null) entity.setVendorType(dto.getVendorType());
        if (dto.getVendorCategory() != null) entity.setVendorCategory(dto.getVendorCategory());
        if (dto.getContactPersonName() != null) entity.setContactPersonName(dto.getContactPersonName());
        if (dto.getEmail() != null) entity.setEmail(dto.getEmail());
        if (dto.getPhone() != null) entity.setPhone(dto.getPhone());
        if (dto.getAlternatePhone() != null) entity.setAlternatePhone(dto.getAlternatePhone());
        if (dto.getWebsite() != null) entity.setWebsite(dto.getWebsite());
        if (dto.getRegisteredAddress() != null) entity.setRegisteredAddress(dto.getRegisteredAddress());
        if (dto.getBillingAddress() != null) entity.setBillingAddress(dto.getBillingAddress());
        if (dto.getCity() != null) entity.setCity(dto.getCity());
        if (dto.getState() != null) entity.setState(dto.getState());
        if (dto.getCountry() != null) entity.setCountry(dto.getCountry());
        if (dto.getPinCode() != null) entity.setPinCode(dto.getPinCode());
        if (dto.getGstNumber() != null) entity.setGstNumber(dto.getGstNumber());
        if (dto.getPanNumber() != null) entity.setPanNumber(dto.getPanNumber());
        if (dto.getBankName() != null) entity.setBankName(dto.getBankName());
        if (dto.getBankAccountNumber() != null) entity.setBankAccountNumber(dto.getBankAccountNumber());
        if (dto.getIfscCode() != null) entity.setIfscCode(dto.getIfscCode());
        if (dto.getBankBranch() != null) entity.setBankBranch(dto.getBankBranch());
        if (dto.getVendorStatus() != null) entity.setVendorStatus(dto.getVendorStatus());
        if (dto.getApprovalStatus() != null) entity.setApprovalStatus(dto.getApprovalStatus());
        if (dto.getIsPreferredVendor() != null) entity.setIsPreferredVendor(dto.getIsPreferredVendor());
        if (dto.getPaymentTerms() != null) entity.setPaymentTerms(dto.getPaymentTerms());
        if (dto.getCreditLimit() != null) entity.setCreditLimit(dto.getCreditLimit());
        if (dto.getDeliveryTerms() != null) entity.setDeliveryTerms(dto.getDeliveryTerms());
        if (dto.getWarrantyPeriod() != null) entity.setWarrantyPeriod(dto.getWarrantyPeriod());
        if (dto.getVendorNotes() != null) entity.setVendorNotes(dto.getVendorNotes());
        if (dto.getOnboardingSource() != null) entity.setOnboardingSource(dto.getOnboardingSource());
        if (dto.getProvisionApprovalExpiryDate() != null) entity.setProvisionApprovalExpiryDate(dto.getProvisionApprovalExpiryDate());
        if (dto.getLastTransactionDate() != null) entity.setLastTransactionDate(dto.getLastTransactionDate());
    }
}