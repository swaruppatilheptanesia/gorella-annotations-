package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.PasswordResetRequest;
import com.heptanesia.gorealla.dto.UserDTO;
import com.heptanesia.gorealla.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface UserService {
 
 // ===== EXISTING METHODS (keep as they are) =====
 // User CRUD operations
 UserDTO createUser(UserDTO userDTO);
 UserDTO updateUser(String userId, UserDTO userDTO);
 UserDTO getUserById(String userId);
 UserDTO getUserByMobile(String mobile);
 UserDTO getUserByEmail(String email);
 void deleteUser(String userId);
 
 // User search and listing  
 Page<UserDTO> getAllUsers(Pageable pageable);
 
 // Role management
 UserDTO updateUserRole(String userId, String newRole);
 List<UserDTO> getProjectManagers();
 
 // Profile management
 UserDTO updateProfile(String userId, UserDTO profileData);
 UserDTO updateProfilePicture(String userId, String profilePictureUrl);
 UserDTO updateUserPreferences(String userId, String preferences);
 
 // Password management
 void changePassword(String userId, String oldPassword, String newPassword);
 void resetPassword(String mobile, String newPassword);
 
 // Account verification
 UserDTO activateUser(String userId);
 UserDTO unlockAccount(String userId);
 
 // Utility methods
 boolean isEmailAvailable(String email);
 boolean isMobileAvailable(String mobile);
 User getUserEntityById(String userId);
 
 // ===== MISSING METHODS TO ADD =====
 
 // User search and listing (missing pageable versions)
 Page<UserDTO> getUsersByRole(String role, Pageable pageable);
 Page<UserDTO> getUsersByStatus(String status, Pageable pageable);
 Page<UserDTO> searchUsers(String searchTerm, Pageable pageable);
 
 // Non-pageable search (for simple lists)
 List<UserDTO> searchUsers(String searchTerm);
 
 // User status management (missing methods)
 UserDTO suspendUser(String userId, String reason);
 UserDTO deactivateUser(String userId, String reason); // Add reason parameter
 
 // OTP management (fix method signatures)
 String generateOTP(String userId); // Single parameter version for UserServiceImpl
 void generateOTP(String mobile, String purpose); // Two parameter version for interface
 boolean verifyOTP(String mobile, String otp);
 void clearOTP(String userId);
 
 // Account verification (fix method signatures)
 void verifyEmail(String userId); // Single parameter version for UserServiceImpl
 void verifyEmail(String userId, String verificationCode); // Two parameter version for interface
 void verifyMobile(String userId); // Single parameter version for UserServiceImpl  
 void verifyMobile(String userId, String otp); // Two parameter version for interface
 
 // Utility methods (missing)
 void updateLastLogin(String userId);
 List<String> getUserRoles(); // Add this method for UserController
 void resetPassword(PasswordResetRequest request);
}