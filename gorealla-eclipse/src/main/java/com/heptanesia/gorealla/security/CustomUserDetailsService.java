package com.heptanesia.gorealla.security;

import com.heptanesia.gorealla.model.User;
import com.heptanesia.gorealla.model.sales.ExternalPeople;
import com.heptanesia.gorealla.model.Stakeholders;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.repository.ExternalPeopleRepository;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private ExternalPeopleRepository externalPeopleRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Loading user by username: {}", username);
        
        // Try to find internal user first (by mobile then email)
        User user = userRepository.findByMobileAndActiveFlag(username, true)
                .orElse(userRepository.findByEmailAndActiveFlag(username, true).orElse(null));
        
        if (user != null) {
            logger.debug("Internal user found: {}", user.getShortName());
            validateUserAccount(user);
            return CustomUserPrincipal.createFromUser(user);
        }
        
        // Try to find stakeholder (by phone then email)
        Stakeholders stakeholder = stakeholdersRepository.findByPhoneAndActiveFlag(username, true)
                .orElse(stakeholdersRepository.findByEmailAndActiveFlag(username, true).orElse(null));
        
        if (stakeholder != null) {
            logger.debug("Stakeholder found: {}", stakeholder.getCompanyName());
            validateStakeholderAccount(stakeholder);
            return CustomUserPrincipal.createFromStakeholder(stakeholder);
        }
        
        ExternalPeople externalPerson = externalPeopleRepository.findByMobileAndActiveFlag(username, true)
                .orElse(externalPeopleRepository.findByEmailAndActiveFlag(username, true).orElse(null));

        if (externalPerson != null) {
            logger.debug("External person found: {}", externalPerson.getFullName());
            validateExternalPersonAccount(externalPerson);
            return CustomUserPrincipal.createFromExternalPerson(externalPerson);
        }
        
        throw new UsernameNotFoundException("User not found with mobile/email: " + username);
    }
    
    @Transactional(readOnly = true)
    public UserDetails loadUserById(String userId) {
        logger.debug("Loading user by ID: {}", userId);
        
        // Try internal user first
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getActiveFlag()) {
            validateUserAccount(user);
            return CustomUserPrincipal.createFromUser(user);
        }
        
        // Try stakeholder
        Stakeholders stakeholder = stakeholdersRepository.findById(userId).orElse(null);
        if (stakeholder != null && stakeholder.getActiveFlag()) {
            validateStakeholderAccount(stakeholder);
            return CustomUserPrincipal.createFromStakeholder(stakeholder);
        }
        
        ExternalPeople externalPerson = externalPeopleRepository.findById(userId).orElse(null);
        if (externalPerson != null && externalPerson.getActiveFlag()) {
            validateExternalPersonAccount(externalPerson);
            return CustomUserPrincipal.createFromExternalPerson(externalPerson);
        }
        
        throw new UsernameNotFoundException("User not found with id: " + userId);
    }
    
    @Transactional(readOnly = true)
    public UserDetails loadStakeholderByEmailOrPhone(String emailOrPhone) {
        logger.debug("Loading stakeholder by email/phone: {}", emailOrPhone);
        
        Stakeholders stakeholder = stakeholdersRepository.findByEmailAndActiveFlag(emailOrPhone, true)
                .orElse(stakeholdersRepository.findByPhoneAndActiveFlag(emailOrPhone, true).orElse(null));
        
        if (stakeholder == null) {
            throw new UsernameNotFoundException("Stakeholder not found with email/phone: " + emailOrPhone);
        }
        
        validateStakeholderAccount(stakeholder);
        return CustomUserPrincipal.createFromStakeholder(stakeholder);
    }
    
    private void validateUserAccount(User user) {
        if (!user.getActiveFlag()) {
            throw new UsernameNotFoundException("User account is deactivated");
        }
        
        if (!user.isAccountActive()) {
            if (user.getIsAccountLocked()) {
                if (user.isAccountLockExpired()) {
                    // Account lock expired, will be unlocked in service
                    return;
                } else {
                    throw new UsernameNotFoundException("Account is locked. Please try again later.");
                }
            } else {
                throw new UsernameNotFoundException("Account is " + user.getUserStatus().toLowerCase());
            }
        }
    }
    
    private void validateStakeholderAccount(Stakeholders stakeholder) {
        if (!stakeholder.getActiveFlag()) {
            throw new UsernameNotFoundException("Stakeholder account is deactivated");
        }
        
        if (!stakeholder.isAccountActive()) {
            if (stakeholder.getIsAccountLocked()) {
                if (stakeholder.isAccountLockExpired()) {
                    // Account lock expired, will be unlocked in service
                    return;
                } else {
                    throw new UsernameNotFoundException("Account is locked. Please try again later.");
                }
            } else {
                throw new UsernameNotFoundException("Account is " + stakeholder.getUserStatus().toLowerCase());
            }
        }
    }
    
    private void validateExternalPersonAccount(ExternalPeople externalPerson) {
        if (!externalPerson.getActiveFlag()) {
            throw new UsernameNotFoundException("External person account is deactivated");
        }
        
        if (!externalPerson.isAccountActive()) {
            if (externalPerson.getIsAccountLocked()) {
                if (externalPerson.isAccountLockExpired()) {
                    // Account lock expired, will be unlocked in service
                    return;
                } else {
                    throw new UsernameNotFoundException("Account is locked. Please try again later.");
                }
            } else {
                throw new UsernameNotFoundException("Account is " + externalPerson.getPersonStatus().toLowerCase());
            }
        }
    }
}