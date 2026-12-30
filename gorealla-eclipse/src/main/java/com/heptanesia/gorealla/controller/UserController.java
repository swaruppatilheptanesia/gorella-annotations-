package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.UserDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.dto.PasswordResetRequest;
import com.heptanesia.gorealla.dto.UserProfileUpdateRequest;
import com.heptanesia.gorealla.dto.stakeholder.CreateUnifiedAssignmentRequest;
import com.heptanesia.gorealla.dto.stakeholder.NodeAssignmentDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.UserService;
import com.heptanesia.gorealla.service.impl.UserServiceImpl;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    private final UserService userService;
    private final UserServiceImpl userServiceImpl; // For new methods
    private final ApiResponseBuilder responseBuilder;
    
    public UserController(UserService userService, 
                         UserServiceImpl userServiceImpl,
                         ApiResponseBuilder responseBuilder) {
        this.userService = userService;
        this.userServiceImpl = userServiceImpl;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== EXISTING USER CRUD ENDPOINTS =====
    
    /**
     * Create new user (Admin only)
     */
    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<UserDTO>> createUser(
            @Valid @RequestBody UserDTO userDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new user with email: {}", userDTO.getEmail());
        
        try {
            UserDTO createdUser = userService.createUser(userDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("User created successfully", createdUser)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate user: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating user: ", e);
            throw new ServerErrorException("Failed to create user");
        }
    }
    
    /**
     * Get user by ID
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching user with ID: {}", userId);
        
        try {
            UserDTO user = userService.getUserById(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User retrieved successfully", user)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching user: ", e);
            throw new ServerErrorException("Failed to fetch user");
        }
    }
    
    /**
     * Update user
     */
    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UserDTO userDTO,
            HttpServletRequest request) {
        
        logger.info("Updating user with ID: {}", userId);
        
        try {
            UserDTO updatedUser = userService.updateUser(userId, userDTO);
            return ResponseEntity.ok(
                responseBuilder.success("User updated successfully", updatedUser)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate email/mobile: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating user: ", e);
            throw new ServerErrorException("Failed to update user");
        }
    }
    
    /**
     * Delete user (Admin only)
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Deleting user with ID: {}", userId);
        
        try {
            userService.deleteUser(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete user: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting user: ", e);
            throw new ServerErrorException("Failed to delete user");
        }
    }
    
    /**
     * Get all users with pagination (Admin only)
     */
    @GetMapping
    // @PreAuthorize("hasRole('Admin')") // HITS: 2025.08.19
    public ResponseEntity<ApiResponse<Page<UserDTO>>> getAllUsers(
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all users with pagination");
        
        try {
            Page<UserDTO> users = userService.getAllUsers(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Users retrieved successfully", users)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching users: ", e);
            throw new ServerErrorException("Failed to fetch users");
        }
    }
    
    /**
     * Search users (Admin only)
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<List<UserDTO>>> searchUsers(
            @RequestParam @NotBlank String searchTerm,
            HttpServletRequest request) {
        
        logger.info("Searching users with term: {}", searchTerm);
        
        try {
            List<UserDTO> users = userService.searchUsers(searchTerm);
            return ResponseEntity.ok(
                responseBuilder.success("Search completed successfully", users)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching users: ", e);
            throw new ServerErrorException("Failed to search users");
        }
    }
    
    // ===== NEW UNIFIED ASSIGNMENT ENDPOINTS =====
    
    /**
     * Create unified user assignment to node
     */
    @PostMapping("/{userId}/assignments/unified")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> createUnifiedUserAssignment(
            @PathVariable String userId,
            @Valid @RequestBody CreateUnifiedAssignmentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating unified user assignment: {} to node {}", userId, request.getNodeId());
        
        try {
            // Ensure the request is for the specified user
            request.setAssigneeType("USER");
            request.setAssigneeId(userId);
            
            NodeAssignmentDTO assignment = userServiceImpl.createUnifiedUserAssignment(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("User assignment created successfully", assignment)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate assignment: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating user assignment: ", e);
            throw new ServerErrorException("Failed to create assignment");
        }
    }
    
    /**
     * Get unified assignments for a specific user
     */
    @GetMapping("/{userId}/assignments/unified")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name or hasAnyRole('ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> getUnifiedAssignmentsForUser(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching unified assignments for user: {}", userId);
        
        try {
            List<NodeAssignmentDTO> assignments = userServiceImpl.getUnifiedAssignmentsForUser(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User assignments retrieved successfully", assignments)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user assignments: ", e);
            throw new ServerErrorException("Failed to fetch user assignments");
        }
    }
    
    // ===== PROFILE MANAGEMENT ENDPOINTS =====
    
    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserDTO>> getCurrentUserProfile(
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Fetching profile for user: {}", userId);
        
        try {
            UserDTO user = userService.getUserById(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Profile retrieved successfully", user)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching profile: ", e);
            throw new ServerErrorException("Failed to fetch profile");
        }
    }
    
    /**
     * Update current user profile
     */
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(
            @Valid @RequestBody UserProfileUpdateRequest profileData,
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Updating profile for user: {}", userId);
        
        try {
            UserDTO userDTO = new UserDTO();
            userDTO.setShortName(profileData.getShortName());
            userDTO.setFullName(profileData.getFullName());
            userDTO.setEmail(profileData.getEmail());
            userDTO.setUserPreferences(profileData.getUserPreferences());
            
            UserDTO updatedUser = userService.updateProfile(userId, userDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Profile updated successfully", updatedUser)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Email already exists: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating profile: ", e);
            throw new ServerErrorException("Failed to update profile");
        }
    }
    
    /**
     * Update profile picture
     */
    @PostMapping("/profile/picture")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfilePicture(
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Updating profile picture for user: {}", userId);
        
        try {
            // Note: Actual file upload logic would be implemented in service
            String profilePictureUrl = "uploaded-url"; // This would come from file upload service
            UserDTO updatedUser = userService.updateProfilePicture(userId, profilePictureUrl);
            return ResponseEntity.ok(
                responseBuilder.success("Profile picture updated successfully", updatedUser)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error updating profile picture: ", e);
            throw new ServerErrorException("Failed to update profile picture");
        }
    }
    
    /**
     * Change password for current user
     */
    @PostMapping("/profile/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody PasswordResetRequest passwordRequest,
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Password change request for user: {}", userId);
        
        try {
            userService.changePassword(userId, passwordRequest.getOldPassword(), passwordRequest.getNewPassword());
            return ResponseEntity.ok(
                responseBuilder.success("Password changed successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Invalid password: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error changing password: ", e);
            throw new ServerErrorException("Failed to change password");
        }
    }
    
    // ===== OTP MANAGEMENT ENDPOINTS =====
    
    /**
     * Generate OTP for user
     */
    @PostMapping("/{userId}/generate-otp")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<Void>> generateOTP(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Generating OTP for user: {}", userId);
        
        try {
            userService.generateOTP(userId);
            return ResponseEntity.ok(
                responseBuilder.success("OTP generated and sent successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("OTP generation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error generating OTP: ", e);
            throw new ServerErrorException("Failed to generate OTP");
        }
    }
    
    /**
     * Verify OTP for user
     */
    @PostMapping("/{userId}/verify-otp")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<Void>> verifyOTP(
            @PathVariable String userId,
            @RequestParam @NotBlank String otp,
            HttpServletRequest request) {
        
        logger.info("Verifying OTP for user: {}", userId);
        
        try {
            @SuppressWarnings("unused")
			boolean verified = userService.verifyOTP(userId, otp);
            return ResponseEntity.ok(
                responseBuilder.success("OTP verified successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("OTP verification failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error verifying OTP: ", e);
            throw new ServerErrorException("Failed to verify OTP");
        }
    }
    
    // ===== VERIFICATION ENDPOINTS =====
    
    /**
     * Verify user email
     */
    @PostMapping("/{userId}/verify-email")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Verifying email for user: {}", userId);
        
        try {
            userService.verifyEmail(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Email verified successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error verifying email: ", e);
            throw new ServerErrorException("Failed to verify email");
        }
    }
    
    /**
     * Verify user mobile
     */
    @PostMapping("/{userId}/verify-mobile")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> verifyMobile(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Verifying mobile for user: {}", userId);
        
        try {
            userService.verifyMobile(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Mobile verified successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error verifying mobile: ", e);
            throw new ServerErrorException("Failed to verify mobile");
        }
    }
    
    // ===== ADMIN MANAGEMENT ENDPOINTS =====
    
    /**
     * Activate user (Admin only)
     */
    @PostMapping("/{userId}/activate")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<UserDTO>> activateUser(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Activating user: {}", userId);
        
        try {
            UserDTO activatedUser = userService.activateUser(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User activated successfully", activatedUser)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error activating user: ", e);
            throw new ServerErrorException("Failed to activate user");
        }
    }
    
    /**
     * Deactivate user (Admin only)
     */
    @PostMapping("/{userId}/deactivate")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<UserDTO>> deactivateUser(
            @PathVariable String userId,
            @RequestParam(required = false) String reason,
            HttpServletRequest request) {
        
        logger.info("Deactivating user: {} with reason: {}", userId, reason);
        
        try {
            UserDTO deactivatedUser = userService.deactivateUser(userId, reason);
            return ResponseEntity.ok(
                responseBuilder.success("User deactivated successfully", deactivatedUser)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deactivating user: ", e);
            throw new ServerErrorException("Failed to deactivate user");
        }
    }
    
    /**
     * Unlock user account (Admin only)
     */
    @PostMapping("/{userId}/unlock")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<UserDTO>> unlockAccount(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Unlocking account for user: {}", userId);
        
        try {
            UserDTO unlockedUser = userService.unlockAccount(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Account unlocked successfully", unlockedUser)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error unlocking account: ", e);
            throw new ServerErrorException("Failed to unlock account");
        }
    }
    
    /**
     * Update user role (Admin only)
     */
    @PostMapping("/{userId}/role")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<UserDTO>> updateUserRole(
            @PathVariable String userId,
            @RequestParam String role,
            HttpServletRequest request) {
        
        logger.info("Updating role for user: {} to: {}", userId, role);
        
        try {
            UserDTO updatedUser = userService.updateUserRole(userId, role);
            return ResponseEntity.ok(
                responseBuilder.success("User role updated successfully", updatedUser)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating user role: ", e);
            throw new ServerErrorException("Failed to update user role");
        }
    }
    
    /**
     * Get project managers (for assignment dropdowns)
     */
    @GetMapping("/project-managers")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getProjectManagers(
            HttpServletRequest request) {
        
        logger.info("Fetching project managers");
        
        try {
            List<UserDTO> projectManagers = userService.getProjectManagers();
            return ResponseEntity.ok(
                responseBuilder.success("Project managers retrieved successfully", projectManagers)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project managers: ", e);
            throw new ServerErrorException("Failed to fetch project managers");
        }
    }
    
    // ===== UTILITY ENDPOINTS =====
    
    /**
     * Check email availability across both User and Stakeholder tables
     */
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @RequestParam @NotBlank String email,
            HttpServletRequest request) {
        
        logger.info("Checking email availability: {}", email);
        
        try {
            boolean available = userService.isEmailAvailable(email);
            return ResponseEntity.ok(
                responseBuilder.success("Email availability checked", available)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking email availability: ", e);
            throw new ServerErrorException("Failed to check email availability");
        }
    }
    
    /**
     * Check mobile availability
     */
    @GetMapping("/check-mobile")
    public ResponseEntity<ApiResponse<Boolean>> checkMobileAvailability(
            @RequestParam @NotBlank String mobile,
            HttpServletRequest request) {
        
        logger.info("Checking mobile availability: {}", mobile);
        
        try {
            boolean available = userService.isMobileAvailable(mobile);
            return ResponseEntity.ok(
                responseBuilder.success("Mobile availability checked", available)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking mobile availability: ", e);
            throw new ServerErrorException("Failed to check mobile availability");
        }
    }
    
    /**
     * Get available user roles
     */
    @GetMapping("/roles")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<List<String>>> getUserRoles(
            HttpServletRequest request) {
        
        logger.info("Fetching user roles");
        
        try {
            List<String> roles = userService.getUserRoles();
            return ResponseEntity.ok(
                responseBuilder.success("User roles retrieved successfully", roles)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user roles: ", e);
            throw new ServerErrorException("Failed to fetch user roles");
        }
    }
}