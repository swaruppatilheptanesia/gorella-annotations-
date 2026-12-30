package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.PasswordResetRequest;
import com.heptanesia.gorealla.dto.UserDTO;
import com.heptanesia.gorealla.dto.stakeholder.CreateUnifiedAssignmentRequest;
import com.heptanesia.gorealla.dto.stakeholder.NodeAssignmentDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.User;
import com.heptanesia.gorealla.model.NodeAssignments;
import com.heptanesia.gorealla.model.TreeNodes;
import com.heptanesia.gorealla.model.NodeAssignments.AssigneeType;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import com.heptanesia.gorealla.repository.NodeAssignmentsRepository;
import com.heptanesia.gorealla.repository.TreeNodesRepository;
import com.heptanesia.gorealla.service.SMSService;
import com.heptanesia.gorealla.service.UserService;
import com.heptanesia.gorealla.util.AppConstants;
import com.heptanesia.gorealla.util.MobileNumberValidator;
import com.heptanesia.gorealla.util.OTPGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private NodeAssignmentsRepository nodeAssignmentsRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private SMSService smsService;
    
    @Value("${security.otp.expiry-minutes}")
    private int otpExpiryMinutes;
    
    @Override
    public Page<UserDTO> getUsersByRole(String role, Pageable pageable) {
        Page<User> usersPage = userRepository.findByUserRoleAndActiveFlagAndUserStatus(
            role, true, "Active", pageable);
        return usersPage.map(this::mapEntityToDto);
    }
    
    @Override
    public Page<UserDTO> getUsersByStatus(String status, Pageable pageable) {
        Page<User> usersPage = userRepository.findByUserStatusAndActiveFlag(status, true, pageable);
        return usersPage.map(this::mapEntityToDto);
    }
    
    @Override
    public Page<UserDTO> searchUsers(String searchTerm, Pageable pageable) {
        Page<User> usersPage = userRepository.searchByNameOrEmailPageable(searchTerm, true, pageable);
        return usersPage.map(this::mapEntityToDto);
    }
    
    @Override
    public UserDTO suspendUser(String userId, String reason) {
        logger.info("Suspending user: {} with reason: {}", userId, reason);
        
        User user = getUserEntityById(userId);
        user.setUserStatus("Suspended");
        user.setUpdateDate(LocalDateTime.now());
        User updatedUser = userRepository.save(user);
        
        logger.info("User {} suspended. Reason: {}", userId, reason);
        return mapEntityToDto(updatedUser);
    }

    @Override
    public UserDTO deactivateUser(String userId, String reason) {
        logger.info("Deactivating user: {} with reason: {}", userId, reason);
        
        User user = getUserEntityById(userId);
        user.setUserStatus(AppConstants.USER_STATUS_INACTIVE);
        user.setUpdateDate(LocalDateTime.now());
        User updatedUser = userRepository.save(user);
        
        logger.info("User {} deactivated. Reason: {}", userId, reason);
        return mapEntityToDto(updatedUser);
    }

    
    public boolean isEmailAvailableAcrossTables(String email) {
        // Check both User and Stakeholder tables
        boolean existsInUser = userRepository.existsByEmailAndActiveFlag(email, true);
        boolean existsInStakeholder = stakeholdersRepository.existsByEmailAndActiveFlag(email, true);
        
        return !existsInUser && !existsInStakeholder;
    }
    
    public boolean isEmailAvailableForUserUpdate(String email, String excludeUserId) {
        // Check Stakeholder table
        if (stakeholdersRepository.existsByEmailAndActiveFlag(email, true)) {
            return false;
        }
        
        // Check User table excluding current user
        return !userRepository.existsByEmailAndActiveFlagAndRecCodeNot(email, true, excludeUserId);
    }
    
    // ===== NEW UNIFIED ASSIGNMENT METHODS =====
    
    public NodeAssignmentDTO createUnifiedUserAssignment(CreateUnifiedAssignmentRequest request) {
        logger.info("Creating user assignment: {} to node {}", request.getAssigneeId(), request.getNodeId());
        
        // Validate it's a user assignment
        if (!request.isUserAssignment()) {
            throw new ValidationException("This method only handles user assignments");
        }
        
        // Validate request
        validateUnifiedAssignmentRequest(request);
        
        // Get entities
        TreeNodes node = projectNodesRepository.findById(request.getNodeId())
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getNodeId()));
        
        User user = getUserEntityById(request.getAssigneeId());
        
        // Check for existing assignment
        if (nodeAssignmentsRepository.existsByNodeRecCodeAndUserRecCode(
                request.getNodeId(), request.getAssigneeId(), true)) {
            throw new DuplicateResourceException("Assignment", 
                    "nodeId-userId", request.getNodeId() + "-" + request.getAssigneeId());
        }
        
        // Create assignment
        NodeAssignments assignment = new NodeAssignments();
        assignment.setNode(node);
        assignment.setUser(user);
        assignment.setAssigneeType(AssigneeType.USER);
        assignment.setAssignmentType(request.getAssignmentType());
        assignment.setStartDate(request.getStartDate());
        assignment.setEndDate(request.getEndDate());
        assignment.setContractAmount(request.getContractAmount());
        assignment.setNotes(request.getNotes());
        assignment.setIsActive(true);
        
        NodeAssignments savedAssignment = nodeAssignmentsRepository.save(assignment);
        return mapUnifiedAssignmentEntityToDto(savedAssignment);
    }
    
    public List<NodeAssignmentDTO> getUnifiedAssignmentsForUser(String userId) {
        return nodeAssignmentsRepository.findByUserRecCodeAndActiveFlag(userId, true)
                .stream()
                .map(this::mapUnifiedAssignmentEntityToDto)
                .collect(Collectors.toList());
    }
    
    // ===== EXISTING USER CRUD METHODS (UPDATED) =====
    
    @Override
    public UserDTO createUser(UserDTO userDTO) {
        logger.info("Creating new user with email: {}", userDTO.getEmail());
        
        // Cross-table email validation
        if (!isEmailAvailableAcrossTables(userDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists", "email", userDTO.getEmail());
        }
        
        // Check mobile uniqueness in user table only
        if (userDTO.getMobile() != null && 
            userRepository.existsByMobileAndActiveFlag(userDTO.getMobile(), true)) {
            throw new DuplicateResourceException("User", "mobile", userDTO.getMobile());
        }
        
        User user = new User();
        mapDtoToEntity(userDTO, user);
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setUserStatus(AppConstants.USER_STATUS_ACTIVE);
        
        // Set default authentication fields
        user.setIsEmailVerified(false);
        user.setIsMobileVerified(false);
        user.setLoginAttempts(0);
        user.setIsAccountLocked(false);
        
        User savedUser = userRepository.save(user);
        return mapEntityToDto(savedUser);
    }
    
    @Override
    public UserDTO updateUser(String userId, UserDTO userDTO) {
        logger.info("Updating user: {}", userId);
        
        User user = getUserEntityById(userId);
        
        // Cross-table email validation if email changed
        if (userDTO.getEmail() != null && 
            !user.getEmail().equals(userDTO.getEmail()) &&
            !isEmailAvailableForUserUpdate(userDTO.getEmail(), userId)) {
            throw new DuplicateResourceException("Email already exists", "email", userDTO.getEmail());
        }
        
        // Check mobile uniqueness if changed
        if (userDTO.getMobile() != null && !userDTO.getMobile().equals(user.getMobile()) &&
            userRepository.existsByMobileAndActiveFlag(userDTO.getMobile(), true)) {
            throw new DuplicateResourceException("User", "mobile", userDTO.getMobile());
        }
        
        mapDtoToEntity(userDTO, user);
        User updatedUser = userRepository.save(user);
        return mapEntityToDto(updatedUser);
    }
    
    @Override
    public UserDTO getUserById(String userId) {
        User user = getUserEntityById(userId);
        return mapEntityToDto(user);
    }
    
    @Override
    public UserDTO getUserByMobile(String mobile) {
        User user = userRepository.findByMobileAndActiveFlag(mobile, true)
                .orElseThrow(() -> new ResourceNotFoundException("User", mobile));
        return mapEntityToDto(user);
    }
    
    @Override
    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmailAndActiveFlag(email, true)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        return mapEntityToDto(user);
    }
    
    @Override
    public Page<UserDTO> getAllUsers(Pageable pageable) {
        Page<User> usersPage = userRepository.findAll(pageable);
        return usersPage.map(this::mapEntityToDto);
    }
    
    @Override
    public List<UserDTO> searchUsers(String searchTerm) {
        return userRepository.searchByNameOrEmail(searchTerm, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void deleteUser(String userId) {
        logger.info("Deleting user: {}", userId);
        
        User user = getUserEntityById(userId);
        
        // Check if user has active assignments
        List<NodeAssignments> activeAssignments = nodeAssignmentsRepository
                .findByUserRecCodeAndIsActiveAndActiveFlag(userId, true, true);
        
        if (!activeAssignments.isEmpty()) {
            throw new BusinessException("Cannot delete user with active assignments");
        }
        
        // Soft delete
        user.setActiveFlag(false);
        user.setUpdateDate(LocalDateTime.now());
        userRepository.save(user);
    }
    
    @Override
    public void changePassword(String userId, String oldPassword, String newPassword) {
        logger.info("Changing password for user: {}", userId);
        
        User user = getUserEntityById(userId);
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new ValidationException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    @Override
    public void resetPassword(String userId, String newPassword) {
        logger.info("Resetting password for user: {}", userId);
        
        User user = getUserEntityById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.clearOTP();
        user.setUpdateDate(LocalDateTime.now());
        userRepository.save(user);
    }
    
    // HITS: 2025.08.19
    @Override
    public void resetPassword(PasswordResetRequest request) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(request.getMobile());
        if (formattedMobile == null) {
            throw new ValidationException("Invalid mobile number format");
        }
        
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true)
                .orElseThrow(() -> new ResourceNotFoundException("User", formattedMobile));
        
        // Verify OTP
        verifyOTP(user.getRecCode(), request.getOtp());
        
        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.clearOTP();
        user.setUpdateDate(LocalDateTime.now());
        userRepository.save(user);
    }
    
    @Override
    public void clearOTP(String userId) {
        logger.info("Clearing OTP for user: {}", userId);
        
        User user = getUserEntityById(userId);
        user.clearOTP();
        userRepository.save(user);
    }
    
    @Override
    public void generateOTP(String mobile, String purpose) {
        logger.info("Generating OTP for mobile: {} with purpose: {}", mobile, purpose);
        
        User user = userRepository.findByMobileAndActiveFlag(mobile, true)
                .orElseThrow(() -> new ResourceNotFoundException("User", mobile));
        
        String otp = OTPGenerator.generateDefaultOTP();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        userRepository.save(user);
        
        // Send SMS
        if (user.getMobile() != null) {
            smsService.sendOTP(user.getMobile(), otp, "");
        }
    }
    
    @Override
    public String generateOTP(String userId) {
        logger.info("Generating OTP for user: {}", userId);
        
        User user = getUserEntityById(userId);
        
        String otp = OTPGenerator.generateDefaultOTP();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        // Remove setOtpGeneratedAt if method doesn't exist in User entity
        userRepository.save(user);
        
        // Send SMS
        if (user.getMobile() != null) {
            smsService.sendOTP(user.getMobile(), otp, "");
        }
        
        return otp; // For testing purposes
    }
    
    @Override
    public boolean verifyOTP(String userId, String otp) {
        logger.info("Verifying OTP for user: {}", userId);
        
        User user = getUserEntityById(userId);
        
        if (user.getOtp() == null || user.getOtpExpiry() == null) {
            throw new ValidationException("No OTP found. Please request a new OTP.");
        }
        
        if (user.isOTPExpired()) {
            throw new ValidationException("OTP has expired. Please request a new OTP.");
        }
        
        if (!user.getOtp().equals(otp)) {
            throw new ValidationException("Invalid OTP");
        }
        
        // HITS: 2025.08.19 commented below three lines
        // Clear OTP after successful verification
        // user.clearOTP();
        // userRepository.save(user);
        
        return true;
    }
    
    @Override
    public void verifyEmail(String userId, String verificationCode) {
        logger.info("Verifying email for user: {} with code: {}", userId, verificationCode);
        
        // Implementation depends on your email verification logic
        User user = getUserEntityById(userId);
        // Add your email verification logic here
        user.setIsEmailVerified(true);
        userRepository.save(user);
    }
    
    @Override
    public void verifyEmail(String userId) {
        logger.info("Verifying email for user: {}", userId);
        
        User user = getUserEntityById(userId);
        user.setIsEmailVerified(true);
        userRepository.save(user);
    }
    
    @Override
    public void verifyMobile(String userId, String otp) {
        logger.info("Verifying mobile for user: {} with OTP: {}", userId, otp);
        
        User user = getUserEntityById(userId);
        // Verify OTP logic
        if (user.getOtp() != null && user.getOtp().equals(otp) && !user.isOTPExpired()) {
            user.setIsMobileVerified(true);
            user.clearOTP();
            userRepository.save(user);
        } else {
            throw new ValidationException("Invalid or expired OTP");
        }
    }
    
    @Override
    public void updateLastLogin(String userId) {
        logger.info("Updating last login for user: {}", userId);
        userRepository.updateLastLoginDate(userId, LocalDateTime.now());
    }
    
    @Override
    public void verifyMobile(String userId) {
        logger.info("Verifying mobile for user: {}", userId);
        
        User user = getUserEntityById(userId);
        user.setIsMobileVerified(true);
        userRepository.save(user);
    }
    
    @Override
    public UserDTO activateUser(String userId) {
        User user = getUserEntityById(userId);
        user.setUserStatus(AppConstants.USER_STATUS_ACTIVE);
        User updatedUser = userRepository.save(user);
        logger.info("User {} activated", userId);
        return mapEntityToDto(updatedUser);
    }
        
    @Override
    public UserDTO unlockAccount(String userId) {
        User user = getUserEntityById(userId);
        user.setIsAccountLocked(false);
        user.setAccountLockedUntil(null);
        user.resetLoginAttempts();
        User updatedUser = userRepository.save(user);
        return mapEntityToDto(updatedUser);
    }
    
    @Override
    public UserDTO updateUserRole(String userId, String newRole) {
        User user = getUserEntityById(userId);
        user.setUserRole(newRole);
        User updatedUser = userRepository.save(user);
        logger.info("User {} role updated to {}", userId, newRole);
        return mapEntityToDto(updatedUser);
    }
    
    @Override
    public List<UserDTO> getProjectManagers() {
        return userRepository.findActiveProjectManagers()
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public UserDTO updateProfile(String userId, UserDTO profileData) {
        User user = getUserEntityById(userId);
        user.setShortName(profileData.getShortName());
        user.setFullName(profileData.getFullName());
        user.setTimezone(profileData.getTimezone());
        user.setLanguage(profileData.getLanguage());
        User updatedUser = userRepository.save(user);
        return mapEntityToDto(updatedUser);
    }
    
    @Override
    public UserDTO updateProfilePicture(String userId, String profilePictureUrl) {
        User user = getUserEntityById(userId);
        user.setProfilePicture(profilePictureUrl);
        User updatedUser = userRepository.save(user);
        return mapEntityToDto(updatedUser);
    }
    
    @Override
    public UserDTO updateUserPreferences(String userId, String preferences) {
        User user = getUserEntityById(userId);
        user.setUserPreferences(preferences);
        User updatedUser = userRepository.save(user);
        return mapEntityToDto(updatedUser);
    }
    
    // ===== UTILITY METHODS =====
    
    @Override
    public boolean isEmailAvailable(String email) {
        return isEmailAvailableAcrossTables(email);
    }
    
    @Override
    public boolean isMobileAvailable(String mobile) {
        return !userRepository.existsByMobileAndActiveFlag(mobile, true);
    }
    
    @Override
    public List<String> getUserRoles() {
        return List.of("Admin", "ProjectManager", "Engineer", "Supervisor", "Viewer");
    }
    
    // ===== PRIVATE HELPER METHODS =====
    
    private void validateUnifiedAssignmentRequest(CreateUnifiedAssignmentRequest request) {
        if (request.getStartDate().isAfter(LocalDate.now().plusYears(1))) {
            throw new ValidationException("Start date cannot be more than 1 year in the future");
        }
        
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new ValidationException("End date cannot be before start date");
        }
    }
    
    public User getUserEntityById(String userId) {
        return userRepository.findById(userId)
                .filter(User::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
    
    private NodeAssignmentDTO mapUnifiedAssignmentEntityToDto(NodeAssignments entity) {
        NodeAssignmentDTO dto = new NodeAssignmentDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode().getRecCode());
        dto.setNodeName(entity.getNode().getNodeName());
        
        // Set assignee information for user assignments
        if (entity.getAssigneeType() == AssigneeType.USER && entity.getUser() != null) {
            dto.setAssigneeType("USER");
            dto.setAssigneeId(entity.getUser().getRecCode());
            dto.setAssigneeName(entity.getUser().getFullName());
            dto.setAssigneeDisplayName(entity.getUser().getShortName());
            dto.setAssigneeRole(entity.getUser().getUserRole());
        } else if (entity.getAssigneeType() == AssigneeType.STAKEHOLDER && entity.getStakeholder() != null) {
            dto.setAssigneeType("STAKEHOLDER");
            dto.setAssigneeId(entity.getStakeholder().getRecCode());
            dto.setAssigneeName(entity.getStakeholder().getCompanyName());
            dto.setAssigneeDisplayName(entity.getStakeholder().getContactPersonName());
            dto.setStakeholderType(entity.getStakeholder().getStakeholderType());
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
    
    // Helper methods
    private UserDTO mapEntityToDto(User user) {
        UserDTO dto = new UserDTO();
        dto.setRecCode(user.getRecCode());
        dto.setEmail(user.getEmail());
        dto.setMobile(user.getMobile());
        dto.setShortName(user.getShortName());
        dto.setFullName(user.getFullName());
        dto.setUserRole(user.getUserRole());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setIsEmailVerified(user.getIsEmailVerified());
        dto.setIsMobileVerified(user.getIsMobileVerified());
        dto.setUserStatus(user.getUserStatus());
        dto.setTimezone(user.getTimezone());
        dto.setLanguage(user.getLanguage());
        dto.setUserPreferences(user.getUserPreferences());
        dto.setLastLoginDate(user.getLastLoginDate());
        dto.setActiveFlag(user.getActiveFlag());
        dto.setInsertDate(user.getInsertDate());
        dto.setUpdateDate(user.getUpdateDate());
        return dto;
    }
    
    private void mapDtoToEntity(UserDTO dto, User entity) {
        if (dto.getEmail() != null) entity.setEmail(dto.getEmail());
        if (dto.getMobile() != null) entity.setMobile(dto.getMobile());
        if (dto.getShortName() != null) entity.setShortName(dto.getShortName());
        if (dto.getFullName() != null) entity.setFullName(dto.getFullName());
        if (dto.getUserRole() != null) entity.setUserRole(dto.getUserRole());
        if (dto.getProfilePicture() != null) entity.setProfilePicture(dto.getProfilePicture());
        if (dto.getTimezone() != null) entity.setTimezone(dto.getTimezone());
        if (dto.getLanguage() != null) entity.setLanguage(dto.getLanguage());
        if (dto.getUserPreferences() != null) entity.setUserPreferences(dto.getUserPreferences());
    }
}