package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.procurement.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.IndentsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class IndentsServiceImpl implements IndentsService {
    
    private static final Logger logger = LoggerFactory.getLogger(IndentsServiceImpl.class);
    
    @Autowired
    private IndentsRepository indentsRepository;
    
    @Autowired
    private IndentItemsRepository indentItemsRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private LocationsRepository locationsRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ItemsMasterRepository itemsMasterRepository;
    
    @Autowired
    private VendorsRepository vendorsRepository;
    
    @Autowired
    private ApprovalWorkflowsRepository approvalWorkflowsRepository;
    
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
    public IndentsDTO createIndent(CreateIndentRequest request) {
        logger.info("Creating new indent: {}", request.getIndentTitle());
        
        // Validate the request
        validateIndentForCreation(request);
        
        Indents indent = new Indents();
        
        // Set basic information
        indent.setIndentNumber(generateIndentNumber());
        indent.setIndentTitle(request.getIndentTitle());
        indent.setIndentDescription(request.getIndentDescription());
        indent.setIndentType(request.getIndentType() != null ? request.getIndentType() : "Material");
        indent.setPriority(request.getPriority() != null ? request.getPriority() : "Normal");
        
        // Set project and location
        TreeNodes projectNode = getTreeNodeEntityById(request.getTreeNodeId());
        indent.setTreeNode(projectNode);
        
        if (request.getLocationId() != null) {
            Locations location = getLocationEntityById(request.getLocationId());
            indent.setLocation(location);
        }
        
        // Set requestor information
        User requestedBy = getUserEntityById(request.getRequestedById());
        indent.setRequestedBy(requestedBy);
        indent.setRequestorDepartment(request.getRequestorDepartment());
        indent.setRequestedDate(request.getRequestedDate());
        indent.setRequiredByDate(request.getRequiredByDate());
        
        // Set purpose and justification
        indent.setPurposeOfIndent(request.getPurposeOfIndent());
        indent.setWorkDescription(request.getWorkDescription());
        indent.setJustification(request.getJustification());
        
        // Set budget information
        indent.setEstimatedBudget(request.getEstimatedBudget());
        indent.setBudgetCode(request.getBudgetCode());
        indent.setIsBudgetApproved(request.getIsBudgetApproved() != null ? request.getIsBudgetApproved() : false);
        
        // Set approval workflow
        indent.setRequiresApproval(request.getRequiresApproval() != null ? request.getRequiresApproval() : true);
        if (request.getApprovalWorkflowId() != null) {
            ApprovalWorkflows workflow = getApprovalWorkflowEntityById(request.getApprovalWorkflowId());
            indent.setApprovalWorkflow(workflow);
        }
        
        // Set special instructions
        indent.setDeliveryInstructions(request.getDeliveryInstructions());
        indent.setQualityRequirements(request.getQualityRequirements());
        indent.setSpecialTerms(request.getSpecialTerms());
        
        // Set timeline
        indent.setExpectedRFQDate(request.getExpectedRFQDate());
        indent.setExpectedPODate(request.getExpectedPODate());
        indent.setExpectedDeliveryDate(request.getExpectedDeliveryDate());
        
        // Set status
        indent.setIndentStatus("Draft");
        indent.setIsUrgent(request.getIsUrgent() != null ? request.getIsUrgent() : false);
        indent.setIndentNotes(request.getIndentNotes());
        
        // Set initial values
        indent.setTotalItemsCount(request.getIndentItems().size());
        indent.setProcessedItemsCount(0);
        
        // Save indent first
        indent = indentsRepository.save(indent);
        
        // Create indent items
        List<IndentItems> indentItems = new ArrayList<>();
        for (int i = 0; i < request.getIndentItems().size(); i++) {
            CreateIndentItemRequest itemRequest = request.getIndentItems().get(i);
            IndentItems indentItem = createIndentItemEntity(indent, itemRequest, i + 1);
            indentItems.add(indentItem);
        }
        
        // Save all indent items
        indentItemsRepository.saveAll(indentItems);
        
        // Calculate and update total estimated amount
        recalculateIndentTotals(indent.getRecCode());
        
        logger.info("Successfully created indent with number: {}", indent.getIndentNumber());
        return mapEntityToDto(indentsRepository.findById(indent.getRecCode()).orElse(indent));
    }
    
    @Override
    @Transactional(readOnly = true)
    public IndentsDTO getIndentById(String indentId) {
        logger.info("Fetching indent with ID: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        IndentsDTO dto = mapEntityToDto(indent);
        
        // Load indent items
        List<IndentItems> items = indentItemsRepository.findByIndentRecCodeAndActiveFlagOrderByLineNumber(
                indentId, true);
        dto.setIndentItems(items.stream().map(this::mapItemEntityToDto).collect(Collectors.toList()));
        
        return dto;
    }
    
    @Override
    @Transactional(readOnly = true)
    public IndentsDTO getIndentByNumber(String indentNumber) {
        logger.info("Fetching indent with number: {}", indentNumber);
        
        Indents indent = indentsRepository.findByIndentNumberAndActiveFlag(indentNumber, true)
                .orElseThrow(() -> new ResourceNotFoundException("indentNumber", indentNumber));
        
        return mapEntityToDto(indent);
    }
    
    @Override
    public IndentsDTO updateIndent(String indentId, IndentsDTO indentDTO) {
        logger.info("Updating indent: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        
        // Check if indent can be edited
        if (!canEditIndent(indentId)) {
            throw new BusinessException("Indent cannot be edited in current status: " + indent.getIndentStatus());
        }
        
        // Update allowed fields
        if (indentDTO.getIndentTitle() != null) indent.setIndentTitle(indentDTO.getIndentTitle());
        if (indentDTO.getIndentDescription() != null) indent.setIndentDescription(indentDTO.getIndentDescription());
        if (indentDTO.getPriority() != null) indent.setPriority(indentDTO.getPriority());
        if (indentDTO.getRequiredByDate() != null) indent.setRequiredByDate(indentDTO.getRequiredByDate());
        if (indentDTO.getPurposeOfIndent() != null) indent.setPurposeOfIndent(indentDTO.getPurposeOfIndent());
        if (indentDTO.getWorkDescription() != null) indent.setWorkDescription(indentDTO.getWorkDescription());
        if (indentDTO.getJustification() != null) indent.setJustification(indentDTO.getJustification());
        if (indentDTO.getDeliveryInstructions() != null) indent.setDeliveryInstructions(indentDTO.getDeliveryInstructions());
        if (indentDTO.getQualityRequirements() != null) indent.setQualityRequirements(indentDTO.getQualityRequirements());
        if (indentDTO.getSpecialTerms() != null) indent.setSpecialTerms(indentDTO.getSpecialTerms());
        if (indentDTO.getIndentNotes() != null) indent.setIndentNotes(indentDTO.getIndentNotes());
        if (indentDTO.getIsUrgent() != null) indent.setIsUrgent(indentDTO.getIsUrgent());
        
        // Update timeline dates
        if (indentDTO.getExpectedRFQDate() != null) indent.setExpectedRFQDate(indentDTO.getExpectedRFQDate());
        if (indentDTO.getExpectedPODate() != null) indent.setExpectedPODate(indentDTO.getExpectedPODate());
        if (indentDTO.getExpectedDeliveryDate() != null) indent.setExpectedDeliveryDate(indentDTO.getExpectedDeliveryDate());
        
        // Update budget information if allowed
        if (indentDTO.getEstimatedBudget() != null) indent.setEstimatedBudget(indentDTO.getEstimatedBudget());
        if (indentDTO.getBudgetCode() != null) indent.setBudgetCode(indentDTO.getBudgetCode());
        
        indent.setLastStatusUpdate(LocalDateTime.now());
        indent = indentsRepository.save(indent);
        
        return mapEntityToDto(indent);
    }
    
    @Override
    public void deleteIndent(String indentId) {
        logger.info("Deleting indent: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        
        // Check if indent can be deleted
        if (!Arrays.asList("Draft", "Cancelled").contains(indent.getIndentStatus())) {
            throw new BusinessException("Indent cannot be deleted in current status: " + indent.getIndentStatus());
        }
        
        // Soft delete - set active flag to false
        indent.setActiveFlag(false);
        indentsRepository.save(indent);
        
        // Also soft delete all indent items
        List<IndentItems> items = indentItemsRepository.findByIndentRecCodeAndActiveFlagOrderByLineNumber(
                indentId, true);
        items.forEach(item -> item.setActiveFlag(false));
        indentItemsRepository.saveAll(items);
    }
    
    // === Indent Items Operations ===
    
    @Override
    public IndentItemsDTO addIndentItem(String indentId, CreateIndentItemRequest request) {
        logger.info("Adding item to indent: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        
        // Check if indent can be edited
        if (!canEditIndent(indentId)) {
            throw new BusinessException("Cannot add items to indent in current status: " + indent.getIndentStatus());
        }
        
        // Get next line number
        Integer nextLineNumber = indentItemsRepository.getNextLineNumber(indentId, true);
        
        // Create indent item
        IndentItems indentItem = createIndentItemEntity(indent, request, nextLineNumber);
        indentItem = indentItemsRepository.save(indentItem);
        
        // Update indent totals
        updateIndentItemCounts(indentId);
        recalculateIndentTotals(indentId);
        
        return mapItemEntityToDto(indentItem);
    }
    
    @Override
    public IndentItemsDTO updateIndentItem(String indentId, String itemId, IndentItemsDTO itemDTO) {
        logger.info("Updating indent item: {} in indent: {}", itemId, indentId);
        
        // Check if indent can be edited
        if (!canEditIndent(indentId)) {
            throw new BusinessException("Cannot edit items in current indent status");
        }
        
        IndentItems item = indentItemsRepository.findById(itemId)
                .filter(IndentItems::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("IndentItem", itemId));
        
        // Verify item belongs to the indent
        if (!item.getIndentId().equals(indentId)) {
            throw new ValidationException("Item does not belong to the specified indent");
        }
        
        // Update allowed fields
        if (itemDTO.getRequiredQuantity() != null) item.setRequiredQuantity(itemDTO.getRequiredQuantity());
        if (itemDTO.getUnit() != null) item.setUnit(itemDTO.getUnit());
        if (itemDTO.getAlternateUnit() != null) item.setAlternateUnit(itemDTO.getAlternateUnit());
        if (itemDTO.getAlternateQuantity() != null) item.setAlternateQuantity(itemDTO.getAlternateQuantity());
        if (itemDTO.getQualitySpecifications() != null) item.setQualitySpecifications(itemDTO.getQualitySpecifications());
        if (itemDTO.getEstimatedRate() != null) item.setEstimatedRate(itemDTO.getEstimatedRate());
        if (itemDTO.getEstimatedAmount() != null) item.setEstimatedAmount(itemDTO.getEstimatedAmount());
        if (itemDTO.getBrandPreference() != null) item.setBrandPreference(itemDTO.getBrandPreference());
        if (itemDTO.getGradePreference() != null) item.setGradePreference(itemDTO.getGradePreference());
        if (itemDTO.getRequiredByDate() != null) item.setRequiredByDate(itemDTO.getRequiredByDate());
        if (itemDTO.getIsUrgentItem() != null) item.setIsUrgentItem(itemDTO.getIsUrgentItem());
        if (itemDTO.getPurposeOfItem() != null) item.setPurposeOfItem(itemDTO.getPurposeOfItem());
        if (itemDTO.getConsumptionPlan() != null) item.setConsumptionPlan(itemDTO.getConsumptionPlan());
        if (itemDTO.getItemNotes() != null) item.setItemNotes(itemDTO.getItemNotes());
        
        // Update testing requirements
        if (itemDTO.getIsTestingRequired() != null) item.setIsTestingRequired(itemDTO.getIsTestingRequired());
        if (itemDTO.getTestingRequirements() != null) item.setTestingRequirements(itemDTO.getTestingRequirements());
        if (itemDTO.getIsSampleRequired() != null) item.setIsSampleRequired(itemDTO.getIsSampleRequired());
        if (itemDTO.getSampleQuantity() != null) item.setSampleQuantity(itemDTO.getSampleQuantity());
        
        // Update technical requirements
        if (itemDTO.getTechnicalDrawingRequired() != null) item.setTechnicalDrawingRequired(itemDTO.getTechnicalDrawingRequired());
        if (itemDTO.getTechnicalDrawingPath() != null) item.setTechnicalDrawingPath(itemDTO.getTechnicalDrawingPath());
        if (itemDTO.getIsExactSpecRequired() != null) item.setIsExactSpecRequired(itemDTO.getIsExactSpecRequired());
        
        // Update preferred vendor
        if (itemDTO.getPreferredVendorId() != null) {
            Vendors vendor = getVendorEntityById(itemDTO.getPreferredVendorId());
            item.setPreferredVendor(vendor);
        }
        
        item = indentItemsRepository.save(item);
        
        // Recalculate totals
        recalculateIndentTotals(indentId);
        
        return mapItemEntityToDto(item);
    }
    
    @Override
    public void removeIndentItem(String indentId, String itemId) {
        logger.info("Removing item: {} from indent: {}", itemId, indentId);
        
        // Check if indent can be edited
        if (!canEditIndent(indentId)) {
            throw new BusinessException("Cannot remove items from indent in current status");
        }
        
        IndentItems item = indentItemsRepository.findById(itemId)
                .filter(IndentItems::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("IndentItem", itemId));
        
        // Verify item belongs to the indent
        if (!item.getIndentId().equals(indentId)) {
            throw new ValidationException("Item does not belong to the specified indent");
        }
        
        // Soft delete
        item.setActiveFlag(false);
        indentItemsRepository.save(item);
        
        // Update indent totals
        updateIndentItemCounts(indentId);
        recalculateIndentTotals(indentId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentItemsDTO> getIndentItems(String indentId) {
        List<IndentItems> items = indentItemsRepository.findByIndentRecCodeAndActiveFlagOrderByLineNumber(
                indentId, true);
        return items.stream().map(this::mapItemEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public IndentItemsDTO getIndentItemById(String itemId) {
        IndentItems item = indentItemsRepository.findById(itemId)
                .filter(IndentItems::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("IndentItem", itemId));
        return mapItemEntityToDto(item);
    }
    
    // === Search and Filtering ===
    
    @Override
    @Transactional(readOnly = true)
    public Page<IndentsDTO> searchIndents(String searchTerm, Pageable pageable) {
        Page<Indents> indents = indentsRepository.searchIndents(searchTerm, true, pageable);
        return indents.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<IndentsDTO> getAllIndents(Pageable pageable) {
        Page<Indents> indents = indentsRepository.findByActiveFlagOrderByInsertDateDesc(true, pageable);
        return indents.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<IndentsDTO> getIndentsByProject(String projectNodeId, Pageable pageable) {
        Page<Indents> indents = indentsRepository.findByTreeNodeRecCodeAndActiveFlag(
                projectNodeId, true, pageable);
        return indents.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<IndentsDTO> getIndentsByRequestor(String requestorId, Pageable pageable) {
        Page<Indents> indents = indentsRepository.findByRequestedByRecCodeAndActiveFlagOrderByRequestedDateDesc(
                requestorId, true, pageable);
        return indents.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<IndentsDTO> getIndentsWithFilters(IndentSearchRequest searchRequest, Pageable pageable) {
        Page<Indents> indents = indentsRepository.findIndentsWithFilters(
                searchRequest.getTreeNodeId(),
                searchRequest.getIndentStatus(),
                searchRequest.getApprovalStatus(),
                searchRequest.getProcurementStatus(),
                searchRequest.getPriority(),
                searchRequest.getIsUrgent(),
                searchRequest.getRequestedById(),
                searchRequest.getStartDate(),
                searchRequest.getEndDate(),
                true,
                pageable);
        return indents.map(this::mapEntityToDto);
    }
    
    // === Status-based queries ===
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsByStatus(String indentStatus) {
        List<Indents> indents = indentsRepository.findByIndentStatusAndActiveFlag(indentStatus, true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsByApprovalStatus(String approvalStatus) {
        List<Indents> indents = indentsRepository.findByApprovalStatusAndActiveFlag(approvalStatus, true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsByProcurementStatus(String procurementStatus) {
        List<Indents> indents = indentsRepository.findByProcurementStatusAndActiveFlag(procurementStatus, true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getPendingIndents() {
        List<Indents> indents = indentsRepository.findByApprovalStatusAndActiveFlag("Pending", true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getApprovedIndents() {
        List<Indents> indents = indentsRepository.findByApprovalStatusAndActiveFlag("Approved", true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getUrgentIndents() {
        List<Indents> indents = indentsRepository.findByIsUrgentAndActiveFlagOrderByRequiredByDate(true, true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getOverdueIndents() {
        LocalDate today = LocalDate.now();
        List<String> excludeStatuses = Arrays.asList("Completed", "Cancelled");
        List<Indents> indents = indentsRepository.findByRequiredByDateBeforeAndActiveFlagAndIndentStatusNotIn(
                today, true, excludeStatuses);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    // === Location and Project queries ===
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsByLocation(String locationId) {
        List<Indents> indents = indentsRepository.findByLocationRecCodeAndActiveFlag(locationId, true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsByBudgetCode(String budgetCode) {
        List<Indents> indents = indentsRepository.findByBudgetCodeAndActiveFlag(budgetCode, true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    // === Date-based queries ===
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Indents> indents = indentsRepository.findByRequestedDateBetweenAndActiveFlag(startDate, endDate, true);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsDueByDate(LocalDate date) {
        List<String> excludeStatuses = Arrays.asList("Completed", "Cancelled");
        List<Indents> indents = indentsRepository.findByRequiredByDateBeforeAndActiveFlagAndIndentStatusNotIn(
                date, true, excludeStatuses);
        return indents.stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getRecentIndents(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<Indents> indents = indentsRepository.findByActiveFlagOrderByInsertDateDesc(true, pageable);
        return indents.getContent().stream().map(this::mapEntityToDto).collect(Collectors.toList());
    }
    
    // === Approval Operations ===
    
    @Override
    public IndentsDTO approveIndent(String indentId, String approvalNotes) {
        logger.info("Approving indent: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        
        if (!canApproveIndent(indentId)) {
            throw new BusinessException("Indent cannot be approved in current status: " + indent.getApprovalStatus());
        }
        
        indent.setApprovalStatus("Approved");
        indent.setApprovedBy(getUserEntityById(getCurrentUserId()));
        indent.setApprovedDate(LocalDateTime.now());
        indent.setIndentStatus("Processing");
        indent.setLastStatusUpdate(LocalDateTime.now());
        
        // If there are approval notes, add them to indent notes
        if (approvalNotes != null && !approvalNotes.trim().isEmpty()) {
            String currentNotes = indent.getIndentNotes() != null ? indent.getIndentNotes() : "";
            indent.setIndentNotes(currentNotes + "\nApproval Notes: " + approvalNotes);
        }
        
        indent = indentsRepository.save(indent);
        
        return mapEntityToDto(indent);
    }
    
    @Override
    public IndentsDTO rejectIndent(String indentId, String rejectionReason) {
        logger.info("Rejecting indent: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        
        if (!Arrays.asList("Pending", "InProgress").contains(indent.getApprovalStatus())) {
            throw new BusinessException("Indent cannot be rejected in current status: " + indent.getApprovalStatus());
        }
        
        indent.setApprovalStatus("Rejected");
        indent.setRejectionReason(rejectionReason);
        indent.setIndentStatus("Rejected");
        indent.setLastStatusUpdate(LocalDateTime.now());
        
        indent = indentsRepository.save(indent);
        
        return mapEntityToDto(indent);
    }
    
    @Override
    public IndentsDTO submitForApproval(String indentId) {
        logger.info("Submitting indent for approval: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        
        if (!indent.getIndentStatus().equals("Draft")) {
            throw new BusinessException("Only draft indents can be submitted for approval");
        }
        
        indent.setIndentStatus("Submitted");
        indent.setApprovalStatus("Pending");
        indent.setLastStatusUpdate(LocalDateTime.now());
        
        indent = indentsRepository.save(indent);
        
        return mapEntityToDto(indent);
    }
    
    @Override
    public IndentsDTO cancelIndent(String indentId, String cancellationReason) {
        logger.info("Cancelling indent: {}", indentId);
        
        Indents indent = getIndentEntityById(indentId);
        
        if (!canCancelIndent(indentId)) {
            throw new BusinessException("Indent cannot be cancelled in current status: " + indent.getIndentStatus());
        }
        
        indent.setIndentStatus("Cancelled");
        indent.setRejectionReason(cancellationReason);
        indent.setLastStatusUpdate(LocalDateTime.now());
        
        indent = indentsRepository.save(indent);
        
        return mapEntityToDto(indent);
    }
    
    // === Procurement Operations ===
    
    @Override
    public IndentsDTO updateProcurementStatus(String indentId, String procurementStatus) {
        Indents indent = getIndentEntityById(indentId);
        indent.setProcurementStatus(procurementStatus);
        indent.setLastStatusUpdate(LocalDateTime.now());
        
        indent = indentsRepository.save(indent);
        return mapEntityToDto(indent);
    }
    
    @Override
    public IndentsDTO markIndentProcessed(String indentId) {
        return updateProcurementStatus(indentId, "FullyProcessed");
    }
    
    @Override
    public IndentsDTO reopenIndent(String indentId) {
        Indents indent = getIndentEntityById(indentId);
        indent.setIndentStatus("Processing");
        indent.setProcurementStatus("Open");
        indent.setLastStatusUpdate(LocalDateTime.now());
        
        indent = indentsRepository.save(indent);
        return mapEntityToDto(indent);
    }
    
    // === Budget Operations ===
    
    @Override
    public IndentsDTO approveBudget(String indentId, String budgetApprovalNotes) {
        Indents indent = getIndentEntityById(indentId);
        indent.setIsBudgetApproved(true);
        indent.setBudgetApprovedBy(getUserEntityById(getCurrentUserId()));
        indent.setBudgetApprovedDate(LocalDateTime.now());
        
        if (budgetApprovalNotes != null && !budgetApprovalNotes.trim().isEmpty()) {
            String currentNotes = indent.getIndentNotes() != null ? indent.getIndentNotes() : "";
            indent.setIndentNotes(currentNotes + "\nBudget Approval Notes: " + budgetApprovalNotes);
        }
        
        indent = indentsRepository.save(indent);
        return mapEntityToDto(indent);
    }
    
    @Override
    public IndentsDTO updateBudgetInformation(String indentId, BigDecimal estimatedBudget, String budgetCode) {
        Indents indent = getIndentEntityById(indentId);
        if (estimatedBudget != null) indent.setEstimatedBudget(estimatedBudget);
        if (budgetCode != null) indent.setBudgetCode(budgetCode);
        
        indent = indentsRepository.save(indent);
        return mapEntityToDto(indent);
    }
    
    // === Item-specific operations ===
    
    @Override
    public IndentItemsDTO approveIndentItem(String itemId, BigDecimal approvedQuantity, String approvalNotes) {
        IndentItems item = indentItemsRepository.findById(itemId)
                .filter(IndentItems::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("IndentItem", itemId));
        
        item.setIsApproved(true);
        item.setApprovedQuantity(approvedQuantity != null ? approvedQuantity : item.getRequiredQuantity());
        item.setApprovalNotes(approvalNotes);
        
        item = indentItemsRepository.save(item);
        return mapItemEntityToDto(item);
    }
    
    @Override
    public IndentItemsDTO updateItemProcessingStatus(String itemId, String processingStatus) {
        IndentItems item = indentItemsRepository.findById(itemId)
                .filter(IndentItems::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("IndentItem", itemId));
        
        item.setProcessingStatus(processingStatus);
        item = indentItemsRepository.save(item);
        
        // Update indent item counts
        updateIndentItemCounts(item.getIndentId());
        
        return mapItemEntityToDto(item);
    }
    
    @Override
    public IndentItemsDTO updateItemQuantities(String itemId, BigDecimal quantityOrdered, 
                                             BigDecimal quantityReceived, BigDecimal quantityPending) {
        IndentItems item = indentItemsRepository.findById(itemId)
                .filter(IndentItems::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("IndentItem", itemId));
        
        if (quantityOrdered != null) item.setQuantityOrdered(quantityOrdered);
        if (quantityReceived != null) item.setQuantityReceived(quantityReceived);
        if (quantityPending != null) item.setQuantityPending(quantityPending);
        
        item = indentItemsRepository.save(item);
        return mapItemEntityToDto(item);
    }
    
    // === Bulk Operations ===
    
    @Override
    public void bulkApproveItems(String indentId, List<String> itemIds, String approvalNotes) {
        for (String itemId : itemIds) {
            approveIndentItem(itemId, null, approvalNotes);
        }
    }
    
    @Override
    public void bulkUpdateItemStatus(String indentId, List<String> itemIds, String processingStatus) {
        for (String itemId : itemIds) {
            updateItemProcessingStatus(itemId, processingStatus);
        }
    }
    
    @Override
    public void bulkAssignVendor(List<String> itemIds, String vendorId) {
        Vendors vendor = getVendorEntityById(vendorId);
        
        for (String itemId : itemIds) {
            IndentItems item = indentItemsRepository.findById(itemId)
                    .filter(IndentItems::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("IndentItem", itemId));
            
            item.setPreferredVendor(vendor);
            indentItemsRepository.save(item);
        }
    }
    
    // === Validation ===
    
    @Override
    @Transactional(readOnly = true)
    public boolean isIndentNumberUnique(String indentNumber) {
        return !indentsRepository.existsByIndentNumberAndActiveFlag(indentNumber, true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canEditIndent(String indentId) {
        Indents indent = getIndentEntityById(indentId);
        return Arrays.asList("Draft", "Rejected").contains(indent.getIndentStatus());
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canApproveIndent(String indentId) {
        Indents indent = getIndentEntityById(indentId);
        return indent.getRequiresApproval() && 
               Arrays.asList("Pending", "InProgress").contains(indent.getApprovalStatus()) &&
               indent.getIndentStatus().equals("Submitted");
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canCancelIndent(String indentId) {
        Indents indent = getIndentEntityById(indentId);
        return !Arrays.asList("Completed", "Cancelled").contains(indent.getIndentStatus());
    }
    
    @Override
    @Transactional(readOnly = true)
    public String generateIndentNumber() {
        Integer nextSequence = indentsRepository.getNextIndentSequence();
        LocalDate currentDate = LocalDate.now();
        String year = String.valueOf(currentDate.getYear()).substring(2); // Last 2 digits of year
        String month = String.format("%02d", currentDate.getMonthValue());
        String sequence = String.format("%04d", nextSequence);
        
        return "IN" + year + month + sequence; // Format: INYYMMXXXX
    }
    
    // === Statistics and Analytics ===
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getIndentStatistics(String projectNodeId) {
        Map<String, Object> statistics = new HashMap<>();
        
        Long totalIndents = indentsRepository.countByTreeNodeAndActiveFlag(projectNodeId, true);
        List<Object[]> statusStats = indentsRepository.getIndentStatusStatistics(projectNodeId, true);
        
        statistics.put("totalIndents", totalIndents);
        statistics.put("statusStatistics", statusStats);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getApprovalStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> approvalStats = indentsRepository.getApprovalStatusStatistics(true);
        statistics.put("approvalStatistics", approvalStats);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getProcurementStatistics() {
        // Implementation would depend on specific business requirements
        return new HashMap<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardMetrics(String userId) {
        Map<String, Object> metrics = new HashMap<>();
        
        Long pendingIndents = indentsRepository.countPendingIndentsByUser(userId);
        Long pendingApprovals = indentsRepository.countPendingApprovals();
        Long overdueUrgent = indentsRepository.countOverdueUrgentIndents(LocalDate.now());
        
        metrics.put("pendingIndents", pendingIndents);
        metrics.put("pendingApprovals", pendingApprovals);
        metrics.put("overdueUrgentIndents", overdueUrgent);
        
        return metrics;
    }
    
    // === Placeholder implementations for remaining methods ===
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsForReport(IndentReportRequest reportRequest) {
        // Implementation would use filters similar to getIndentsWithFilters
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getIndentSummaryReport(String projectNodeId, LocalDate startDate, LocalDate endDate) {
        return new HashMap<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getVendorPerformanceReport(String vendorId, LocalDate startDate, LocalDate endDate) {
        return new HashMap<>();
    }
    
    @Override
    public IndentsDTO moveToNextApprovalStep(String indentId) {
        Indents indent = getIndentEntityById(indentId);
        indent.setCurrentApprovalStep(indent.getCurrentApprovalStep() + 1);
        indent = indentsRepository.save(indent);
        return mapEntityToDto(indent);
    }
    
    @Override
    public IndentsDTO assignApprovalWorkflow(String indentId, String workflowId) {
        Indents indent = getIndentEntityById(indentId);
        ApprovalWorkflows workflow = getApprovalWorkflowEntityById(workflowId);
        indent.setApprovalWorkflow(workflow);
        indent = indentsRepository.save(indent);
        return mapEntityToDto(indent);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getIndentsPendingApprovalForUser(String userId) {
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Object> exportIndents(List<String> indentIds, String exportFormat) {
        return new HashMap<>();
    }
    
    @Override
    public Map<String, Object> exportIndentItems(String indentId, String exportFormat) {
        return new HashMap<>();
    }
    
    @Override
    public void sendIndentNotification(String indentId, String notificationType, List<String> recipientIds) {
        // Implementation would use notification service
    }
    
    @Override
    public void sendApprovalReminder(String indentId) {
        // Implementation would send reminder notifications
    }
    
    @Override
    public void sendUrgentIndentAlert(String indentId) {
        // Implementation would send urgent alerts
    }
    
    @Override
    public void recalculateIndentTotals(String indentId) {
        List<IndentItems> items = indentItemsRepository.findByIndentRecCodeAndActiveFlagOrderByLineNumber(
                indentId, true);
        
        BigDecimal totalEstimatedAmount = items.stream()
                .filter(item -> item.getEstimatedAmount() != null)
                .map(IndentItems::getEstimatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Indents indent = getIndentEntityById(indentId);
        indent.setEstimatedBudget(totalEstimatedAmount);
        indentsRepository.save(indent);
    }
    
    @Override
    public void updateIndentItemCounts(String indentId) {
        Long totalCount = indentItemsRepository.countByIndentId(indentId, true);
        Long processedCount = indentItemsRepository.countByIndentIdAndProcessingStatus(
                indentId, "Closed", true);
        
        Indents indent = getIndentEntityById(indentId);
        indent.setTotalItemsCount(totalCount.intValue());
        indent.setProcessedItemsCount(processedCount.intValue());
        indentsRepository.save(indent);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IndentsDTO> getDuplicateIndents(String indentId) {
        return new ArrayList<>();
    }
    
    @Override
    public IndentsDTO cloneIndent(String indentId, String newIndentTitle) {
        // Implementation would clone an existing indent
        return null;
    }
    
    // === Helper methods for entity retrieval and validation ===
    
    private Indents getIndentEntityById(String indentId) {
        return indentsRepository.findById(indentId)
                .filter(Indents::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Indent", indentId));
    }
    
    private TreeNodes getTreeNodeEntityById(String projectNodeId) {
        return projectNodesRepository.findById(projectNodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", projectNodeId));
    }
    
    private Locations getLocationEntityById(String locationId) {
        return locationsRepository.findById(locationId)
                .filter(Locations::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Location", locationId));
    }
    
    private User getUserEntityById(String userId) {
        return userRepository.findById(userId)
                .filter(User::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
    
    private ItemsMaster getItemMasterEntityById(String itemId) {
        return itemsMasterRepository.findById(itemId)
                .filter(ItemsMaster::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("ItemsMaster", itemId));
    }
    
    private Vendors getVendorEntityById(String vendorId) {
        return vendorsRepository.findById(vendorId)
                .filter(Vendors::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", vendorId));
    }
    
    private ApprovalWorkflows getApprovalWorkflowEntityById(String workflowId) {
        return approvalWorkflowsRepository.findById(workflowId)
                .filter(ApprovalWorkflows::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("ApprovalWorkflow", workflowId));
    }
    
    private void validateIndentForCreation(CreateIndentRequest request) {
        // Validate project node exists
        if (!projectNodesRepository.existsById(request.getTreeNodeId())) {
            throw new ResourceNotFoundException("TreeNode", request.getTreeNodeId());
        }
        
        // Validate location if provided
        if (request.getLocationId() != null && !locationsRepository.existsById(request.getLocationId())) {
            throw new ResourceNotFoundException("Location", request.getLocationId());
        }
        
        // Validate requested by user
        if (!userRepository.existsById(request.getRequestedById())) {
            throw new ResourceNotFoundException("User", request.getRequestedById());
        }
        
        // Validate approval workflow if provided
        if (request.getApprovalWorkflowId() != null && 
            !approvalWorkflowsRepository.existsById(request.getApprovalWorkflowId())) {
            throw new ResourceNotFoundException("ApprovalWorkflow", request.getApprovalWorkflowId());
        }
        
        // Validate date constraints
        if (request.getRequiredByDate() != null && 
            request.getRequestedDate() != null &&
            request.getRequiredByDate().isBefore(request.getRequestedDate())) {
            throw new ValidationException("Required by date cannot be before requested date");
        }
        
        // Validate indent items
        for (CreateIndentItemRequest itemRequest : request.getIndentItems()) {
            validateIndentItemForCreation(itemRequest);
        }
    }
    
    private void validateIndentItemForCreation(CreateIndentItemRequest request) {
        // Validate item master if provided
        if (request.getItemMasterId() != null && 
            !itemsMasterRepository.existsById(request.getItemMasterId())) {
            throw new ResourceNotFoundException("ItemsMaster", request.getItemMasterId());
        }
        
        // Validate preferred vendor if provided
        if (request.getPreferredVendorId() != null && 
            !vendorsRepository.existsById(request.getPreferredVendorId())) {
            throw new ResourceNotFoundException("Vendor", request.getPreferredVendorId());
        }
        
        // Validate quantity constraints
        if (request.getEstimatedAmount() != null && request.getEstimatedRate() != null &&
            request.getRequiredQuantity() != null) {
            BigDecimal calculatedAmount = request.getEstimatedRate().multiply(request.getRequiredQuantity());
            if (calculatedAmount.compareTo(request.getEstimatedAmount()) != 0) {
                logger.warn("Estimated amount doesn't match rate * quantity calculation");
            }
        }
    }
    
    private IndentItems createIndentItemEntity(Indents indent, CreateIndentItemRequest request, Integer lineNumber) {
        IndentItems item = new IndentItems();
        
        item.setIndent(indent);
        item.setLineNumber(lineNumber);
        
        // Set item information
        if (request.getItemMasterId() != null) {
            ItemsMaster itemMaster = getItemMasterEntityById(request.getItemMasterId());
            item.setItemMaster(itemMaster);
        } else {
            item.setCustomItemName(request.getCustomItemName());
            item.setCustomItemDescription(request.getCustomItemDescription());
        }
        
        item.setItemSpecifications(request.getItemSpecifications());
        
        // Set quantity and units
        item.setRequiredQuantity(request.getRequiredQuantity());
        item.setUnit(request.getUnit());
        item.setAlternateUnit(request.getAlternateUnit());
        item.setAlternateQuantity(request.getAlternateQuantity());
        
        // Set quality and testing requirements
        item.setQualitySpecifications(request.getQualitySpecifications());
        item.setIsTestingRequired(request.getIsTestingRequired() != null ? request.getIsTestingRequired() : false);
        item.setTestingRequirements(request.getTestingRequirements());
        item.setIsSampleRequired(request.getIsSampleRequired() != null ? request.getIsSampleRequired() : false);
        item.setSampleQuantity(request.getSampleQuantity());
        
        // Set vendor and estimates
        if (request.getPreferredVendorId() != null) {
            Vendors vendor = getVendorEntityById(request.getPreferredVendorId());
            item.setPreferredVendor(vendor);
        }
        item.setEstimatedRate(request.getEstimatedRate());
        item.setEstimatedAmount(request.getEstimatedAmount());
        
        // Set technical requirements
        item.setTechnicalDrawingRequired(request.getTechnicalDrawingRequired() != null ? 
                request.getTechnicalDrawingRequired() : false);
        item.setTechnicalDrawingPath(request.getTechnicalDrawingPath());
        item.setBrandPreference(request.getBrandPreference());
        item.setGradePreference(request.getGradePreference());
        item.setIsExactSpecRequired(request.getIsExactSpecRequired() != null ? 
                request.getIsExactSpecRequired() : false);
        
        // Set timeline
        item.setRequiredByDate(request.getRequiredByDate());
        item.setIsUrgentItem(request.getIsUrgentItem() != null ? request.getIsUrgentItem() : false);
        
        // Set purpose and metadata
        item.setPurposeOfItem(request.getPurposeOfItem());
        item.setConsumptionPlan(request.getConsumptionPlan());
        item.setItemNotes(request.getItemNotes());
        
        // Set initial status
        item.setProcessingStatus("Pending");
        item.setIsApproved(false);
        item.setQuantityOrdered(BigDecimal.ZERO);
        item.setQuantityReceived(BigDecimal.ZERO);
        item.setQuantityPending(BigDecimal.ZERO);
        
        return item;
    }
    
    private IndentsDTO mapEntityToDto(Indents entity) {
        IndentsDTO dto = new IndentsDTO();
        
        dto.setRecCode(entity.getRecCode());
        dto.setIndentNumber(entity.getIndentNumber());
        
        // Project and Location
        dto.setTreeNodeId(entity.getTreeNode().getRecCode());
        dto.setTreeNodeName(entity.getTreeNode().getNodeName());
        dto.setLocationId(entity.getLocation() != null ? entity.getLocation().getRecCode() : null);
        dto.setLocationName(entity.getLocation() != null ? entity.getLocation().getLocationName() : null);
        
        // Basic details
        dto.setIndentTitle(entity.getIndentTitle());
        dto.setIndentDescription(entity.getIndentDescription());
        dto.setIndentType(entity.getIndentType());
        dto.setPriority(entity.getPriority());
        
        // Requestor information
        dto.setRequestedById(entity.getRequestedBy().getRecCode());
        dto.setRequestedByName(entity.getRequestedBy().getFullName());
        dto.setRequestorDepartment(entity.getRequestorDepartment());
        dto.setRequestedDate(entity.getRequestedDate());
        dto.setRequiredByDate(entity.getRequiredByDate());
        
        // Purpose and justification
        dto.setPurposeOfIndent(entity.getPurposeOfIndent());
        dto.setWorkDescription(entity.getWorkDescription());
        dto.setJustification(entity.getJustification());
        
        // Budget information
        dto.setEstimatedBudget(entity.getEstimatedBudget());
        dto.setBudgetCode(entity.getBudgetCode());
        dto.setIsBudgetApproved(entity.getIsBudgetApproved());
        dto.setBudgetApprovedById(entity.getBudgetApprovedBy() != null ? 
                entity.getBudgetApprovedBy().getRecCode() : null);
        dto.setBudgetApprovedByName(entity.getBudgetApprovedBy() != null ? 
                entity.getBudgetApprovedBy().getFullName() : null);
        dto.setBudgetApprovedDate(entity.getBudgetApprovedDate());
        
        // Approval workflow
        dto.setRequiresApproval(entity.getRequiresApproval());
        dto.setApprovalWorkflowId(entity.getApprovalWorkflow() != null ? 
                entity.getApprovalWorkflow().getRecCode() : null);
        dto.setApprovalWorkflowName(entity.getApprovalWorkflow() != null ? 
                entity.getApprovalWorkflow().getWorkflowName() : null);
        dto.setCurrentApprovalStep(entity.getCurrentApprovalStep());
        dto.setApprovalStatus(entity.getApprovalStatus());
        dto.setApprovedById(entity.getApprovedBy() != null ? entity.getApprovedBy().getRecCode() : null);
        dto.setApprovedByName(entity.getApprovedBy() != null ? entity.getApprovedBy().getFullName() : null);
        dto.setApprovedDate(entity.getApprovedDate());
        dto.setRejectionReason(entity.getRejectionReason());
        
        // Procurement status
        dto.setProcurementStatus(entity.getProcurementStatus());
        dto.setTotalItemsCount(entity.getTotalItemsCount());
        dto.setProcessedItemsCount(entity.getProcessedItemsCount());
        
        // Special instructions
        dto.setDeliveryInstructions(entity.getDeliveryInstructions());
        dto.setQualityRequirements(entity.getQualityRequirements());
        dto.setSpecialTerms(entity.getSpecialTerms());
        
        // Timeline
        dto.setExpectedRFQDate(entity.getExpectedRFQDate());
        dto.setExpectedPODate(entity.getExpectedPODate());
        dto.setExpectedDeliveryDate(entity.getExpectedDeliveryDate());
        
        // Status and tracking
        dto.setIndentStatus(entity.getIndentStatus());
        dto.setIsUrgent(entity.getIsUrgent());
        dto.setIndentNotes(entity.getIndentNotes());
        dto.setAttachmentCount(entity.getAttachmentCount());
        dto.setLastStatusUpdate(entity.getLastStatusUpdate());
        
        // Audit fields
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Computed fields
        dto.setPendingItemsCount(entity.getTotalItemsCount() - entity.getProcessedItemsCount());
        dto.setCanEdit(canEditIndent(entity.getRecCode()));
        dto.setCanApprove(canApproveIndent(entity.getRecCode()));
        dto.setCanCancel(canCancelIndent(entity.getRecCode()));
        
        return dto;
    }
    
    private IndentItemsDTO mapItemEntityToDto(IndentItems entity) {
        IndentItemsDTO dto = new IndentItemsDTO();
        
        dto.setRecCode(entity.getRecCode());
        dto.setIndentId(entity.getIndent().getRecCode());
        dto.setLineNumber(entity.getLineNumber());
        
        // Item information
        dto.setItemMasterId(entity.getItemMaster() != null ? entity.getItemMaster().getRecCode() : null);
        dto.setItemName(entity.getItemName());
        dto.setItemCode(entity.getItemMaster() != null ? entity.getItemMaster().getItemCode() : null);
        dto.setItemDescription(entity.getItemDescription());
        dto.setCustomItemName(entity.getCustomItemName());
        dto.setCustomItemDescription(entity.getCustomItemDescription());
        dto.setItemSpecifications(entity.getItemSpecifications());
        
        // Quantity and units
        dto.setRequiredQuantity(entity.getRequiredQuantity());
        dto.setUnit(entity.getUnit());
        dto.setAlternateUnit(entity.getAlternateUnit());
        dto.setAlternateQuantity(entity.getAlternateQuantity());
        
        // Quality and testing
        dto.setQualitySpecifications(entity.getQualitySpecifications());
        dto.setIsTestingRequired(entity.getIsTestingRequired());
        dto.setTestingRequirements(entity.getTestingRequirements());
        dto.setIsSampleRequired(entity.getIsSampleRequired());
        dto.setSampleQuantity(entity.getSampleQuantity());
        
        // Vendor and estimates
        dto.setPreferredVendorId(entity.getPreferredVendor() != null ? 
                entity.getPreferredVendor().getRecCode() : null);
        dto.setPreferredVendorName(entity.getPreferredVendor() != null ? 
                entity.getPreferredVendor().getCompanyName() : null);
        dto.setEstimatedRate(entity.getEstimatedRate());
        dto.setEstimatedAmount(entity.getEstimatedAmount());
        
        // Technical requirements
        dto.setTechnicalDrawingRequired(entity.getTechnicalDrawingRequired());
        dto.setTechnicalDrawingPath(entity.getTechnicalDrawingPath());
        dto.setBrandPreference(entity.getBrandPreference());
        dto.setGradePreference(entity.getGradePreference());
        dto.setIsExactSpecRequired(entity.getIsExactSpecRequired());
        
        // Timeline
        dto.setRequiredByDate(entity.getRequiredByDate());
        dto.setIsUrgentItem(entity.getIsUrgentItem());
        
        // Procurement tracking
        dto.setProcessingStatus(entity.getProcessingStatus());
        dto.setQuantityOrdered(entity.getQuantityOrdered());
        dto.setQuantityReceived(entity.getQuantityReceived());
        dto.setQuantityPending(entity.getQuantityPending());
        
        // Approval
        dto.setIsApproved(entity.getIsApproved());
        dto.setApprovedQuantity(entity.getApprovedQuantity());
        dto.setApprovalNotes(entity.getApprovalNotes());
        
        // Purpose and metadata
        dto.setPurposeOfItem(entity.getPurposeOfItem());
        dto.setConsumptionPlan(entity.getConsumptionPlan());
        dto.setItemNotes(entity.getItemNotes());
        
        // Convert JSON metadata if needed
        if (entity.getLineItemMetadata() != null) {
            try {
                dto.setLineItemMetadata(objectMapper.readValue(entity.getLineItemMetadata(), 
                        new TypeReference<Map<String, Object>>() {}));
            } catch (JsonProcessingException e) {
                logger.warn("Error parsing line item metadata JSON: {}", e.getMessage());
            }
        }
        
        // Audit fields
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Computed fields
        dto.setPendingQuantity(entity.getRequiredQuantity().subtract(entity.getQuantityReceived()));
        if (entity.getRequiredQuantity().compareTo(BigDecimal.ZERO) > 0) {
            dto.setReceivedPercentage(entity.getQuantityReceived()
                    .divide(entity.getRequiredQuantity(), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")));
        }
        dto.setIsFullyReceived(entity.getQuantityReceived().compareTo(entity.getRequiredQuantity()) >= 0);
        
        // Set item category information if item master exists
        if (entity.getItemMaster() != null && entity.getItemMaster().getItemCategory() != null) {
            dto.setItemCategory(entity.getItemMaster().getItemCategory().getRecCode());
            dto.setItemCategoryName(entity.getItemMaster().getItemCategory().getCategoryName());
        }
        
        return dto;
    }
}