package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.dto.sales.FollowUpActivityDTO;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.exception.ServerErrorException;
import com.heptanesia.gorealla.exception.ValidationException;
import com.heptanesia.gorealla.service.sales.FollowUpService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sales/followup")
public class FollowUpController {

    private static final Logger logger = LoggerFactory.getLogger(LeadMessagesController.class);

    private final FollowUpService followUpService;
    private final ApiResponseBuilder responseBuilder;

    public FollowUpController(FollowUpService followUpService, ApiResponseBuilder responseBuilder) {
        this.followUpService = followUpService;
        this.responseBuilder = responseBuilder;
    }

    @PostMapping("/followUpActivity")
    public ResponseEntity<ApiResponse<FollowUpActivityDTO>> followUpActivity(@Valid @RequestBody FollowUpActivityDTO followUpActivityDTO,
                                                                             HttpServletRequest request) {
        logger.info("Creating follow-up activity for lead: {}", followUpActivityDTO.getEventLeadId());

        try {
            FollowUpActivityDTO savedActivity = followUpService.createFollowUpActivity(followUpActivityDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    responseBuilder.success("Follow-up activity created successfully", savedActivity)
                            .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Lead not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating follow-up activity: ", e);
            throw new ServerErrorException("Failed to create follow-up activity");
        }
    }
}
