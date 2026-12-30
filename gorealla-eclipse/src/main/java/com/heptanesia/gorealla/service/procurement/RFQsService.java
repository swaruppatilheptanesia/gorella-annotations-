package com.heptanesia.gorealla.service.procurement;

import com.heptanesia.gorealla.dto.procurement.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface RFQsService {
    
    // CRUD Operations
    RFQDTO createRFQ(CreateRFQRequest request);
    RFQDTO updateRFQ(String rfqId, RFQDTO rfqDTO);
    RFQDTO getRFQById(String rfqId);
    RFQDTO getRFQByNumber(String rfqNumber);
    void deleteRFQ(String rfqId);
    
    // RFQ Items Operations
    RFQItemDTO addRFQItem(String rfqId, RFQItemDTO itemDTO);
    RFQItemDTO updateRFQItem(String rfqId, String itemId, RFQItemDTO itemDTO);
    void removeRFQItem(String rfqId, String itemId);
    List<RFQItemDTO> getRFQItems(String rfqId);
    RFQItemDTO getRFQItemById(String itemId);
    
    // RFQ Vendors Operations
    RFQVendorDTO addVendorToRFQ(String rfqId, String vendorId, String invitationMethod, String vendorNotes);
    RFQVendorDTO updateRFQVendor(String rfqId, String vendorId, RFQVendorDTO vendorDTO);
    void removeVendorFromRFQ(String rfqId, String vendorId);
    List<RFQVendorDTO> getRFQVendors(String rfqId);
    RFQVendorDTO getRFQVendorById(String rfqVendorId);
    
    // Search and Filtering
    Page<RFQDTO> searchRFQs(String searchTerm, Pageable pageable);
    Page<RFQDTO> getAllRFQs(Pageable pageable);
    Page<RFQDTO> getRFQsByProject(String projectNodeId, Pageable pageable);
    Page<RFQDTO> getRFQsBySourceIndent(String indentId, Pageable pageable);
    Page<RFQDTO> getRFQsWithFilters(RFQSearchRequest searchRequest, Pageable pageable);
    
    // Status-based queries
    List<RFQDTO> getRFQsByStatus(String rfqStatus);
    List<RFQDTO> getRFQsByApprovalStatus(String approvalStatus);
    List<RFQDTO> getRFQsByEvaluationStatus(String evaluationStatus);
    List<RFQDTO> getPendingRFQs();
    List<RFQDTO> getApprovedRFQs();
    List<RFQDTO> getOverdueRFQs();
    List<RFQDTO> getRFQsAwaitingVendorResponse();
    
    // Location and Project queries
    List<RFQDTO> getRFQsByLocation(String locationId);
    
    // Date-based queries
    List<RFQDTO> getRFQsByDateRange(LocalDate startDate, LocalDate endDate);
    List<RFQDTO> getRFQsDueByDate(LocalDate date);
    List<RFQDTO> getRecentRFQs(int limit);
    
    // Approval Operations
    RFQDTO approveRFQ(String rfqId, String approvalNotes);
    RFQDTO rejectRFQ(String rfqId, String rejectionReason);
    RFQDTO submitForApproval(String rfqId);
    RFQDTO cancelRFQ(String rfqId, String cancellationReason);
    
    // RFQ Workflow Operations
    RFQDTO sendRFQToVendors(String rfqId);
    RFQDTO closeRFQ(String rfqId);
    RFQDTO reopenRFQ(String rfqId);
    RFQDTO updateRFQStatus(String rfqId, String rfqStatus);
    
    // Vendor Response Operations
    RFQVendorDTO recordVendorResponse(String rfqId, String vendorId, String vendorStatus, String responseNotes);
    RFQVendorDTO recordQuotationSubmission(String rfqId, String vendorId, LocalDate validUntil);
    RFQVendorDTO recordVendorDecline(String rfqId, String vendorId, String declineReason);
    
    // Evaluation Operations
    RFQVendorDTO evaluateVendor(String rfqId, String vendorId, BigDecimal score, String evaluationNotes);
    RFQDTO startEvaluation(String rfqId);
    RFQDTO completeEvaluation(String rfqId);
    List<RFQVendorDTO> getVendorEvaluations(String rfqId);
    RFQVendorDTO selectVendor(String rfqId, String vendorId, String selectionReason);
    RFQVendorDTO rejectVendor(String rfqId, String vendorId, String rejectionReason);
    
    // Communication Operations
    void sendRFQInvitation(String rfqId, String vendorId);
    void sendRFQReminder(String rfqId, String vendorId);
    void sendBulkReminders(String rfqId);
    void recordCommunication(String rfqId, String vendorId, String communicationNotes);
    
    // Follow-up Operations
    void scheduleFollowUp(String rfqId, String vendorId, LocalDate followUpDate);
    List<RFQVendorDTO> getVendorsRequiringFollowUp(LocalDate date);
    List<RFQVendorDTO> getOverdueFollowUps();
    
    // Bulk Operations
    void bulkInviteVendors(String rfqId, List<String> vendorIds, String invitationMethod);
    void bulkEvaluateVendors(String rfqId, Map<String, BigDecimal> vendorScores);
    void bulkUpdateVendorStatus(String rfqId, List<String> vendorIds, String vendorStatus);
    
    // Validation
    boolean isRFQNumberUnique(String rfqNumber);
    boolean canEditRFQ(String rfqId);
    boolean canApproveRFQ(String rfqId);
    boolean canSendRFQ(String rfqId);
    boolean canCancelRFQ(String rfqId);
    String generateRFQNumber();
    
    // Statistics and Analytics
    Map<String, Object> getRFQStatistics(String projectNodeId);
    Map<String, Object> getVendorResponseStatistics(String rfqId);
    Map<String, Object> getEvaluationStatistics(String rfqId);
    Map<String, Object> getDashboardMetrics(String userId);
    
    // Reports
    List<RFQDTO> getRFQsForReport(RFQReportRequest reportRequest);
    Map<String, Object> getRFQSummaryReport(String projectNodeId, LocalDate startDate, LocalDate endDate);
    Map<String, Object> getVendorPerformanceReport(String vendorId, LocalDate startDate, LocalDate endDate);
    Map<String, Object> getRFQComparisonReport(String rfqId);
    
    // Workflow Operations
    RFQDTO moveToNextApprovalStep(String rfqId);
    RFQDTO assignApprovalWorkflow(String rfqId, String workflowId);
    List<RFQDTO> getRFQsPendingApprovalForUser(String userId);
    
    // Export Operations
    Map<String, Object> exportRFQs(List<String> rfqIds, String exportFormat);
    Map<String, Object> exportRFQItems(String rfqId, String exportFormat);
    Map<String, Object> exportVendorComparison(String rfqId, String exportFormat);
    
    // Notification Operations
    void sendRFQNotification(String rfqId, String notificationType, List<String> recipientIds);
    void sendApprovalReminder(String rfqId);
    void sendQuotationDueReminder(String rfqId);
    
    // Additional utility methods
    void recalculateRFQTotals(String rfqId);
    void updateVendorCounts(String rfqId);
    List<RFQDTO> getDuplicateRFQs(String rfqId);
    RFQDTO cloneRFQ(String rfqId, String newRFQTitle);
    
    // Vendor Portal Operations
    String generateVendorAccessToken(String rfqId, String vendorId);
    RFQVendorDTO validateVendorAccessToken(String accessToken);
    void revokeVendorAccess(String rfqId, String vendorId);
}