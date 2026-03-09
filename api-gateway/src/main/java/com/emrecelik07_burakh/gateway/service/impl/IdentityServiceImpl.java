package com.emrecelik07_burakh.gateway.service.impl;

import java.util.Collections;

import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.emrecelik07_burakh.gateway.config.KeycloakAdminConfig;
import com.emrecelik07_burakh.gateway.constants.KeycloakConstants;
import com.emrecelik07_burakh.gateway.mapper.UserMapper;
import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.UpdatePasswordRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;
import com.emrecelik07_burakh.gateway.repository.KeycloakRepository;
import com.emrecelik07_burakh.gateway.service.IdentityService;
import com.emrecelik07_burakh.gateway.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityServiceImpl implements IdentityService {

    private final UserService userService;
    private final KeycloakRepository keycloakRepository;

    @Override
    public KeycloakTokenResponse login(LoginRequest request) {
        return keycloakRepository.login(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {

        String keycloakUserId = null;

        try {

            keycloakUserId = keycloakRepository.createKeycloakUser(request);

            // Step 5: Create the user in our database with the received Keycloak id
            try {

                userService.createUser(UserMapper.toCreateUserRequest(request, keycloakUserId));

            } catch (Exception dbException) {
                // Compensating transaction: Delete the Keycloak user if database save fails
                log.error("Database save failed. Rolling back Keycloak user: {}", keycloakUserId, dbException);
                try {
                    keycloakRepository.deleteUser(keycloakUserId);
                    log.info("Successfully deleted Keycloak user: {}", keycloakUserId);

                } catch (Exception deleteException) {

                    log.error("Failed to delete Keycloak user during rollback: {}", keycloakUserId, deleteException);
                }
                throw new RuntimeException("Failed to create user in database: " + dbException.getMessage(),
                        dbException);
            }

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error occurred while creating user: {}. Transaction will be rolled back.",
                    request.username(), e);

            // If Keycloak user was created, try to delete it
            if (keycloakUserId != null) {
                try {
                    keycloakRepository.deleteUser(keycloakUserId);
                    log.info("Successfully deleted Keycloak user during error handling: {}", keycloakUserId);
                } catch (Exception deleteException) {
                    log.error("Failed to delete Keycloak user during error handling: {}", keycloakUserId,
                            deleteException);
                }
            }

            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    @Override
    public KeycloakTokenResponse refreshToken(String refreshToken) {

        return keycloakRepository.refreshToken(refreshToken);
    
    }

    @Override
    public void logout(LogoutRequest request) {
        keycloakRepository.logout(request);
    }

    @Override
    public void updatePassword(String keycloakUserId, UpdatePasswordRequest request) {
        // Step 1: Check if user exists in Keycloak
        UserRepresentation user = keycloakRepository.getUserById(keycloakUserId);

        if (user == null) {
            log.error("User not found in Keycloak with ID: {}", keycloakUserId);
            throw new RuntimeException("User not found");
        }

        log.info("Found user in Keycloak: {}", user.getUsername());

        // Step 2: Verify the old password is correct by attempting to login
        if (!keycloakRepository.verifyPassword(user.getUsername(), request.oldPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Step 3: Update to the new password
        keycloakRepository.updatePassword(keycloakUserId, request.newPassword());

        log.info("Password updated successfully for user: {}", user.getUsername());
    }
}
