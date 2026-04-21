package com.emrecelik07_burakh.gateway.service.impl;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emrecelik07_burakh.gateway.client.BankingServiceClient;
import com.emrecelik07_burakh.common.event.UserDeletedEvent;
import com.emrecelik07_burakh.gateway.exception.UserNotFoundException;
import com.emrecelik07_burakh.gateway.mapper.UserMapper;
import com.emrecelik07_burakh.gateway.model.dto.user.CreateUserRequest;
import com.emrecelik07_burakh.gateway.model.dto.user.GetUserResponse;
import com.emrecelik07_burakh.gateway.model.entity.User;
import com.emrecelik07_burakh.gateway.repository.KeycloakRepository;
import com.emrecelik07_burakh.gateway.repository.UserRepository;
import com.emrecelik07_burakh.gateway.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final KeycloakRepository keycloakRepository;
    private final BankingServiceClient bankingServiceClient;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void createUser(CreateUserRequest request) {
        // Map request to user entity
        User user = UserMapper.toUser(request);

        // Save user to database
        userRepository.save(user);
        
        log.info("User created successfully with ID: {} and Keycloak ID: {}", user.getId(), user.getKeycloakUserId());
    }

    @Override
    public GetUserResponse getUserByKeycloakUserId(String keycloakUserId) {
        
        User user = getUserEntityByKeycloakId(keycloakUserId);
        
        return UserMapper.toGetUserResponse(user);
    }

    @Override
    public User getUserEntityByKeycloakId(String keycloakUserId) {
        User user = userRepository.findByKeycloakUserId(keycloakUserId);
        
        if (user == null) {
            log.warn("User not found for Keycloak ID: {}", keycloakUserId);
            throw new UserNotFoundException("User not found with Keycloak ID: " + keycloakUserId);
        }
        
        return user;
    }

    @Override
    public User getUserEntityByEmail(String email) {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            log.warn("User not found for email: {}", email);
            throw new UserNotFoundException("User not found with email: " + email);
        }

        return user;
    }

    @Override
    @Transactional
    public void deleteUser(String keycloakUserId) {
        User user = userRepository.findByKeycloakUserId(keycloakUserId);
        
        if (user == null) {
            log.warn("User not found for Keycloak ID: {}", keycloakUserId);
            throw new UserNotFoundException("User not found with Keycloak ID: " + keycloakUserId);
        }
        
        try {
            // Step 1: Deactivate banking customer via HTTP (soft-close — refuses if non-zero balance)
            bankingServiceClient.deactivateCustomer(keycloakUserId);
            log.info("Banking customer deactivated for Keycloak ID: {}", keycloakUserId);

            // Step 2: Delete from local database
            userRepository.deleteByKeycloakUserId(keycloakUserId);
            
            // Step 3: Verify deletion was successful
            User deletedUser = userRepository.findByKeycloakUserId(keycloakUserId);
            if (deletedUser != null) {
                log.error("Failed to delete user from database with Keycloak ID: {}", keycloakUserId);
                throw new RuntimeException("Failed to delete user from database");
            }
            
            log.info("User deleted successfully from database with Keycloak ID: {}", keycloakUserId);
            
            // Step 4: Delete from Keycloak after successful database deletion
            keycloakRepository.deleteUserByKeycloakId(keycloakUserId);

            // Step 5: Publish deletion event
            eventPublisher.publishEvent(new UserDeletedEvent(
                    keycloakUserId,
                    user.getUsername(),
                    LocalDateTime.now()));
            
        } catch (UserNotFoundException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("Error deleting user with Keycloak ID: {}", keycloakUserId, e);
            throw new RuntimeException("Failed to delete user: " + e.getMessage(), e);
        }
    }

}
