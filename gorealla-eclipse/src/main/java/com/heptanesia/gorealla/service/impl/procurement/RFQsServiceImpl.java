package com.heptanesia.gorealla.service.impl.procurement;

import com.heptanesia.gorealla.dto.procurement.*;
import com.heptanesia.gorealla.exception.BusinessException;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.exception.ValidationException;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.model.procurement.*;
import com.heptanesia.gorealla.repository.IndentItemsRepository;
import com.heptanesia.gorealla.repository.IndentsRepository;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.repository.VendorsRepository;
import com.heptanesia.gorealla.repository.procurement.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.procurement.RFQsService;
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
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class RFQsServiceImpl implements RFQsService {

    private static final Logger logger = LoggerFactory.getLogger(RFQsServiceImpl.class);

    @Autowired
    private RFQsRepository rfqsRepository;

    @Autowired
    private RFQItemsRepository rfqItemsRepository;

    @Autowired
    private RFQVendorsRepository rfqVendorsRepository;

    @Autowired
    private IndentsRepository indentsRepository;

    @Autowired
    private IndentItemsRepository indentItemsRepository;

    @Autowired
    private VendorsRepository vendorsRepository;

    @Autowired
    private UserRepository userRepository;

    // ==================== CREATE OPERATIONS ====================

    @Override
    public RFQDTO createRFQ(CreateRFQRequest request) {
        logger.info("Creating RFQ from indent: {}", request.getSourceIndentId());
        
        validateRFQForCreation(request);
        
        String currentUserId = getCurrentUserId();
        User currentUser = getUserEntityById(currentUserId);
        
        // Fetch source indent
        Indents sourceIndent = getIndentEntityById(request.getSourceIndentId());
        
        // Validate indent is approved
        if (!"Approved".equalsIgnoreCase(sourceIndent.getApprovalStatus())) {
            throw new ValidationException("Source indent must be approved before creating RFQ");
        }
        
        // Fetch selected indent items
        List<String> itemIds = request.getIndentItemIds();
        List<IndentItems> selectedItems = indentItemsRepository.findAllById(itemIds);
        if (selectedItems.size() != itemIds.size()) {
            throw new ValidationException("Some selected indent items do not exist");
        }
        
        // Validate all items belong to source indent and are approved
        for (IndentItems item : selectedItems) {
            if (!item.getIndent().getRecCode().equals(request.getSourceIndentId())) {
                throw new ValidationException("All selected items must belong to the source indent");
            }
            if (!item.getIsApproved()) {
                throw new ValidationException("All selected items must be approved");
            }
        }
        
        // Validate vendors exist and are active
        List<String> vendorIds = request.getVendors().stream()
            .map(CreateRFQRequest.VendorInvitation::getVendorId)
            .collect(Collectors.toList());
        List<Vendors> vendors = vendorsRepository.findAllById(vendorIds);
        if (vendors.size() != vendorIds.size()) {
            throw new ValidationException("Some selected vendors do not exist");
        }
        for (Vendors vendor : vendors) {
            if (!vendor.getActiveFlag()) {
                throw new ValidationException("All selected vendors must be active");
            }
        }
        
        // Create RFQ entity
        RFQs rfq = new RFQs();
        rfq.setRecCode(UUID.randomUUID().toString());
        rfq.setRfqNumber(generateRFQNumber());
        rfq.setSourceIndent(sourceIndent);
        rfq.setTreeNode(sourceIndent.getTreeNode());
        rfq.setLocation(sourceIndent.getLocation());
        rfq.setRfqTitle(request.getRfqTitle());
        rfq.setRfqDescription(request.getRfqDescription());
        rfq.setRfqType(request.getRfqType() != null ? request.getRfqType() : "Material");
        rfq.setRfqCategory(request.getRfqCategory());
        rfq.setRfqDate(request.getRfqDate() != null ? request.getRfqDate() : LocalDate.now());
        rfq.setQuotationDueDate(request.getQuotationDueDate());
        rfq.setQuotationValidityDays(request.getQuotationValidityDays() != null ? request.getQuotationValidityDays() : 30);
        rfq.setRequiredDeliveryDate(request.getRequiredDeliveryDate());
        rfq.setDeliveryTerms(request.getDeliveryTerms());
        rfq.setPaymentTerms(request.getPaymentTerms());
        rfq.setWarrantyRequirements(request.getWarrantyRequirements());
        rfq.setSpecialTermsAndConditions(request.getSpecialTermsAndConditions());
        rfq.setBiddingInstructions(request.getBiddingInstructions());
        rfq.setRfqStatus("Draft");
        rfq.setTotalVendorsInvited(vendorIds.size());
        rfq.setQuotationsReceived(0);
        rfq.setRequiresApproval(request.getRequiresApproval());
        
        if (request.getRequiresApproval()) {
            rfq.setApprovalStatus("Pending");
        } else {
            rfq.setApprovalStatus("Not Required");
        }
        
        rfq.setInsertUser(currentUserId);
        rfq.setInsertDate(LocalDateTime.now());
        rfq.setActiveFlag(true);
        
        rfq = rfqsRepository.save(rfq);
        logger.info("RFQ created with number: {}", rfq.getRfqNumber());
        
        // Create RFQ Items
        int lineNumber = 1;
        BigDecimal totalEstimatedValue = BigDecimal.ZERO;
        
        for (IndentItems indentItem : selectedItems) {
            RFQItems rfqItem = new RFQItems();
            rfqItem.setRecCode(UUID.randomUUID().toString());
            rfqItem.setRfq(rfq);
            rfqItem.setLineNumber(lineNumber++);
            rfqItem.setSourceIndentItem(indentItem);
            rfqItem.setItemMaster(indentItem.getItemMaster());
            rfqItem.setCustomItemName(indentItem.getCustomItemName());
            rfqItem.setCustomItemDescription(indentItem.getCustomItemDescription());
            rfqItem.setItemSpecifications(indentItem.getItemSpecifications());
            rfqItem.setTechnicalSpecifications(indentItem.getQualitySpecifications());
            rfqItem.setQualityRequirements(indentItem.getQualitySpecifications());
            rfqItem.setRequiredQuantity(indentItem.getRequiredQuantity());
            rfqItem.setUnit(indentItem.getUnit());
            rfqItem.setAlternateUnit(indentItem.getAlternateUnit());
            rfqItem.setAlternateQuantity(indentItem.getAlternateQuantity());
            rfqItem.setIsTestingRequired(indentItem.getIsTestingRequired());
            rfqItem.setTestingDetails(indentItem.getTestingRequirements());
            rfqItem.setIsSampleRequired(indentItem.getIsSampleRequired());
            rfqItem.setSampleQuantity(indentItem.getSampleQuantity());
            rfqItem.setEstimatedRate(indentItem.getEstimatedRate());
            rfqItem.setMaxBudgetRate(indentItem.getEstimatedRate());
            rfqItem.setBrandPreference(indentItem.getBrandPreference());
            rfqItem.setGradeRequirement(indentItem.getGradePreference());
            rfqItem.setRequiredDeliveryDate(indentItem.getRequiredByDate());
            rfqItem.setItemStatus("Active");
            rfqItem.setInsertUser(currentUserId);
            rfqItem.setInsertDate(LocalDateTime.now());
            rfqItem.setActiveFlag(true);
            
            rfqItemsRepository.save(rfqItem);
            
            if (indentItem.getEstimatedAmount() != null) {
                totalEstimatedValue = totalEstimatedValue.add(indentItem.getEstimatedAmount());
            }
        }
        
        // Update RFQ with totals
        rfq.setTotalItems(selectedItems.size());
        rfq.setTotalEstimatedValue(totalEstimatedValue);
        rfq = rfqsRepository.save(rfq);
        
        // Create RFQ Vendors
        for (CreateRFQRequest.VendorInvitation vendorMapping : request.getVendors()) {
            Vendors vendor = vendors.stream()
                .filter(v -> v.getRecCode().equals(vendorMapping.getVendorId()))
                .findFirst()
                .orElseThrow();
            
            RFQVendors rfqVendor = new RFQVendors();
            rfqVendor.setRecCode(UUID.randomUUID().toString());
            rfqVendor.setRfq(rfq);
            rfqVendor.setVendor(vendor);
            rfqVendor.setInvitedBy(currentUser);
            rfqVendor.setInvitationMethod(vendorMapping.getInvitationMethod() != null ? 
                vendorMapping.getInvitationMethod() : "Email");
            rfqVendor.setVendorStatus("Invited");
            rfqVendor.setQuotationSubmitted(false);
            rfqVendor.setInsertUser(currentUserId);
            rfqVendor.setInsertDate(LocalDateTime.now());
            rfqVendor.setActiveFlag(true);
            
            rfqVendorsRepository.save(rfqVendor);
        }
        
        logger.info("RFQ creation completed: {} items, {} vendors", selectedItems.size(), vendorIds.size());
        
        return getRFQById(rfq.getRecCode());
    }

    @Override
    public RFQItemDTO addRFQItem(String rfqId, RFQItemDTO itemDTO) {
        logger.info("Adding RFQ item for RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!canEditRFQ(rfq.getRecCode())) {
            throw new BusinessException("RFQ cannot be edited in current status: " + rfq.getRfqStatus());
        }
        
        String currentUserId = getCurrentUserId();
        
        RFQItems item = new RFQItems();
        item.setRecCode(UUID.randomUUID().toString());
        item.setRfq(rfq);
        item.setLineNumber(getNextLineNumber(rfqId));
        item.setItemSpecifications(itemDTO.getItemSpecifications());
        item.setRequiredQuantity(itemDTO.getRequiredQuantity());
        item.setUnit(itemDTO.getUnit());
        item.setRequiredDeliveryDate(itemDTO.getRequiredByDate());
        item.setItemStatus("Active");
        item.setInsertUser(currentUserId);
        item.setInsertDate(LocalDateTime.now());
        item.setActiveFlag(true);
        
        item = rfqItemsRepository.save(item);
        
        // Update RFQ totals
        recalculateRFQTotals(rfqId);
        
        logger.info("RFQ item created with ID: {}", item.getRecCode());
        
        return mapItemEntityToDto(item);
    }

    @Override
    public RFQVendorDTO addVendorToRFQ(String rfqId, String vendorId, String invitationMethod, String vendorNotes) {
        logger.info("Adding vendor to RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!canEditRFQ(rfq.getRecCode())) {
            throw new BusinessException("RFQ cannot be edited in current status: " + rfq.getRfqStatus());
        }
        
        Vendors vendor = getVendorEntityById(vendorId);
        
        if (!vendor.getActiveFlag()) {
            throw new ValidationException("Vendor is not active");
        }
        
        String currentUserId = getCurrentUserId();
        User currentUser = getUserEntityById(currentUserId);
        
        RFQVendors rfqVendor = new RFQVendors();
        rfqVendor.setRecCode(UUID.randomUUID().toString());
        rfqVendor.setRfq(rfq);
        rfqVendor.setVendor(vendor);
        rfqVendor.setInvitedBy(currentUser);
        rfqVendor.setInvitationMethod(invitationMethod != null ? invitationMethod : "Email");
        rfqVendor.setVendorStatus("Invited");
        rfqVendor.setQuotationSubmitted(false);
        rfqVendor.setInsertUser(currentUserId);
        rfqVendor.setInsertDate(LocalDateTime.now());
        rfqVendor.setActiveFlag(true);
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        // Update RFQ total vendors
        updateVendorCounts(rfqId);
        
        logger.info("Vendor added to RFQ: {}", rfqVendor.getRecCode());
        
        return mapVendorEntityToDto(rfqVendor);
    }

    // ==================== READ OPERATIONS ====================

    @Override
    @Transactional(readOnly = true)
    public RFQDTO getRFQById(String rfqId) {
        logger.debug("Fetching RFQ by ID: {}", rfqId);
        RFQs rfq = getRFQEntityById(rfqId);
        return mapEntityToDto(rfq);
    }

    @Override
    @Transactional(readOnly = true)
    public RFQDTO getRFQByNumber(String rfqNumber) {
        logger.debug("Fetching RFQ by number: {}", rfqNumber);
        RFQs rfq = rfqsRepository.findByRfqNumberAndActiveFlag(rfqNumber, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQ", rfqNumber));
        return mapEntityToDto(rfq);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RFQDTO> getAllRFQs(Pageable pageable) {
        logger.debug("Fetching all RFQs with pagination");
        return rfqsRepository.findByActiveFlagOrderByInsertDateDesc(true, pageable)
            .map(this::mapEntityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQItemDTO> getRFQItems(String rfqId) {
        logger.debug("Fetching items for RFQ: {}", rfqId);
        return rfqItemsRepository.findByRfqRecCodeAndActiveFlag(rfqId, true)
            .stream()
            .map(this::mapItemEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RFQItemDTO getRFQItemById(String itemId) {
        logger.debug("Fetching RFQ item by ID: {}", itemId);
        RFQItems item = rfqItemsRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("RFQItem", itemId));
        return mapItemEntityToDto(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQVendorDTO> getRFQVendors(String rfqId) {
        logger.debug("Fetching vendors for RFQ: {}", rfqId);
        return rfqVendorsRepository.findByRfqRecCodeAndActiveFlag(rfqId, true)
            .stream()
            .map(this::mapVendorEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RFQVendorDTO getRFQVendorById(String rfqVendorId) {
        logger.debug("Fetching RFQ vendor by ID: {}", rfqVendorId);
        RFQVendors rfqVendor = rfqVendorsRepository.findById(rfqVendorId)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor", rfqVendorId));
        return mapVendorEntityToDto(rfqVendor);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RFQDTO> searchRFQs(String searchTerm, Pageable pageable) {
        logger.debug("Searching RFQs with term: {}", searchTerm);
        return rfqsRepository.searchRFQs(searchTerm, true, pageable)
            .map(this::mapEntityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RFQDTO> getRFQsByProject(String projectNodeId, Pageable pageable) {
        logger.debug("Fetching RFQs for project: {}", projectNodeId);
        return rfqsRepository.findByTreeNodeRecCodeAndActiveFlag(projectNodeId, true, pageable)
            .map(this::mapEntityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RFQDTO> getRFQsBySourceIndent(String indentId, Pageable pageable) {
        logger.debug("Fetching RFQs for indent: {}", indentId);
        return rfqsRepository.findBySourceIndentRecCodeAndActiveFlag(indentId, true, pageable)
            .map(this::mapEntityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RFQDTO> getRFQsWithFilters(RFQSearchRequest searchRequest, Pageable pageable) {
        logger.debug("Fetching RFQs with filters");
        // Implementation depends on RFQSearchRequest fields
        return rfqsRepository.findByActiveFlagOrderByInsertDateDesc(true, pageable)
            .map(this::mapEntityToDto);
    }

    // ==================== UPDATE OPERATIONS ====================

    @Override
    public RFQDTO updateRFQ(String rfqId, RFQDTO rfqDTO) {
        logger.info("Updating RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!canEditRFQ(rfqId)) {
            throw new BusinessException("RFQ cannot be edited in current status: " + rfq.getRfqStatus());
        }
        
        String currentUserId = getCurrentUserId();
        
        rfq.setRfqTitle(rfqDTO.getRfqTitle());
        rfq.setRfqDescription(rfqDTO.getRfqDescription());
        rfq.setQuotationDueDate(rfqDTO.getQuotationDueDate());
        rfq.setRequiredDeliveryDate(rfqDTO.getRequiredDeliveryDate());
        rfq.setDeliveryTerms(rfqDTO.getDeliveryTerms());
        rfq.setPaymentTerms(rfqDTO.getPaymentTerms());
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ updated: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQItemDTO updateRFQItem(String rfqId, String itemId, RFQItemDTO itemDTO) {
        logger.info("Updating RFQ item: {}", itemId);
        
        RFQItems item = rfqItemsRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("RFQItem", itemId));
        
        if (!canEditRFQ(rfqId)) {
            throw new BusinessException("RFQ items cannot be edited in current status");
        }
        
        String currentUserId = getCurrentUserId();
        
        item.setItemSpecifications(itemDTO.getItemSpecifications());
        item.setRequiredQuantity(itemDTO.getRequiredQuantity());
        item.setUnit(itemDTO.getUnit());
        item.setRequiredDeliveryDate(itemDTO.getRequiredByDate());
        item.setUpdateUser(currentUserId);
        item.setUpdateDate(LocalDateTime.now());
        
        item = rfqItemsRepository.save(item);
        
        // Update RFQ totals
        recalculateRFQTotals(rfqId);
        
        logger.info("RFQ item updated: {}", itemId);
        
        return mapItemEntityToDto(item);
    }

    @Override
    public RFQVendorDTO updateRFQVendor(String rfqId, String vendorId, RFQVendorDTO vendorDTO) {
        logger.info("Updating RFQ vendor mapping");
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        if (!canEditRFQ(rfqId)) {
            throw new BusinessException("RFQ vendors cannot be edited in current status");
        }
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        logger.info("RFQ vendor updated");
        
        return mapVendorEntityToDto(rfqVendor);
    }

    // ==================== DELETE OPERATIONS ====================

    @Override
    public void deleteRFQ(String rfqId) {
        logger.info("Deleting RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!canEditRFQ(rfqId)) {
            throw new BusinessException("RFQ cannot be deleted in current status: " + rfq.getRfqStatus());
        }
        
        String currentUserId = getCurrentUserId();
        
        rfq.setActiveFlag(false);
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfqsRepository.save(rfq);
        
        logger.info("RFQ deleted: {}", rfqId);
    }

    @Override
    public void removeRFQItem(String rfqId, String itemId) {
        logger.info("Removing RFQ item: {}", itemId);
        
        RFQItems item = rfqItemsRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("RFQItem", itemId));
        
        if (!canEditRFQ(rfqId)) {
            throw new BusinessException("RFQ items cannot be deleted in current status");
        }
        
        String currentUserId = getCurrentUserId();
        
        item.setActiveFlag(false);
        item.setUpdateUser(currentUserId);
        item.setUpdateDate(LocalDateTime.now());
        
        rfqItemsRepository.save(item);
        
        // Update RFQ totals
        recalculateRFQTotals(rfqId);
        
        logger.info("RFQ item deleted: {}", itemId);
    }

    @Override
    public void removeVendorFromRFQ(String rfqId, String vendorId) {
        logger.info("Removing vendor from RFQ: {}", vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        if (!canEditRFQ(rfqId)) {
            throw new BusinessException("RFQ vendors cannot be deleted in current status");
        }
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setActiveFlag(false);
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendorsRepository.save(rfqVendor);
        
        // Update RFQ vendor counts
        updateVendorCounts(rfqId);
        
        logger.info("Vendor removed from RFQ");
    }

    // ==================== APPROVAL OPERATIONS ====================

    @Override
    public RFQDTO approveRFQ(String rfqId, String approvalNotes) {
        logger.info("Approving RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!canApproveRFQ(rfqId)) {
            throw new BusinessException("RFQ cannot be approved. Current status: " + rfq.getApprovalStatus());
        }
        
        String currentUserId = getCurrentUserId();
        User currentUser = getUserEntityById(currentUserId);
        
        rfq.setApprovalStatus("Approved");
        rfq.setApprovedBy(currentUser);
        rfq.setApprovedDate(LocalDateTime.now());
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ approved: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQDTO rejectRFQ(String rfqId, String rejectionReason) {
        logger.info("Rejecting RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!"Pending".equalsIgnoreCase(rfq.getApprovalStatus())) {
            throw new BusinessException("Only pending RFQs can be rejected");
        }
        
        String currentUserId = getCurrentUserId();
        User currentUser = getUserEntityById(currentUserId);
        
        rfq.setApprovalStatus("Rejected");
        rfq.setRfqStatus("Draft");
        rfq.setApprovedBy(currentUser);
        rfq.setApprovedDate(LocalDateTime.now());
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ rejected: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQDTO submitForApproval(String rfqId) {
        logger.info("Submitting RFQ for approval: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!rfq.getRequiresApproval()) {
            throw new BusinessException("RFQ does not require approval");
        }
        
        String currentUserId = getCurrentUserId();
        
        rfq.setApprovalStatus("Pending");
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ submitted for approval: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQDTO cancelRFQ(String rfqId, String cancellationReason) {
        logger.info("Cancelling RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        String currentUserId = getCurrentUserId();
        
        rfq.setRfqStatus("Cancelled");
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ cancelled: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    // ==================== WORKFLOW OPERATIONS ====================

    @Override
    public RFQDTO sendRFQToVendors(String rfqId) {
        logger.info("Sending RFQ to vendors: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!canSendRFQ(rfqId)) {
            throw new BusinessException("RFQ cannot be sent. Status: " + rfq.getRfqStatus() + 
                ", Approval: " + rfq.getApprovalStatus());
        }
        
        String currentUserId = getCurrentUserId();
        
        rfq.setRfqStatus("Sent");
        rfq.setSentDate(LocalDateTime.now());
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        // Update vendor invitation status
        List<RFQVendors> vendors = rfqVendorsRepository.findByRfqRecCodeAndActiveFlag(rfqId, true);
        for (RFQVendors vendor : vendors) {
            vendor.setVendorStatus("Sent");
            vendor.setInvitationDate(LocalDateTime.now());
            vendor.setUpdateUser(currentUserId);
            vendor.setUpdateDate(LocalDateTime.now());
            rfqVendorsRepository.save(vendor);
        }
        
        // TODO: Send notifications/emails to vendors
        logger.info("Notifications to be sent to {} vendors", vendors.size());
        
        logger.info("RFQ sent to vendors: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQDTO closeRFQ(String rfqId) {
        logger.info("Closing RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if ("Closed".equalsIgnoreCase(rfq.getRfqStatus())) {
            throw new BusinessException("RFQ is already closed");
        }
        
        String currentUserId = getCurrentUserId();
        
        rfq.setRfqStatus("Closed");
        rfq.setClosingDate(LocalDateTime.now());
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ closed: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQDTO reopenRFQ(String rfqId) {
        logger.info("Reopening RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        if (!"Closed".equalsIgnoreCase(rfq.getRfqStatus())) {
            throw new BusinessException("Only closed RFQs can be reopened");
        }
        
        String currentUserId = getCurrentUserId();
        
        rfq.setRfqStatus("Sent");
        rfq.setClosingDate(null);
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ reopened: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQDTO updateRFQStatus(String rfqId, String rfqStatus) {
        logger.info("Updating RFQ status: {} to {}", rfqId, rfqStatus);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        String currentUserId = getCurrentUserId();
        
        rfq.setRfqStatus(rfqStatus);
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ status updated: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    // ==================== VENDOR RESPONSE OPERATIONS ====================

    @Override
    public RFQVendorDTO recordVendorResponse(String rfqId, String vendorId, 
            String vendorStatus, String responseNotes) {
        logger.info("Recording vendor response for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setVendorStatus(vendorStatus);
        rfqVendor.setResponseDate(LocalDateTime.now());
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        logger.info("Vendor response recorded");
        
        return mapVendorEntityToDto(rfqVendor);
    }

    @Override
    public RFQVendorDTO recordQuotationSubmission(String rfqId, String vendorId, LocalDate validUntil) {
        logger.info("Recording quotation submission for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        if (rfqVendor.getQuotationSubmitted()) {
            throw new BusinessException("Quotation already submitted by this vendor");
        }
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setQuotationSubmitted(true);
        rfqVendor.setQuotationSubmittedDate(LocalDateTime.now());
        rfqVendor.setQuotationValidUntil(validUntil);
        rfqVendor.setVendorStatus("Quoted");
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        // Update RFQ quotations received count
        RFQs rfq = getRFQEntityById(rfqId);
        rfq.setQuotationsReceived(rfq.getQuotationsReceived() + 1);
        rfqsRepository.save(rfq);
        
        logger.info("Quotation submission recorded for vendor: {}", vendorId);
        
        return mapVendorEntityToDto(rfqVendor);
    }

    @Override
    public RFQVendorDTO recordVendorDecline(String rfqId, String vendorId, String declineReason) {
        logger.info("Recording vendor decline for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setVendorStatus("Declined");
        rfqVendor.setDeclineReason(declineReason);
        rfqVendor.setResponseDate(LocalDateTime.now());
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        logger.info("Vendor decline recorded");
        
        return mapVendorEntityToDto(rfqVendor);
    }

    // ==================== EVALUATION OPERATIONS ====================

    @Override
    public RFQVendorDTO evaluateVendor(String rfqId, String vendorId, 
            BigDecimal score, String evaluationNotes) {
        logger.info("Evaluating vendor for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        if (!rfqVendor.getQuotationSubmitted()) {
            throw new BusinessException("Cannot evaluate vendor without submitted quotation");
        }
        
        String currentUserId = getCurrentUserId();
        // @SuppressWarnings("unused")
		// User currentUser = getUserEntityById(currentUserId);
        
        rfqVendor.setEvaluationScore(score);
        rfqVendor.setEvaluationNotes(evaluationNotes);
        rfqVendor.setEvaluationStatus("Completed");
        rfqVendor.setEvaluatedDate(LocalDateTime.now());
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        logger.info("Vendor evaluation completed for: {}", vendorId);
        
        return mapVendorEntityToDto(rfqVendor);
    }

    @Override
    public RFQDTO startEvaluation(String rfqId) {
        logger.info("Starting evaluation for RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        String currentUserId = getCurrentUserId();
        
        rfq.setEvaluationStatus("InProgress");
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ evaluation started: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    public RFQDTO completeEvaluation(String rfqId) {
        logger.info("Completing evaluation for RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        String currentUserId = getCurrentUserId();
        
        rfq.setEvaluationStatus("Completed");
        rfq.setEvaluationCompletedDate(LocalDateTime.now());
        rfq.setUpdateUser(currentUserId);
        rfq.setUpdateDate(LocalDateTime.now());
        
        rfq = rfqsRepository.save(rfq);
        
        logger.info("RFQ evaluation completed: {}", rfqId);
        
        return mapEntityToDto(rfq);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQVendorDTO> getVendorEvaluations(String rfqId) {
        logger.debug("Fetching vendor evaluations for RFQ: {}", rfqId);
        return rfqVendorsRepository.findByRfqRecCodeAndEvaluationStatusAndActiveFlag(
            rfqId, "Completed", true)
            .stream()
            .map(this::mapVendorEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    public RFQVendorDTO selectVendor(String rfqId, String vendorId, String selectionReason) {
        logger.info("Selecting vendor for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        if (!rfqVendor.getQuotationSubmitted()) {
            throw new BusinessException("Cannot select vendor without submitted quotation");
        }
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setIsSelected(true);
        rfqVendor.setSelectionReason(selectionReason);
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        logger.info("Vendor selected: {}", vendorId);
        
        return mapVendorEntityToDto(rfqVendor);
    }

    @Override
    public RFQVendorDTO rejectVendor(String rfqId, String vendorId, String rejectionReason) {
        logger.info("Rejecting vendor for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setIsRejected(true);
        rfqVendor.setRejectionReason(rejectionReason);
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendor = rfqVendorsRepository.save(rfqVendor);
        
        logger.info("Vendor rejected: {}", vendorId);
        
        return mapVendorEntityToDto(rfqVendor);
    }

    // ==================== COMMUNICATION OPERATIONS ====================

    @Override
    public void sendRFQInvitation(String rfqId, String vendorId) {
        logger.info("Sending RFQ invitation to vendor: {}", vendorId);
        // TODO: Implement notification/email sending
        logger.info("RFQ invitation sent placeholder");
    }

    @Override
    public void sendRFQReminder(String rfqId, String vendorId) {
        logger.info("Sending RFQ reminder to vendor: {}", vendorId);
        // TODO: Implement notification/email sending
        logger.info("RFQ reminder sent placeholder");
    }

    @Override
    public void sendBulkReminders(String rfqId) {
        logger.info("Sending bulk reminders for RFQ: {}", rfqId);
        // TODO: Implement bulk notification/email sending
        logger.info("Bulk reminders sent placeholder");
    }

    @Override
    public void recordCommunication(String rfqId, String vendorId, String communicationNotes) {
        logger.info("Recording communication for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setLastCommunicationDate(LocalDateTime.now());
        rfqVendor.setCommunicationNotes(communicationNotes);
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendorsRepository.save(rfqVendor);
        
        logger.info("Communication recorded");
    }

    // ==================== FOLLOW-UP OPERATIONS ====================

    @Override
    public void scheduleFollowUp(String rfqId, String vendorId, LocalDate followUpDate) {
        logger.info("Scheduling follow-up for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        RFQVendors rfqVendor = rfqVendorsRepository.findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            rfqId, vendorId, true)
            .orElseThrow(() -> new ResourceNotFoundException("RFQVendor mapping not found", ""));
        
        String currentUserId = getCurrentUserId();
        
        rfqVendor.setFollowUpRequired(true);
        rfqVendor.setNextFollowUpDate(followUpDate);
        rfqVendor.setUpdateUser(currentUserId);
        rfqVendor.setUpdateDate(LocalDateTime.now());
        
        rfqVendorsRepository.save(rfqVendor);
        
        logger.info("Follow-up scheduled");
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQVendorDTO> getVendorsRequiringFollowUp(LocalDate date) {
        logger.debug("Fetching vendors requiring follow-up for date: {}", date);
        return rfqVendorsRepository.findByNextFollowUpDateAndActiveFlagOrderByInvitationDate(
            date, true)
            .stream()
            .map(this::mapVendorEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQVendorDTO> getOverdueFollowUps() {
        logger.debug("Fetching overdue follow-ups");
        return rfqVendorsRepository.findByNextFollowUpDateAndActiveFlagOrderByInvitationDate(
             LocalDate.now(), true)
            .stream()
            .map(this::mapVendorEntityToDto)
            .collect(Collectors.toList());
    }

    // ==================== BULK OPERATIONS ====================

    @Override
    public void bulkInviteVendors(String rfqId, List<String> vendorIds, String invitationMethod) {
        logger.info("Bulk inviting {} vendors to RFQ: {}", vendorIds.size(), rfqId);
        
        for (String vendorId : vendorIds) {
            try {
                addVendorToRFQ(rfqId, vendorId, invitationMethod, null);
            } catch (Exception e) {
                logger.error("Error inviting vendor: {}", vendorId, e);
            }
        }
        
        logger.info("Bulk invite completed");
    }

    @Override
    public void bulkEvaluateVendors(String rfqId, Map<String, BigDecimal> vendorScores) {
        logger.info("Bulk evaluating {} vendors for RFQ: {}", vendorScores.size(), rfqId);
        
        for (Map.Entry<String, BigDecimal> entry : vendorScores.entrySet()) {
            try {
                evaluateVendor(rfqId, entry.getKey(), entry.getValue(), null);
            } catch (Exception e) {
                logger.error("Error evaluating vendor: {}", entry.getKey(), e);
            }
        }
        
        logger.info("Bulk evaluation completed");
    }

    @Override
    public void bulkUpdateVendorStatus(String rfqId, List<String> vendorIds, String vendorStatus) {
        logger.info("Bulk updating vendor status for {} vendors", vendorIds.size());
        
        for (String vendorId : vendorIds) {
            try {
                recordVendorResponse(rfqId, vendorId, vendorStatus, null);
            } catch (Exception e) {
                logger.error("Error updating vendor status: {}", vendorId, e);
            }
        }
        
        logger.info("Bulk status update completed");
    }

    // ==================== VALIDATION ====================

    @Override
    @Transactional(readOnly = true)
    public boolean isRFQNumberUnique(String rfqNumber) {
        return !rfqsRepository.existsByRfqNumberAndActiveFlag(rfqNumber, true);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canEditRFQ(String rfqId) {
        RFQs rfq = getRFQEntityById(rfqId);
        String status = rfq.getRfqStatus();
        return "Draft".equalsIgnoreCase(status) || "Rejected".equalsIgnoreCase(status);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canApproveRFQ(String rfqId) {
        RFQs rfq = getRFQEntityById(rfqId);
        return rfq.getRequiresApproval() && "Pending".equalsIgnoreCase(rfq.getApprovalStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canSendRFQ(String rfqId) {
        RFQs rfq = getRFQEntityById(rfqId);
        if (!"Draft".equalsIgnoreCase(rfq.getRfqStatus())) {
            return false;
        }
        if (rfq.getRequiresApproval()) {
            return "Approved".equalsIgnoreCase(rfq.getApprovalStatus());
        }
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canCancelRFQ(String rfqId) {
        RFQs rfq = getRFQEntityById(rfqId);
        return !"Cancelled".equalsIgnoreCase(rfq.getRfqStatus()) && 
               !"Closed".equalsIgnoreCase(rfq.getRfqStatus());
    }

    @Override
    public String generateRFQNumber() {
        LocalDate now = LocalDate.now();
        String yearMonth = String.format("%02d%02d", now.getYear() % 100, now.getMonthValue());
        String prefix = "RFQ" + yearMonth;
        
        Integer maxSeq = rfqsRepository.getNextRFQSequence(yearMonth);
        int nextSeq = (maxSeq != null ? maxSeq : 0) + 1;
        
        return String.format("%s%04d", prefix, nextSeq);
    }

    // ==================== STATISTICS & ANALYTICS ====================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRFQStatistics(String projectNodeId) {
        logger.debug("Fetching RFQ statistics for project: {}", projectNodeId);
        // TODO: Implement comprehensive statistics
        return Map.of("status", "not_implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getVendorResponseStatistics(String rfqId) {
        logger.debug("Fetching vendor response statistics for RFQ: {}", rfqId);
        
        RFQs rfq = getRFQEntityById(rfqId);
        
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalVendors", rfq.getTotalVendorsInvited());
        stats.put("quotationsReceived", rfq.getQuotationsReceived());
        stats.put("quotationsPending", rfq.getTotalVendorsInvited() - rfq.getQuotationsReceived());
        stats.put("responseRate", rfq.getTotalVendorsInvited() > 0 
            ? (rfq.getQuotationsReceived() * 100.0 / rfq.getTotalVendorsInvited()) : 0);
        
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getEvaluationStatistics(String rfqId) {
        logger.debug("Fetching evaluation statistics for RFQ: {}", rfqId);
        // TODO: Implement evaluation statistics
        return Map.of("status", "not_implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardMetrics(String userId) {
        logger.debug("Fetching dashboard metrics for user: {}", userId);
        // TODO: Implement dashboard metrics
        return Map.of("status", "not_implemented");
    }

    // ==================== REPORTS ====================

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsForReport(RFQReportRequest reportRequest) {
        logger.info("Generating RFQ report");
        // TODO: Implement report generation with filters
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRFQSummaryReport(String projectNodeId, LocalDate startDate, LocalDate endDate) {
        logger.info("Generating RFQ summary report");
        // TODO: Implement summary report
        return Map.of("status", "not_implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getVendorPerformanceReport(String vendorId, LocalDate startDate, LocalDate endDate) {
        logger.info("Generating vendor performance report");
        // TODO: Implement vendor performance report
        return Map.of("status", "not_implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRFQComparisonReport(String rfqId) {
        logger.info("Generating RFQ comparison report");
        // TODO: Implement comparison report
        return Map.of("status", "not_implemented");
    }

    // ==================== WORKFLOW OPERATIONS ====================

    @Override
    public RFQDTO moveToNextApprovalStep(String rfqId) {
        logger.info("Moving RFQ to next approval step: {}", rfqId);
        // TODO: Implement approval workflow progression
        throw new UnsupportedOperationException("Approval workflow not yet implemented");
    }

    @Override
    public RFQDTO assignApprovalWorkflow(String rfqId, String workflowId) {
        logger.info("Assigning approval workflow to RFQ: {}", rfqId);
        // TODO: Implement workflow assignment
        throw new UnsupportedOperationException("Approval workflow not yet implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsPendingApprovalForUser(String userId) {
        logger.debug("Fetching RFQs pending approval for user: {}", userId);
        // TODO: Implement user-specific pending approvals
        return List.of();
    }

    // ==================== EXPORT OPERATIONS ====================

    @Override
    public Map<String, Object> exportRFQs(List<String> rfqIds, String exportFormat) {
        logger.info("Exporting RFQs to format: {}", exportFormat);
        // TODO: Implement export functionality
        throw new UnsupportedOperationException("Export not yet implemented");
    }

    @Override
    public Map<String, Object> exportRFQItems(String rfqId, String exportFormat) {
        logger.info("Exporting RFQ items to format: {}", exportFormat);
        // TODO: Implement export functionality
        throw new UnsupportedOperationException("Export not yet implemented");
    }

    @Override
    public Map<String, Object> exportVendorComparison(String rfqId, String exportFormat) {
        logger.info("Exporting vendor comparison to format: {}", exportFormat);
        // TODO: Implement export functionality
        throw new UnsupportedOperationException("Export not yet implemented");
    }

    // ==================== NOTIFICATION OPERATIONS ====================

    @Override
    public void sendRFQNotification(String rfqId, String notificationType, List<String> recipientIds) {
        logger.info("Sending RFQ notification: {}", notificationType);
        // TODO: Implement notification sending
        logger.info("RFQ notification placeholder");
    }

    @Override
    public void sendApprovalReminder(String rfqId) {
        logger.info("Sending approval reminder for RFQ: {}", rfqId);
        // TODO: Implement approval reminder
        logger.info("Approval reminder placeholder");
    }

    @Override
    public void sendQuotationDueReminder(String rfqId) {
        logger.info("Sending quotation due reminder for RFQ: {}", rfqId);
        // TODO: Implement quotation due reminder
        logger.info("Quotation due reminder placeholder");
    }

    // ==================== UTILITY METHODS ====================

    @Override
    public void recalculateRFQTotals(String rfqId) {
        List<RFQItems> items = rfqItemsRepository.findByRfqRecCodeAndActiveFlag(rfqId, true);
        
        int totalItems = items.size();
        BigDecimal totalValue = items.stream()
            .filter(item -> item.getEstimatedRate() != null && item.getRequiredQuantity() != null)
            .map(item -> item.getEstimatedRate().multiply(item.getRequiredQuantity()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        RFQs rfq = getRFQEntityById(rfqId);
        rfq.setTotalItems(totalItems);
        rfq.setTotalEstimatedValue(totalValue);
        
        rfqsRepository.save(rfq);
    }

    @Override
    public void updateVendorCounts(String rfqId) {
        long activeVendors = rfqVendorsRepository.countByRfqRecCodeAndActiveFlag(rfqId, true);
        
        RFQs rfq = getRFQEntityById(rfqId);
        rfq.setTotalVendorsInvited((int) activeVendors);
        
        rfqsRepository.save(rfq);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getDuplicateRFQs(String rfqId) {
        logger.debug("Finding duplicate RFQs for: {}", rfqId);
        // TODO: Implement duplicate detection
        return List.of();
    }

    @Override
    public RFQDTO cloneRFQ(String rfqId, String newRFQTitle) {
        logger.info("Cloning RFQ: {}", rfqId);
        // TODO: Implement RFQ cloning
        throw new UnsupportedOperationException("RFQ cloning not yet implemented");
    }

    // ==================== VENDOR PORTAL OPERATIONS ====================

    @Override
    public String generateVendorAccessToken(String rfqId, String vendorId) {
        logger.info("Generating vendor access token for RFQ: {}, Vendor: {}", rfqId, vendorId);
        // TODO: Implement token generation
        return UUID.randomUUID().toString();
    }

    @Override
    @Transactional(readOnly = true)
    public RFQVendorDTO validateVendorAccessToken(String accessToken) {
        logger.debug("Validating vendor access token");
        // TODO: Implement token validation
        throw new UnsupportedOperationException("Token validation not yet implemented");
    }

    @Override
    public void revokeVendorAccess(String rfqId, String vendorId) {
        logger.info("Revoking vendor access for RFQ: {}, Vendor: {}", rfqId, vendorId);
        // TODO: Implement access revocation
        logger.info("Vendor access revoked placeholder");
    }

    // ==================== STATUS-BASED QUERIES ====================

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsByStatus(String rfqStatus) {
        return rfqsRepository.findByRfqStatusAndActiveFlag(rfqStatus, true)
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsByApprovalStatus(String approvalStatus) {
        return rfqsRepository.findByApprovalStatusAndActiveFlag(approvalStatus, true)
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsByEvaluationStatus(String evaluationStatus) {
        return rfqsRepository.findByEvaluationStatusAndActiveFlag(evaluationStatus, true)
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getPendingRFQs() {
        return getRFQsByStatus("Pending");
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getApprovedRFQs() {
        return getRFQsByApprovalStatus("Approved");
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getOverdueRFQs() {
        return rfqsRepository.findOverdueRFQs(LocalDate.now(), true)
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsAwaitingVendorResponse() {
        return rfqsRepository.findByRfqStatusAndActiveFlag("Sent", true)
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsByLocation(String locationId) {
        return rfqsRepository.findByLocationRecCodeAndActiveFlag(locationId, true)
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsByDateRange(LocalDate startDate, LocalDate endDate) {
        return rfqsRepository.findByRfqDateBetweenAndActiveFlag(startDate, endDate, true)
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRFQsDueByDate(LocalDate date) {
        return rfqsRepository.findByQuotationDueDateBeforeAndActiveFlagAndRfqStatusNotIn(date, true, Arrays.asList("Closed", "Cancelled"))
            .stream()
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RFQDTO> getRecentRFQs(int limit) {
        return rfqsRepository.findByActiveFlagOrderByInsertDateDesc(true)
            .stream()
            .limit(limit)
            .map(this::mapEntityToDto)
            .collect(Collectors.toList());
    }

    // ==================== HELPER METHODS ====================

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
    
    private RFQs getRFQEntityById(String rfqId) {
        return rfqsRepository.findById(rfqId)
            .orElseThrow(() -> new ResourceNotFoundException("RFQ", rfqId));
    }

    private Indents getIndentEntityById(String indentId) {
        return indentsRepository.findById(indentId)
            .orElseThrow(() -> new ResourceNotFoundException("Indent", indentId));
    }

    private Vendors getVendorEntityById(String vendorId) {
        return vendorsRepository.findById(vendorId)
            .orElseThrow(() -> new ResourceNotFoundException("Vendor", vendorId));
    }

    private User getUserEntityById(String userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private void validateRFQForCreation(CreateRFQRequest request) {
        if (request.getIndentItemIds() == null || request.getIndentItemIds().isEmpty()) {
            throw new ValidationException("At least one indent item must be selected");
        }
        if (request.getVendors() == null || request.getVendors().isEmpty()) {
            throw new ValidationException("At least one vendor must be selected");
        }
        if (request.getQuotationDueDate() == null) {
            throw new ValidationException("Quotation due date is required");
        }
        if (request.getQuotationDueDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Quotation due date cannot be in the past");
        }
    }

    private int getNextLineNumber(String rfqId) {
        Integer maxLineNumber = rfqItemsRepository.getNextLineNumber(rfqId, true);
        return (maxLineNumber != null ? maxLineNumber : 0) + 1;
    }

    private RFQDTO mapEntityToDto(RFQs entity) {
        RFQDTO dto = new RFQDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setRfqNumber(entity.getRfqNumber());
        dto.setRfqTitle(entity.getRfqTitle());
        dto.setRfqDescription(entity.getRfqDescription());
        dto.setSourceType(entity.getSourceType());
        dto.setSourceIndentId(entity.getSourceIndent() != null ? entity.getSourceIndent().getRecCode() : null);
        dto.setSourceIndentNumber(entity.getSourceIndent() != null ? entity.getSourceIndent().getIndentNumber() : null);
        dto.setTreeNodeId(entity.getTreeNode() != null ? entity.getTreeNode().getRecCode() : null);
        dto.setTreeNodeName(entity.getTreeNode() != null ? entity.getTreeNode().getNodeName() : null);
        dto.setLocationId(entity.getLocation() != null ? entity.getLocation().getRecCode() : null);
        dto.setLocationName(entity.getLocation() != null ? entity.getLocation().getLocationName() : null);
        dto.setRfqType(entity.getRfqType());
        dto.setRfqCategory(entity.getRfqCategory());
        dto.setRfqDate(entity.getRfqDate());
        dto.setQuotationDueDate(entity.getQuotationDueDate());
        dto.setQuotationValidityDays(entity.getQuotationValidityDays());
        dto.setRequiredDeliveryDate(entity.getRequiredDeliveryDate());
        dto.setDeliveryTerms(entity.getDeliveryTerms());
        dto.setPaymentTerms(entity.getPaymentTerms());
        dto.setWarrantyRequirements(entity.getWarrantyRequirements());
        dto.setSpecialTermsAndConditions(entity.getSpecialTermsAndConditions());
        dto.setBiddingInstructions(entity.getBiddingInstructions());
        dto.setRfqStatus(entity.getRfqStatus());
        dto.setTotalVendorsInvited(entity.getTotalVendorsInvited());
        dto.setQuotationsReceived(entity.getQuotationsReceived());
        dto.setTotalItems(entity.getTotalItems());
        dto.setTotalEstimatedValue(entity.getTotalEstimatedValue());
        dto.setRequiresApproval(entity.getRequiresApproval());
        dto.setApprovalStatus(entity.getApprovalStatus());
        dto.setApprovedById(entity.getApprovedBy() != null ? entity.getApprovedBy().getRecCode() : null);
        dto.setApprovedByName(entity.getApprovedBy() != null ? entity.getApprovedBy().getFullName() : null);
        dto.setApprovedDate(entity.getApprovedDate());
        dto.setEvaluationStatus(entity.getEvaluationStatus());
        dto.setSentDate(entity.getSentDate());
        dto.setClosingDate(entity.getClosingDate());
        dto.setEvaluationCompletedDate(entity.getEvaluationCompletedDate());
        dto.setRfqNotes(entity.getRfqNotes());
        dto.setAttachmentCount(entity.getAttachmentCount());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        dto.setActiveFlag(entity.getActiveFlag());
        
        // Computed fields
        dto.setCanEdit(canEditRFQ(entity.getRecCode()));
        dto.setCanApprove(canApproveRFQ(entity.getRecCode()));
        dto.setCanSend(canSendRFQ(entity.getRecCode()));
        dto.setCanCancel(canCancelRFQ(entity.getRecCode()));
        
        if (entity.getQuotationDueDate() != null) {
            long daysTodue = ChronoUnit.DAYS.between(LocalDate.now(), entity.getQuotationDueDate());
            dto.setDaysToQuotationDue((int) daysTodue);
            dto.setOverdue(daysTodue < 0);
        }
        
        return dto;
    }

    private RFQItemDTO mapItemEntityToDto(RFQItems entity) {
        RFQItemDTO dto = new RFQItemDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setRfqId(entity.getRfq().getRecCode());
        dto.setRfqNumber(entity.getRfq().getRfqNumber());
        dto.setLineNumber(entity.getLineNumber());
        dto.setSourceIndentItemId(entity.getSourceIndentItem() != null ? entity.getSourceIndentItem().getRecCode() : null);
        dto.setItemMasterId(entity.getItemMaster() != null ? entity.getItemMaster().getRecCode() : null);
        dto.setItemName(entity.getItemMaster() != null ? entity.getItemMaster().getItemName() : entity.getCustomItemName());
        dto.setItemCode(entity.getItemMaster() != null ? entity.getItemMaster().getItemCode() : null);
        dto.setCustomItemName(entity.getCustomItemName());
        dto.setCustomItemDescription(entity.getCustomItemDescription());
        dto.setItemSpecifications(entity.getItemSpecifications());
        dto.setTechnicalSpecifications(entity.getTechnicalSpecifications());
        dto.setQualityRequirements(entity.getQualityRequirements());
        dto.setRequiredQuantity(entity.getRequiredQuantity());
        dto.setUnit(entity.getUnit());
        dto.setAlternateUnit(entity.getAlternateUnit());
        dto.setAlternateQuantity(entity.getAlternateQuantity());
        dto.setIsTestingRequired(entity.getIsTestingRequired());
        dto.setTestingRequirements(entity.getTestingDetails());
        dto.setIsSampleRequired(entity.getIsSampleRequired());
        dto.setSampleQuantity(entity.getSampleQuantity());
        dto.setSampleDeadline(entity.getSampleDeadline());
        dto.setEstimatedUnitPrice(entity.getEstimatedRate());
        dto.setMaxBudgetRate(entity.getMaxBudgetRate());
        dto.setBrandPreference(entity.getBrandPreference());
        dto.setGradeRequirement(entity.getGradeRequirement());
        dto.setIsAlternativeAllowed(entity.getIsAlternativeAllowed());
        dto.setRequiredByDate(entity.getRequiredDeliveryDate());
        dto.setPartialDeliveryAllowed(entity.getPartialDeliveryAllowed());
        dto.setItemStatus(entity.getItemStatus());
        dto.setQuotationsReceivedCount(entity.getQuotationsReceivedCount());
        dto.setItemNotes(entity.getItemNotes());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        dto.setActiveFlag(entity.getActiveFlag());
        
        return dto;
    }

    private RFQVendorDTO mapVendorEntityToDto(RFQVendors entity) {
        RFQVendorDTO dto = new RFQVendorDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setRfqId(entity.getRfq().getRecCode());
        dto.setRfqNumber(entity.getRfq().getRfqNumber());
        dto.setVendorId(entity.getVendor().getRecCode());
        dto.setVendorName(entity.getVendor().getCompanyName());
        dto.setVendorCode(entity.getVendor().getVendorCode());
        dto.setVendorEmail(entity.getVendor().getEmail());
        dto.setVendorPhone(entity.getVendor().getPhone());
        dto.setVendorContactPerson(entity.getVendor().getContactPersonName());
        dto.setInvitationDate(entity.getInvitationDate());
        dto.setInvitedById(entity.getInvitedBy() != null ? entity.getInvitedBy().getRecCode() : null);
        dto.setInvitedByName(entity.getInvitedBy() != null ? entity.getInvitedBy().getFullName() : null);
        dto.setInvitationMethod(entity.getInvitationMethod());
        dto.setVendorStatus(entity.getVendorStatus());
        dto.setResponseDate(entity.getResponseDate());
        dto.setDeclineReason(entity.getDeclineReason());
        dto.setQuotationSubmitted(entity.getQuotationSubmitted());
        dto.setQuotationSubmittedDate(entity.getQuotationSubmittedDate());
        dto.setQuotationValidUntil(entity.getQuotationValidUntil());
        dto.setEvaluationStatus(entity.getEvaluationStatus());
        dto.setEvaluationScore(entity.getEvaluationScore());
        dto.setEvaluationNotes(entity.getEvaluationNotes());
        dto.setEvaluatedDate(entity.getEvaluatedDate());
        dto.setIsSelected(entity.getIsSelected());
        dto.setSelectionReason(entity.getSelectionReason());
        dto.setIsRejected(entity.getIsRejected());
        dto.setRejectionReason(entity.getRejectionReason());
        dto.setLastCommunicationDate(entity.getLastCommunicationDate());
        dto.setCommunicationNotes(entity.getCommunicationNotes());
        dto.setFollowUpRequired(entity.getFollowUpRequired());
        dto.setNextFollowUpDate(entity.getNextFollowUpDate());
        dto.setAccessToken(entity.getAccessToken());
        dto.setAccessTokenExpiry(entity.getAccessTokenExpiry());
        dto.setVendorPortalAccessed(entity.getVendorPortalAccessed());
        dto.setLastAccessDate(entity.getLastAccessDate());
        dto.setVendorNotes(entity.getVendorNotes());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        dto.setActiveFlag(entity.getActiveFlag());
        
        return dto;
    }
}