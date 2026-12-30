package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.procurement.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface IndentsService {
    
    // CRUD Operations
    IndentsDTO createIndent(CreateIndentRequest request);
    IndentsDTO updateIndent(String indentId, IndentsDTO indentDTO);
    IndentsDTO getIndentById(String indentId);
    IndentsDTO getIndentByNumber(String indentNumber);
    void deleteIndent(String indentId);
    
    // Indent Items Operations
    IndentItemsDTO addIndentItem(String indentId, CreateIndentItemRequest request);
    IndentItemsDTO updateIndentItem(String indentId, String itemId, IndentItemsDTO itemDTO);
    void removeIndentItem(String indentId, String itemId);
    List<IndentItemsDTO> getIndentItems(String indentId);
    IndentItemsDTO getIndentItemById(String itemId);
    
    // Search and Filtering
    Page<IndentsDTO> searchIndents(String searchTerm, Pageable pageable);
    Page<IndentsDTO> getAllIndents(Pageable pageable);
    Page<IndentsDTO> getIndentsByProject(String projectNodeId, Pageable pageable);
    Page<IndentsDTO> getIndentsByRequestor(String requestorId, Pageable pageable);
    Page<IndentsDTO> getIndentsWithFilters(IndentSearchRequest searchRequest, Pageable pageable);
    
    // Status-based queries
    List<IndentsDTO> getIndentsByStatus(String indentStatus);
    List<IndentsDTO> getIndentsByApprovalStatus(String approvalStatus);
    List<IndentsDTO> getIndentsByProcurementStatus(String procurementStatus);
    List<IndentsDTO> getPendingIndents();
    List<IndentsDTO> getApprovedIndents();
    List<IndentsDTO> getUrgentIndents();
    List<IndentsDTO> getOverdueIndents();
    
    // Location and Project queries
    List<IndentsDTO> getIndentsByLocation(String locationId);
    List<IndentsDTO> getIndentsByBudgetCode(String budgetCode);
    
    // Date-based queries
    List<IndentsDTO> getIndentsByDateRange(LocalDate startDate, LocalDate endDate);
    List<IndentsDTO> getIndentsDueByDate(LocalDate date);
    List<IndentsDTO> getRecentIndents(int limit);
    
    // Approval Operations
    IndentsDTO approveIndent(String indentId, String approvalNotes);
    IndentsDTO rejectIndent(String indentId, String rejectionReason);
    IndentsDTO submitForApproval(String indentId);
    IndentsDTO cancelIndent(String indentId, String cancellationReason);
    
    // Procurement Operations
    IndentsDTO updateProcurementStatus(String indentId, String procurementStatus);
    IndentsDTO markIndentProcessed(String indentId);
    IndentsDTO reopenIndent(String indentId);
    
    // Budget Operations
    IndentsDTO approveBudget(String indentId, String budgetApprovalNotes);
    IndentsDTO updateBudgetInformation(String indentId, BigDecimal estimatedBudget, String budgetCode);
    
    // Item-specific operations
    IndentItemsDTO approveIndentItem(String itemId, BigDecimal approvedQuantity, String approvalNotes);
    IndentItemsDTO updateItemProcessingStatus(String itemId, String processingStatus);
    IndentItemsDTO updateItemQuantities(String itemId, BigDecimal quantityOrdered, 
                                       BigDecimal quantityReceived, BigDecimal quantityPending);
    
    // Bulk Operations
    void bulkApproveItems(String indentId, List<String> itemIds, String approvalNotes);
    void bulkUpdateItemStatus(String indentId, List<String> itemIds, String processingStatus);
    void bulkAssignVendor(List<String> itemIds, String vendorId);
    
    // Validation
    boolean isIndentNumberUnique(String indentNumber);
    boolean canEditIndent(String indentId);
    boolean canApproveIndent(String indentId);
    boolean canCancelIndent(String indentId);
    String generateIndentNumber();
    
    // Statistics and Analytics
    Map<String, Object> getIndentStatistics(String projectNodeId);
    Map<String, Object> getApprovalStatistics();
    Map<String, Object> getProcurementStatistics();
    Map<String, Object> getDashboardMetrics(String userId);
    
    // Reports
    List<IndentsDTO> getIndentsForReport(IndentReportRequest reportRequest);
    Map<String, Object> getIndentSummaryReport(String projectNodeId, LocalDate startDate, LocalDate endDate);
    Map<String, Object> getVendorPerformanceReport(String vendorId, LocalDate startDate, LocalDate endDate);
    
    // Workflow Operations
    IndentsDTO moveToNextApprovalStep(String indentId);
    IndentsDTO assignApprovalWorkflow(String indentId, String workflowId);
    List<IndentsDTO> getIndentsPendingApprovalForUser(String userId);
    
    // Export Operations
    Map<String, Object> exportIndents(List<String> indentIds, String exportFormat);
    Map<String, Object> exportIndentItems(String indentId, String exportFormat);
    
    // Notification Operations
    void sendIndentNotification(String indentId, String notificationType, List<String> recipientIds);
    void sendApprovalReminder(String indentId);
    void sendUrgentIndentAlert(String indentId);
    
    // Additional utility methods
    void recalculateIndentTotals(String indentId);
    void updateIndentItemCounts(String indentId);
    List<IndentsDTO> getDuplicateIndents(String indentId);
    IndentsDTO cloneIndent(String indentId, String newIndentTitle);
}