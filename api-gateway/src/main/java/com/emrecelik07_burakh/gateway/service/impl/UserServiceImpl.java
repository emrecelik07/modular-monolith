package com.emrecelik07_burakh.gateway.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final KeycloakRepository keycloakRepository;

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
    @Transactional
    public void deleteUser(String keycloakUserId) {
        User user = userRepository.findByKeycloakUserId(keycloakUserId);
        
        if (user == null) {
            log.warn("User not found for Keycloak ID: {}", keycloakUserId);
            throw new UserNotFoundException("User not found with Keycloak ID: " + keycloakUserId);
        }
        
        try {
            // Step 1: Delete from local database first
            userRepository.deleteByKeycloakUserId(keycloakUserId);
            
            // Step 2: Verify deletion was successful
            User deletedUser = userRepository.findByKeycloakUserId(keycloakUserId);
            if (deletedUser != null) {
                log.error("Failed to delete user from database with Keycloak ID: {}", keycloakUserId);
                throw new RuntimeException("Failed to delete user from database");
            }
            
            log.info("User deleted successfully from database with Keycloak ID: {}", keycloakUserId);
            
            // Step 3: Delete from Keycloak after successful database deletion
            keycloakRepository.deleteUserByKeycloakId(keycloakUserId);
            
        } catch (UserNotFoundException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("Error deleting user with Keycloak ID: {}", keycloakUserId, e);
            throw new RuntimeException("Failed to delete user: " + e.getMessage(), e);
        }
    }

}
