package com.heptanesia.gorealla.controller.procurement;

import com.heptanesia.gorealla.dto.procurement.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.procurement.RFQsService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for vendor portal operations
 * Vendors access RFQs using access tokens, no role-based authentication
 */
@RestController
@RequestMapping("/api/v1/rfqs/vendor-portal")
public class RFQVendorPortalController {
    
    private static final Logger logger = LoggerFactory.getLogger(RFQVendorPortalController.class);
    
    private final RFQsService rfqsService;
    private final ApiResponseBuilder responseBuilder;
    
    public RFQVendorPortalController(RFQsService rfqsService, 
                                    ApiResponseBuilder responseBuilder) {
        this.rfqsService = rfqsService;
        this.responseBuilder = responseBuilder;
    }
    
    /**
     * Validate vendor access token and get vendor-RFQ mapping details
     */
    @GetMapping("/access/{accessToken}")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> validateAccess(
            @PathVariable String accessToken,
            HttpServletRequest request) {
        
        logger.info("Validating vendor access token");
        
        try {
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            return ResponseEntity.ok(
                responseBuilder.success("Access validated successfully", vendorMapping)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Invalid access token: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (Exception e) {
            logger.error("Error validating access token: ", e);
            throw new ServerErrorException("Failed to validate access token");
        }
    }
    
    /**
     * Get RFQ details for vendor (full RFQ with items)
     */
    @GetMapping("/{accessToken}/rfq")
    public ResponseEntity<ApiResponse<RFQDTO>> getRFQDetails(
            @PathVariable String accessToken,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQ details for vendor access token");
        
        try {
            // Validate token and get vendor mapping
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            
            // Get full RFQ details
            RFQDTO rfq = rfqsService.getRFQById(vendorMapping.getRfqId());
            
            // Get RFQ items
            List<RFQItemDTO> items = rfqsService.getRFQItems(vendorMapping.getRfqId());
            rfq.setItems(items);
            
            return ResponseEntity.ok(
                responseBuilder.success("RFQ details retrieved successfully", rfq)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (Exception e) {
            logger.error("Error fetching RFQ details: ", e);
            throw new ServerErrorException("Failed to fetch RFQ details");
        }
    }
    
    /**
     * Get RFQ items for vendor
     */
    @GetMapping("/{accessToken}/items")
    public ResponseEntity<ApiResponse<List<RFQItemDTO>>> getRFQItems(
            @PathVariable String accessToken,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQ items for vendor");
        
        try {
            // Validate token and get vendor mapping
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            
            // Get RFQ items
            List<RFQItemDTO> items = rfqsService.getRFQItems(vendorMapping.getRfqId());
            
            return ResponseEntity.ok(
                responseBuilder.success("RFQ items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (Exception e) {
            logger.error("Error fetching RFQ items: ", e);
            throw new ServerErrorException("Failed to fetch RFQ items");
        }
    }
    
    /**
     * Submit quotation (vendor submits their quote)
     */
    @PostMapping("/{accessToken}/quotation/submit")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> submitQuotation(
            @PathVariable String accessToken,
            @RequestParam LocalDate validUntil,
            @RequestParam(required = false) String quotationNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Vendor submitting quotation");
        
        try {
            // Validate token and get vendor mapping
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            
            // Record quotation submission
            RFQVendorDTO updatedVendor = rfqsService.recordQuotationSubmission(
                vendorMapping.getRfqId(), 
                vendorMapping.getVendorId(), 
                validUntil
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Quotation submitted successfully", updatedVendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (BusinessException e) {
            logger.error("Cannot submit quotation: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error submitting quotation: ", e);
            throw new ServerErrorException("Failed to submit quotation");
        }
    }
    
    /**
     * Decline RFQ (vendor declines to quote)
     */
    @PostMapping("/{accessToken}/decline")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> declineRFQ(
            @PathVariable String accessToken,
            @RequestParam String declineReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Vendor declining RFQ");
        
        try {
            // Validate token and get vendor mapping
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            
            // Record vendor decline
            RFQVendorDTO updatedVendor = rfqsService.recordVendorDecline(
                vendorMapping.getRfqId(), 
                vendorMapping.getVendorId(), 
                declineReason
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("RFQ declined successfully", updatedVendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (Exception e) {
            logger.error("Error declining RFQ: ", e);
            throw new ServerErrorException("Failed to decline RFQ");
        }
    }
    
    /**
     * Get vendor's submission status for this RFQ
     */
    @GetMapping("/{accessToken}/status")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> getSubmissionStatus(
            @PathVariable String accessToken,
            HttpServletRequest request) {
        
        logger.info("Fetching vendor submission status");
        
        try {
            // Validate token and get vendor mapping with current status
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            
            return ResponseEntity.ok(
                responseBuilder.success("Submission status retrieved successfully", vendorMapping)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (Exception e) {
            logger.error("Error fetching submission status: ", e);
            throw new ServerErrorException("Failed to fetch submission status");
        }
    }
    
    /**
     * Update vendor response (general status update)
     */
    @PutMapping("/{accessToken}/response")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> updateResponse(
            @PathVariable String accessToken,
            @RequestParam String vendorStatus,
            @RequestParam(required = false) String responseNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Vendor updating response status");
        
        try {
            // Validate token and get vendor mapping
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            
            // Update vendor response
            RFQVendorDTO updatedVendor = rfqsService.recordVendorResponse(
                vendorMapping.getRfqId(), 
                vendorMapping.getVendorId(), 
                vendorStatus,
                responseNotes
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Response updated successfully", updatedVendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (Exception e) {
            logger.error("Error updating response: ", e);
            throw new ServerErrorException("Failed to update response");
        }
    }
    
    /**
     * Check if quotation can still be submitted (before due date, RFQ still open)
     */
    @GetMapping("/{accessToken}/can-submit")
    public ResponseEntity<ApiResponse<Boolean>> canSubmitQuotation(
            @PathVariable String accessToken,
            HttpServletRequest request) {
        
        logger.info("Checking if vendor can submit quotation");
        
        try {
            // Validate token and get vendor mapping
            RFQVendorDTO vendorMapping = rfqsService.validateVendorAccessToken(accessToken);
            
            // Get RFQ details
            RFQDTO rfq = rfqsService.getRFQById(vendorMapping.getRfqId());
            
            // Check if quotation can be submitted
            boolean canSubmit = !vendorMapping.getQuotationSubmitted() 
                && "Sent".equalsIgnoreCase(rfq.getRfqStatus())
                && (rfq.getQuotationDueDate() == null || !rfq.getQuotationDueDate().isBefore(LocalDate.now()));
            
            return ResponseEntity.ok(
                responseBuilder.success("Submission eligibility checked successfully", canSubmit)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw new BusinessException("Invalid or expired access token");
        } catch (Exception e) {
            logger.error("Error checking submission eligibility: ", e);
            throw new ServerErrorException("Failed to check submission eligibility");
        }
    }
}