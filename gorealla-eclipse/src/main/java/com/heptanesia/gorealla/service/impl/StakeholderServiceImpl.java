package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.stakeholder.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.StakeholderService;
import com.heptanesia.gorealla.service.SMSService;
import com.heptanesia.gorealla.util.AppConstants;
import com.heptanesia.gorealla.util.OTPGenerator;
import com.heptanesia.gorealla.model.NodeAssignments.AssigneeType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class StakeholderServiceImpl implements StakeholderService {
    
    private static final Logger logger = LoggerFactory.getLogger(StakeholderServiceImpl.class);
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NodeAssignmentsRepository nodeAssignmentsRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private SMSService smsService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Value("${security.otp.expiry-minutes}")
    private int otpExpiryMinutes;
    
    @Value("${security.otp.cooldown-minutes}")
    private int otpCooldownSeconds;
    
    // ===== HIERARCHIAL RETRIVE OF STAKEHOLDER/USER =====
    public List<NodeAssignmentDTO> getAssignmentsWithInheritance(String nodeId) {
        logger.info("Getting assignments with inheritance for node: {}", nodeId);
        
        List<Object[]> results = nodeAssignmentsRepository.findAssignmentsWithInheritance(nodeId, true, true);
        
        return results.stream()
                .map(this::mapInheritedAssignmentFromNativeQuery)
                .collect(Collectors.toList());
    }

    private NodeAssignmentDTO mapInheritedAssignmentFromNativeQuery(Object[] row) {
        // Column mapping based on SELECT order in query
        int idx = 0;
        
        NodeAssignmentDTO dto = new NodeAssignmentDTO();
        
        // NodeAssignments fields
        dto.setRecCode((String) row[idx++]);                          // RecCode
        dto.setNodeId((String) row[idx++]);                           // NodeId
        
        String stakeholderId = (String) row[idx++];                   // StakeholderId
        dto.setStakeholderId(stakeholderId);
        
        dto.setAssignmentType((String) row[idx++]);                   // AssignmentType
        
        // Date fields
        java.sql.Date startDate = (java.sql.Date) row[idx++];        // StartDate
        dto.setStartDate(startDate != null ? startDate.toLocalDate() : null);
        
        java.sql.Date endDate = (java.sql.Date) row[idx++];          // EndDate
        dto.setEndDate(endDate != null ? endDate.toLocalDate() : null);
        
        dto.setContractAmount((BigDecimal) row[idx++]);               // ContractAmount
        dto.setNotes((String) row[idx++]);                            // Notes
        dto.setIsActive(convertBitToBoolean(row[idx++]));            // IsActive
        
        // Audit fields
        idx++; // Skip InsertUser
        java.sql.Timestamp insertDate = (java.sql.Timestamp) row[idx++];
        dto.setInsertDate(insertDate != null ? insertDate.toLocalDateTime() : null);
        idx++; // Skip DeviceId
        idx++; // Skip IpAddress
        dto.setActiveFlag(convertBitToBoolean(row[idx++]));          // ActiveFlag
        idx++; // Skip UpdateUser
        java.sql.Timestamp updateDate = (java.sql.Timestamp) row[idx++];
        dto.setUpdateDate(updateDate != null ? updateDate.toLocalDateTime() : null);
        
        // AssigneeType and UserId
        String assigneeType = (String) row[idx++];                    // AssigneeType
        dto.setAssigneeType(assigneeType);
        
        String userId = (String) row[idx++];                          // UserId
        dto.setUserId(userId);
        
        // TreeNodes fields
        dto.setNodeName((String) row[idx++]);                         // NodeName
        dto.setCompletionPercentage((BigDecimal) row[idx++]);         // CompletionPercentage
        
        // Stakeholder fields (will be null if USER assignment)
        String stakeholderCompanyName = (String) row[idx++];          // CompanyName
        String stakeholderContactName = (String) row[idx++];          // ContactPersonName
        String stakeholderEmail = (String) row[idx++];                // StakeholderEmail
        String stakeholderType = (String) row[idx++];                 // StakeholderType
        String stakeholderSpecialization = (String) row[idx++];       // Specialization
        
        // User fields (will be null if STAKEHOLDER assignment)
        String userFullName = (String) row[idx++];                    // UserFullName
        String userShortName = (String) row[idx++];                   // UserShortName
        String userEmail = (String) row[idx++];                       // UserEmail
        
        // isDirect flag
        dto.setIsDirect(convertBitToBoolean(row[idx]));              // isDirect
        
        // Set assignee details based on type
        if ("USER".equals(assigneeType)) {
            dto.setAssigneeId(userId);
            dto.setAssigneeName(userFullName);
            dto.setAssigneeDisplayName(userShortName);
            dto.setAssigneeEmail(userEmail);
            dto.setUserName(userFullName);
        } else if ("STAKEHOLDER".equals(assigneeType)) {
            dto.setAssigneeId(stakeholderId);
            dto.setAssigneeName(stakeholderCompanyName);
            dto.setAssigneeDisplayName(stakeholderContactName);
            dto.setAssigneeEmail(stakeholderEmail);
            dto.setStakeholderName(stakeholderCompanyName);
            dto.setStakeholderType(stakeholderType);
            dto.setAssigneeCompany(stakeholderCompanyName);
            dto.setAssigneeSpecialization(stakeholderSpecialization);
        }
        
        // Computed fields
        if (dto.getIsActive() != null && dto.getIsActive()) {
            dto.setIsCurrentlyActive(dto.getEndDate() == null || dto.getEndDate().isAfter(LocalDate.now()));
            
            if (dto.getEndDate() != null) {
                long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), dto.getEndDate());
                dto.setDaysRemaining(daysRemaining > 0 ? (int) daysRemaining : 0);
            }
        }
        
        return dto;
    }

    private Boolean convertBitToBoolean(Object value) {
        if (value == null) return null;
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof Number) return ((Number) value).intValue() == 1;
        if (value instanceof byte[]) return ((byte[]) value)[0] == 1;
        return false;
    }
    
    // ===== NEW AUTHENTICATION METHODS =====
    
    public Stakeholders authenticateStakeholder(String emailOrPhone, String password) {
        logger.info("Authenticating stakeholder: {}", emailOrPhone);
        
        Stakeholders stakeholder = findStakeholderByEmailOrPhone(emailOrPhone);
        
        if (!passwordEncoder.matches(password, stakeholder.getPassword())) {
            handleFailedLogin(stakeholder);
            throw new AuthenticationException("Invalid credentials");
        }
        
        // Reset login attempts on successful login
        stakeholder.resetLoginAttempts();
        stakeholder.setLastLoginDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
        
        return stakeholder;
    }
    
    public String generateStakeholderOTP(String emailOrPhone) {
        logger.info("Generating OTP for stakeholder: {}", emailOrPhone);
        
        Stakeholders stakeholder = findStakeholderByEmailOrPhone(emailOrPhone);
        
        // Check cooldown
        if (stakeholder.isOTPCooldownActive(otpCooldownSeconds)) {
            throw new ValidationException("Please wait before requesting another OTP");
        }
        
        // Generate and save OTP
        String otp = OTPGenerator.generateDefaultOTP();
        stakeholder.setOtp(otp);
        stakeholder.setOtpExpiry(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        stakeholdersRepository.save(stakeholder);
        
        // Send SMS if phone available
        if (stakeholder.getPhone() != null) {
            smsService.sendOTP(stakeholder.getPhone(), otp, "");
        }
        
        return otp; // For testing purposes
    }
    
    public Stakeholders verifyStakeholderOTP(String emailOrPhone, String otp) {
        logger.info("Verifying OTP for stakeholder: {}", emailOrPhone);
        
        Stakeholders stakeholder = findStakeholderByEmailOrPhone(emailOrPhone);
        
        if (stakeholder.getOtp() == null || stakeholder.getOtpExpiry() == null) {
            throw new ValidationException("No OTP found. Please request a new OTP.");
        }
        
        if (stakeholder.isOTPExpired()) {
            throw new ValidationException("OTP has expired. Please request a new OTP.");
        }
        
        if (!stakeholder.getOtp().equals(otp)) {
            throw new ValidationException("Invalid OTP");
        }
        
        // Clear OTP and update login
        stakeholder.clearOTP();
        stakeholder.setLastLoginDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
        
        return stakeholder;
    }
    
    public void resetStakeholderPassword(String emailOrPhone, String newPassword, String otp) {
        logger.info("Resetting password for stakeholder: {}", emailOrPhone);
        
        Stakeholders stakeholder = verifyStakeholderOTP(emailOrPhone, otp);
        
        // Update password
        stakeholder.setPassword(passwordEncoder.encode(newPassword));
        stakeholder.setUpdateDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
        
        logger.info("Password reset successfully for stakeholder: {}", stakeholder.getRecCode());
    }
    
    // ===== CROSS-TABLE EMAIL VALIDATION =====
    
    public boolean isEmailAvailableAcrossTables(String email) {
        // Check both User and Stakeholder tables
        boolean existsInUser = userRepository.existsByEmailAndActiveFlag(email, true);
        boolean existsInStakeholder = stakeholdersRepository.existsByEmailAndActiveFlag(email, true);
        
        return !existsInUser && !existsInStakeholder;
    }
    
    public boolean isEmailAvailableForStakeholderUpdate(String email, String excludeStakeholderId) {
        // Check User table
        if (userRepository.existsByEmailAndActiveFlag(email, true)) {
            return false;
        }
        
        // Check Stakeholder table excluding current stakeholder
        return !stakeholdersRepository.existsByEmailAndActiveFlagAndRecCodeNot(email, true, excludeStakeholderId);
    }
    
    // ===== UNIFIED ASSIGNMENT METHODS =====
    
    public NodeAssignmentDTO createUnifiedAssignment(CreateUnifiedAssignmentRequest request) {
        logger.info("Creating unified assignment: {} {} to node {}", 
                request.getAssigneeType(), request.getAssigneeId(), request.getNodeId());
        
        // Validate request
        validateUnifiedAssignmentRequest(request);
        
        // Get node
        TreeNodes node = projectNodesRepository.findById(request.getNodeId())
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getNodeId()));
        
        // Check for existing assignment
        if (hasExistingAssignment(request)) {
            throw new DuplicateResourceException("Assignment", 
                    "nodeId-assigneeType-assigneeId", 
                    request.getNodeId() + "-" + request.getAssigneeType() + "-" + request.getAssigneeId());
        }
        
        // Create assignment
        NodeAssignments assignment = new NodeAssignments();
        assignment.setNode(node);
        assignment.setAssigneeType(AssigneeType.valueOf(request.getAssigneeType()));
        assignment.setAssignmentType(request.getAssignmentType());
        assignment.setStartDate(request.getStartDate());
        assignment.setEndDate(request.getEndDate());
        assignment.setContractAmount(request.getContractAmount());
        assignment.setNotes(request.getNotes());
        assignment.setIsActive(true);
        
        // Set either User or Stakeholder
        if (request.isUserAssignment()) {
            User user = userRepository.findById(request.getAssigneeId())
                    .filter(User::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("User", request.getAssigneeId()));
            assignment.setUser(user);
        } else {
            Stakeholders stakeholder = getStakeholderEntityById(request.getAssigneeId());
            assignment.setStakeholder(stakeholder);
        }
        
        NodeAssignments savedAssignment = nodeAssignmentsRepository.save(assignment);
        return mapUnifiedAssignmentEntityToDto(savedAssignment);
    }
    
    public List<NodeAssignmentDTO> getUnifiedAssignmentsForNode(String nodeId) {
        return nodeAssignmentsRepository.findUnifiedAssignmentsByNodeId(nodeId, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }
    
    public List<NodeAssignmentDTO> getUnifiedAssignmentsForStakeholder(String stakeholderId) {
        return nodeAssignmentsRepository.findByStakeholderRecCodeAndActiveFlag(stakeholderId, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }
    
    public List<NodeAssignmentDTO> getUnifiedAssignmentsForUser(String userId) {
        return nodeAssignmentsRepository.findByUserRecCodeAndActiveFlag(userId, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }
    
    // ===== EXISTING STAKEHOLDER CRUD METHODS =====
    
    @Override
    public StakeholderDTO createStakeholder(StakeholderDTO stakeholderDTO) {
        logger.info("Creating new stakeholder: {}", stakeholderDTO.getCompanyName());
        
        // Cross-table email validation
        if (stakeholderDTO.getEmail() != null && !isEmailAvailableAcrossTables(stakeholderDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists", "email", stakeholderDTO.getEmail());
        }
        
        // Check phone uniqueness in stakeholder table
        if (stakeholderDTO.getPhone() != null && 
            stakeholdersRepository.existsByPhoneAndActiveFlag(stakeholderDTO.getPhone(), true)) {
            throw new DuplicateResourceException("Stakeholder", "phone", stakeholderDTO.getPhone());
        }
        
        Stakeholders stakeholder = new Stakeholders();
        mapDtoToEntity(stakeholderDTO, stakeholder);
        
        // Set default values for new stakeholder
        stakeholder.setUserStatus(AppConstants.USER_STATUS_ACTIVE);
        stakeholder.setStakeholderRole("Contractor"); // Default role
        
        // Set default authentication fields
        stakeholder.setIsEmailVerified(false);
        stakeholder.setIsMobileVerified(false);
        stakeholder.setLoginAttempts(0);
        stakeholder.setIsAccountLocked(false);
        
        Stakeholders savedStakeholder = stakeholdersRepository.save(stakeholder);
        return mapEntityToDto(savedStakeholder);
    }
    
    @Override
    public StakeholderDTO updateStakeholder(String stakeholderId, StakeholderDTO stakeholderDTO) {
        logger.info("Updating stakeholder: {}", stakeholderId);
        
        Stakeholders stakeholder = getStakeholderEntityById(stakeholderId);
        
        // Cross-table email validation if email changed
        if (stakeholderDTO.getEmail() != null && 
            !stakeholder.getEmail().equals(stakeholderDTO.getEmail()) &&
            !isEmailAvailableForStakeholderUpdate(stakeholderDTO.getEmail(), stakeholderId)) {
            throw new DuplicateResourceException("Email already exists", "email", stakeholderDTO.getEmail());
        }
        
        // Check phone uniqueness if changed
        if (stakeholderDTO.getPhone() != null && 
            !stakeholder.getPhone().equals(stakeholderDTO.getPhone()) &&
            stakeholdersRepository.existsByPhoneAndActiveFlag(stakeholderDTO.getPhone(), true)) {
            throw new DuplicateResourceException("Stakeholder", "phone", stakeholderDTO.getPhone());
        }
        
        mapDtoToEntity(stakeholderDTO, stakeholder);
        Stakeholders updatedStakeholder = stakeholdersRepository.save(stakeholder);
        return mapEntityToDto(updatedStakeholder);
    }
    
    @Override
    public StakeholderDTO getStakeholderById(String stakeholderId) {
        Stakeholders stakeholder = getStakeholderEntityById(stakeholderId);
        StakeholderDTO dto = mapEntityToDto(stakeholder);
        
        // Add statistics
        addStakeholderStatistics(dto);
        
        return dto;
    }
    
    @Override
    public void deleteStakeholder(String stakeholderId) {
        logger.info("Deleting stakeholder: {}", stakeholderId);
        
        Stakeholders stakeholder = getStakeholderEntityById(stakeholderId);
        
        // Check if stakeholder has active assignments
        List<NodeAssignments> activeAssignments = nodeAssignmentsRepository
                .findByStakeholderRecCodeAndIsActiveAndActiveFlag(stakeholderId, true, true);
        
        if (!activeAssignments.isEmpty()) {
            throw new BusinessException("Cannot delete stakeholder with active assignments");
        }
        
        // Soft delete
        stakeholder.setActiveFlag(false);
        stakeholder.setUpdateDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
    }
    
    @Override
    public Page<StakeholderDTO> getAllStakeholders(Pageable pageable) {
        Page<Stakeholders> stakeholdersPage = stakeholdersRepository.findAll(pageable);
        return stakeholdersPage.map(this::mapEntityToDto);
    }
    
    @Override
    public Page<StakeholderDTO> searchStakeholders(String searchTerm, Pageable pageable) {
        Page<Stakeholders> stakeholdersPage = stakeholdersRepository.searchStakeholders(searchTerm, true, pageable);
        return stakeholdersPage.map(this::mapEntityToDto);
    }
    
    public List<StakeholderDTO> searchStakeholders(String searchTerm) {
        return stakeholdersRepository.searchByCompanyNameOrContactName(searchTerm, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Fix the getStakeholdersByType method signature
    @Override
    public Page<StakeholderDTO> getStakeholdersByType(String stakeholderType, Pageable pageable) {
        Page<Stakeholders> stakeholdersPage = stakeholdersRepository.findByStakeholderTypeAndActiveFlag(
            stakeholderType, true, pageable);
        return stakeholdersPage.map(this::mapEntityToDto);
    }
    
    @Override
    public List<StakeholderDTO> getStakeholdersByType(String stakeholderType) {
        return stakeholdersRepository.findByStakeholderTypeAndActiveFlag(stakeholderType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<StakeholderDTO> getPreferredStakeholders() {
        return stakeholdersRepository.findByIsPreferredAndActiveFlagOrderByRatingDesc(true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<StakeholderDTO> getTopRatedStakeholders(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return stakeholdersRepository.findTopRatedStakeholders(pageable)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<StakeholderDTO> getStakeholdersByRatingRange(BigDecimal minRating, BigDecimal maxRating) {
        return stakeholdersRepository.findByRatingBetweenAndActiveFlag(minRating, maxRating, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<StakeholderDTO> getStakeholdersBySpecialization(String specialization, Pageable pageable) {
        Page<Stakeholders> stakeholdersPage = stakeholdersRepository.findBySpecializationAndActiveFlag(
            specialization, true, pageable);
        return stakeholdersPage.map(this::mapEntityToDto);
    }

    @Override
    public Page<StakeholderDTO> getStakeholdersByTypeAndSpecialization(String type, String specialization, Pageable pageable) {
        Page<Stakeholders> stakeholdersPage = stakeholdersRepository.findByTypeAndSpecialization(
            type, specialization, true, pageable);
        return stakeholdersPage.map(this::mapEntityToDto);
    }
    
    @Override
    public List<StakeholderDTO> getTopRatedStakeholdersByType(String type, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return stakeholdersRepository.findTopRatedByType(type, pageable)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeAssignmentDTO> getNodeAssignments(String nodeId) {
        return nodeAssignmentsRepository.findByNodeRecCodeAndActiveFlag(nodeId, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeAssignmentDTO> getStakeholderAssignments(String stakeholderId) {
        return nodeAssignmentsRepository.findByStakeholderRecCodeAndActiveFlag(stakeholderId, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NodeAssignmentDTO> getActiveAssignmentsForNode(String nodeId) {
        return nodeAssignmentsRepository.findByNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NodeAssignmentDTO> getActiveAssignmentsForStakeholder(String stakeholderId) {
        return nodeAssignmentsRepository.findByStakeholderRecCodeAndIsActiveAndActiveFlag(stakeholderId, true, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeAssignmentDTO> getAssignmentsByType(String assignmentType) {
        return nodeAssignmentsRepository.findByAssignmentTypeAndIsActiveAndActiveFlag(assignmentType, true, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NodeAssignmentDTO> getAssignmentsInDateRange(LocalDate startDate, LocalDate endDate) {
        return nodeAssignmentsRepository.findAssignmentsInDateRange(startDate, endDate, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NodeAssignmentDTO> getCurrentAssignmentsForNode(String nodeId) {
        return nodeAssignmentsRepository.findCurrentAssignmentsForNode(nodeId, LocalDate.now())
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NodeAssignmentDTO> getCurrentAssignmentsForStakeholder(String stakeholderId) {
        return nodeAssignmentsRepository.findCurrentAssignmentsForStakeholder(stakeholderId, LocalDate.now())
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void endAssignment(String assignmentId, LocalDate endDate) {
        NodeAssignments assignment = nodeAssignmentsRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", assignmentId));
        
        assignment.setEndDate(endDate);
        assignment.setIsActive(false);
        assignment.setUpdateDate(LocalDateTime.now());
        nodeAssignmentsRepository.save(assignment);
    }

    @Override
    public boolean isStakeholderAssignedToNode(String nodeId, String stakeholderId) {
        return nodeAssignmentsRepository.isStakeholderAssignedToNode(nodeId, stakeholderId);
    }

    @Override
    public boolean canAssignStakeholder(String nodeId, String stakeholderId, String assignmentType) {
        // Check if stakeholder is already assigned to this node
        if (isStakeholderAssignedToNode(nodeId, stakeholderId)) {
            return false;
        }
        
        // Add additional business rules here
        return true;
    }

    @Override
    public List<String> validateAssignment(CreateAssignmentRequest request) {
        List<String> validationErrors = new ArrayList<>();
        
        // Validate stakeholder exists
        if (!stakeholdersRepository.existsById(request.getStakeholderId())) {
            validationErrors.add("Stakeholder not found");
        }
        
        // Validate node exists
        if (!projectNodesRepository.existsById(request.getNodeId())) {
            validationErrors.add("Project node not found");
        }
        
        // Check for conflicts
        List<String> conflicts = getAssignmentConflicts(request.getNodeId(), 
            request.getStakeholderId(), request.getAssignmentType());
        validationErrors.addAll(conflicts);
        
        return validationErrors;
    }

    @Override
    public List<String> getAssignmentConflicts(String nodeId, String stakeholderId, String assignmentType) {
        List<String> conflicts = new ArrayList<>();
        
        // Check if stakeholder is already assigned to this node
        if (isStakeholderAssignedToNode(nodeId, stakeholderId)) {
            conflicts.add("Stakeholder is already assigned to this node");
        }
        
        return conflicts;
    }
    
    @Override
    public StakeholderPerformanceDTO getStakeholderPerformance(String stakeholderId) {
        Object[] stats = nodeAssignmentsRepository.getStakeholderPerformanceStats(stakeholderId);
        
        StakeholderPerformanceDTO performance = new StakeholderPerformanceDTO();
        if (stats != null && stats.length >= 4) {
            performance.setTotalAssignments(((Long) stats[0]).intValue());
            performance.setCompletedAssignments(((Long) stats[1]).intValue());
            performance.setAverageCompletion((BigDecimal) stats[2]);
            performance.setTotalContractValue((BigDecimal) stats[3]);
        }
        
        return performance;
    }
    
    @Override
    public Map<String, Object> getStakeholderStatistics(String stakeholderId) {
        Map<String, Object> stats = new HashMap<>();
        
        // Get basic performance data
        StakeholderPerformanceDTO performance = getStakeholderPerformance(stakeholderId);
        stats.put("totalAssignments", performance.getTotalAssignments());
        stats.put("completedAssignments", performance.getCompletedAssignments());
        stats.put("averageCompletion", performance.getAverageCompletion());
        stats.put("totalContractValue", performance.getTotalContractValue());
        
        // Calculate success rate
        if (performance.getTotalAssignments() > 0) {
            double successRate = (double) performance.getCompletedAssignments() / performance.getTotalAssignments() * 100;
            stats.put("successRate", BigDecimal.valueOf(successRate));
        }
        
        return stats;
    }
    
    @Override
    public List<StakeholderPerformanceDTO> getTopPerformers(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return stakeholdersRepository.findTopPerformersByContractValue(pageable)
                .stream()
                .map(stakeholder -> getStakeholderPerformance(stakeholder.getRecCode()))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getAssignmentSummaryForProject(String projectId) {
        List<Object[]> summary = nodeAssignmentsRepository.getAssignmentSummaryByProject(projectId);
        
        Map<String, Object> result = new HashMap<>();
        for (Object[] row : summary) {
            String assignmentType = (String) row[0];
            Long count = (Long) row[1];
            BigDecimal totalValue = (BigDecimal) row[2];
            
            Map<String, Object> typeStats = new HashMap<>();
            typeStats.put("count", count);
            typeStats.put("totalValue", totalValue);
            result.put(assignmentType, typeStats);
        }
        
        return result;
    }
    
    @Override
    public BigDecimal getTotalContractValueForStakeholder(String stakeholderId) {
        return nodeAssignmentsRepository.getTotalContractValueForStakeholder(stakeholderId);
    }

    @Override
    public void updateStakeholderRating(String stakeholderId, BigDecimal rating) {
        Stakeholders stakeholder = getStakeholderEntityById(stakeholderId);
        stakeholder.setRating(rating);
        stakeholder.setUpdateDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
    }

    @Override
    public BigDecimal calculateAverageRating(String stakeholderId) {
        return stakeholdersRepository.calculateAverageRating(stakeholderId);
    }

    @Override
    public void rateStakeholder(String stakeholderId, BigDecimal rating, String comments) {
        // Update the stakeholder's rating
        updateStakeholderRating(stakeholderId, rating);
        
        // You could also save the rating history/comments in a separate table
        logger.info("Stakeholder {} rated {} with comments: {}", stakeholderId, rating, comments);
    }

    @Override
    public Map<String, Long> getStakeholderCountByType() {
        List<Object[]> counts = stakeholdersRepository.countByStakeholderTypeAndActiveFlag(true);
        
        return counts.stream()
                .collect(Collectors.toMap(
                    row -> (String) row[0],
                    row -> (Long) row[1]
                ));
    }
    
    // ===== EXISTING ASSIGNMENT METHODS (Backward Compatibility) =====
    
    @Override
    public NodeAssignmentDTO createAssignment(CreateAssignmentRequest request) {
        logger.info("Creating assignment for stakeholder {} to node {}", 
                request.getStakeholderId(), request.getNodeId());
        
        // Convert to unified request and use unified method
        CreateUnifiedAssignmentRequest unifiedRequest = CreateUnifiedAssignmentRequest.forStakeholder(
                request.getNodeId(),
                request.getStakeholderId(),
                request.getAssignmentType(),
                request.getStartDate()
        );
        unifiedRequest.setEndDate(request.getEndDate());
        unifiedRequest.setContractAmount(request.getContractAmount());
        unifiedRequest.setNotes(request.getNotes());
        
        return createUnifiedAssignment(unifiedRequest);
    }
    
    @Override
    public NodeAssignmentDTO updateAssignment(String assignmentId, NodeAssignmentDTO assignmentDTO) {
        logger.info("Updating assignment: {}", assignmentId);
        
        NodeAssignments assignment = getAssignmentEntityById(assignmentId);
        
        // Update fields
        if (assignmentDTO.getAssignmentType() != null) {
            assignment.setAssignmentType(assignmentDTO.getAssignmentType());
        }
        if (assignmentDTO.getStartDate() != null) {
            assignment.setStartDate(assignmentDTO.getStartDate());
        }
        if (assignmentDTO.getEndDate() != null) {
            assignment.setEndDate(assignmentDTO.getEndDate());
        }
        if (assignmentDTO.getContractAmount() != null) {
            assignment.setContractAmount(assignmentDTO.getContractAmount());
        }
        if (assignmentDTO.getNotes() != null) {
            assignment.setNotes(assignmentDTO.getNotes());
        }
        if (assignmentDTO.getIsActive() != null) {
            assignment.setIsActive(assignmentDTO.getIsActive());
        }
        
        NodeAssignments updatedAssignment = nodeAssignmentsRepository.save(assignment);
        return mapUnifiedAssignmentEntityToDto(updatedAssignment);
    }
    
    @Override
    public NodeAssignmentDTO getAssignmentById(String assignmentId) {
        NodeAssignments assignment = getAssignmentEntityById(assignmentId);
        return mapUnifiedAssignmentEntityToDto(assignment);
    }
    
    @Override
    public void deleteAssignment(String assignmentId) {
        logger.info("Deleting assignment: {}", assignmentId);
        
        NodeAssignments assignment = getAssignmentEntityById(assignmentId);
        assignment.setActiveFlag(false);
        nodeAssignmentsRepository.save(assignment);
    }
    
    // ===== UTILITY METHODS =====
    
    @Override
    public void markAsPreferred(String stakeholderId) {
        logger.info("Marking stakeholder {} as preferred", stakeholderId);
        
        Stakeholders stakeholder = getStakeholderEntityById(stakeholderId);
        stakeholder.setIsPreferred(true);
        stakeholdersRepository.save(stakeholder);
    }
    
    @Override
    public void unmarkAsPreferred(String stakeholderId) {
        logger.info("Unmarking stakeholder {} as preferred", stakeholderId);
        
        Stakeholders stakeholder = getStakeholderEntityById(stakeholderId);
        stakeholder.setIsPreferred(false);
        stakeholdersRepository.save(stakeholder);
    }
    
    @Override
    public boolean isEmailAvailable(String email) {
        return isEmailAvailableAcrossTables(email);
    }
    
    @Override
    public boolean isPhoneAvailable(String phone) {
        return !stakeholdersRepository.existsByPhoneAndActiveFlag(phone, true);
    }
    
    @Override
    public List<String> getAvailableSpecializations() {
        List<Stakeholders> allStakeholders = stakeholdersRepository.findAll();
        return allStakeholders.stream()
                .map(Stakeholders::getSpecialization)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    
    @Override
    public List<String> getStakeholderTypes() {
        return Arrays.asList("Contractor", "Supplier", "Consultant", "Architect", 
                "Engineer", "Inspector", "Other");
    }
    
    // ===== PRIVATE HELPER METHODS =====
    
    private Stakeholders findStakeholderByEmailOrPhone(String emailOrPhone) {
        // Try phone first (more common for stakeholders)
        Stakeholders stakeholder = stakeholdersRepository.findByPhoneAndActiveFlag(emailOrPhone, true)
                .orElse(null);
        
        if (stakeholder == null) {
            // Try email
            stakeholder = stakeholdersRepository.findByEmailAndActiveFlag(emailOrPhone, true)
                    .orElse(null);
        }
        
        if (stakeholder == null) {
            throw new ResourceNotFoundException("Stakeholder not found with email/phone", emailOrPhone);
        }
        
        return stakeholder;
    }
    
    private void handleFailedLogin(Stakeholders stakeholder) {
        stakeholder.incrementLoginAttempts();
        
        if (stakeholder.getLoginAttempts() >= 5) { // maxLoginAttempts
            stakeholder.setIsAccountLocked(true);
            stakeholder.setAccountLockedUntil(LocalDateTime.now().plusMinutes(30)); // lockDuration
            logger.warn("Stakeholder account locked due to too many failed attempts: {}", stakeholder.getRecCode());
        }
        
        stakeholdersRepository.save(stakeholder);
    }
    
    private void validateUnifiedAssignmentRequest(CreateUnifiedAssignmentRequest request) {
        List<String> errors = new ArrayList<>();
        
        if (request.getStartDate().isAfter(LocalDate.now().plusYears(1))) {
            errors.add("Start date cannot be more than 1 year in the future");
        }
        
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            errors.add("End date cannot be before start date");
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException("Invalid assignment: " + String.join(", ", errors));
        }
    }
    
    private boolean hasExistingAssignment(CreateUnifiedAssignmentRequest request) {
        if (request.isUserAssignment()) {
            return nodeAssignmentsRepository.existsByNodeRecCodeAndUserRecCode(
                    request.getNodeId(), request.getAssigneeId(), true);
        } else {
            return nodeAssignmentsRepository.existsByNodeRecCodeAndStakeholderRecCode(
                    request.getNodeId(), request.getAssigneeId(), true);
        }
    }
    
    private Stakeholders getStakeholderEntityById(String stakeholderId) {
        return stakeholdersRepository.findById(stakeholderId)
                .filter(Stakeholders::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Stakeholder", stakeholderId));
    }
    
    private NodeAssignments getAssignmentEntityById(String assignmentId) {
        return nodeAssignmentsRepository.findById(assignmentId)
                .filter(NodeAssignments::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeAssignment", assignmentId));
    }
    
    private void addStakeholderStatistics(StakeholderDTO dto) {
        // Count active projects
        List<NodeAssignments> activeAssignments = nodeAssignmentsRepository
                .findByStakeholderRecCodeAndIsActiveAndActiveFlag(dto.getRecCode(), true, true);
        dto.setActiveProjectCount(activeAssignments.size());
        
        // Count completed projects
        List<NodeAssignments> allAssignments = nodeAssignmentsRepository
                .findByStakeholderRecCodeAndActiveFlagOrderByStartDate(dto.getRecCode(), true);
        dto.setCompletedProjectCount(allAssignments.size() - activeAssignments.size());
        
        // Calculate total contract value
        BigDecimal totalValue = allAssignments.stream()
                .map(NodeAssignments::getContractAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalContractValue(totalValue);
    }
    
    private StakeholderDTO mapEntityToDto(Stakeholders entity) {
        StakeholderDTO dto = new StakeholderDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setStakeholderType(entity.getStakeholderType());
        dto.setCompanyName(entity.getCompanyName());
        dto.setContactPersonName(entity.getContactPersonName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setAddress(entity.getAddress());
        dto.setSpecialization(entity.getSpecialization());
        dto.setLicenseNumber(entity.getLicenseNumber());
        dto.setRating(entity.getRating());
        dto.setIsPreferred(entity.getIsPreferred());
        dto.setPaymentTerms(entity.getPaymentTerms());
        dto.setMetadata(convertJsonToMap(entity.getMetadata()));
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        return dto;
    }
    
    private void mapDtoToEntity(StakeholderDTO dto, Stakeholders entity) {
        if (dto.getStakeholderType() != null) entity.setStakeholderType(dto.getStakeholderType());
        if (dto.getCompanyName() != null) entity.setCompanyName(dto.getCompanyName());
        if (dto.getContactPersonName() != null) entity.setContactPersonName(dto.getContactPersonName());
        if (dto.getEmail() != null) entity.setEmail(dto.getEmail());
        if (dto.getPhone() != null) entity.setPhone(dto.getPhone());
        if (dto.getAddress() != null) entity.setAddress(dto.getAddress());
        if (dto.getSpecialization() != null) entity.setSpecialization(dto.getSpecialization());
        if (dto.getLicenseNumber() != null) entity.setLicenseNumber(dto.getLicenseNumber());
        if (dto.getRating() != null) entity.setRating(dto.getRating());
        if (dto.getIsPreferred() != null) entity.setIsPreferred(dto.getIsPreferred());
        if (dto.getPaymentTerms() != null) entity.setPaymentTerms(dto.getPaymentTerms());
        if (dto.getMetadata() != null) entity.setMetadata(convertMapToJson(dto.getMetadata()));
    }
    
    private NodeAssignmentDTO mapUnifiedAssignmentEntityToDto(NodeAssignments entity) {
        NodeAssignmentDTO dto = new NodeAssignmentDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode().getRecCode());
        dto.setNodeName(entity.getNode().getNodeName());
        
        // Set assignee information based on type
        if (entity.getAssigneeType() == AssigneeType.USER && entity.getUser() != null) {
            dto.setAssigneeType("USER");
            dto.setAssigneeId(entity.getUser().getRecCode());
            dto.setAssigneeName(entity.getUser().getFullName());
            dto.setAssigneeDisplayName(entity.getUser().getShortName());
        } else if (entity.getAssigneeType() == AssigneeType.STAKEHOLDER && entity.getStakeholder() != null) {
            dto.setAssigneeType("STAKEHOLDER");
            dto.setAssigneeId(entity.getStakeholder().getRecCode());
            dto.setAssigneeName(entity.getStakeholder().getCompanyName());
            dto.setAssigneeDisplayName(entity.getStakeholder().getContactPersonName());
            dto.setStakeholderType(entity.getStakeholder().getStakeholderType());
        }
        
        // Legacy fields for backward compatibility
        if (entity.getStakeholder() != null) {
            dto.setStakeholderId(entity.getStakeholder().getRecCode());
            dto.setStakeholderName(entity.getStakeholder().getCompanyName());
        }
        
        dto.setAssignmentType(entity.getAssignmentType());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setContractAmount(entity.getContractAmount());
        dto.setNotes(entity.getNotes());
        dto.setIsActive(entity.getIsActive());
        
        // Computed fields
        dto.setIsCurrentlyActive(entity.getIsActive() && 
                (entity.getEndDate() == null || entity.getEndDate().isAfter(LocalDate.now())));
        
        if (entity.getEndDate() != null && entity.getIsActive()) {
            long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), entity.getEndDate());
            dto.setDaysRemaining(daysRemaining > 0 ? (int) daysRemaining : 0);
        }
        
        dto.setCompletionPercentage(entity.getNode().getCompletionPercentage());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            logger.error("Error converting map to JSON", e);
            return null;
        }
    }
    
    private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to map", e);
            return new HashMap<>();
        }
    }
    
    @SuppressWarnings("unused")
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
            	CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
                // HITS 20250827
                // return authentication.getName();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
}