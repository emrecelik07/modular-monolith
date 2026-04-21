package com.emrecelik07_burakh.gateway.service.impl;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emrecelik07_burakh.common.event.UserRegisteredEvent;
import com.emrecelik07_burakh.gateway.client.BankingServiceClient;
import com.emrecelik07_burakh.gateway.exception.AuthenticationException;
import com.emrecelik07_burakh.gateway.mapper.UserMapper;
import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.UpdatePasswordRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;
import com.emrecelik07_burakh.gateway.model.entity.User;
import com.emrecelik07_burakh.gateway.repository.KeycloakRepository;
import com.emrecelik07_burakh.gateway.service.IdentityService;
import com.emrecelik07_burakh.gateway.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityServiceImpl implements IdentityService {

    private final UserService userService;
    private final KeycloakRepository keycloakRepository;
    private final BankingServiceClient bankingServiceClient;
    private final ApplicationEventPublisher eventPublisher;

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

            // Step 1: Create the user in our identity database
            try {

                userService.createUser(UserMapper.toCreateUserRequest(request, keycloakUserId));

                // Step 2: Create the banking customer profile via HTTP
                bankingServiceClient.createCustomer(
                        keycloakUserId,
                        request.firstName() + " " + request.lastName(),
                        request.email(),
                        request.phoneNumber()
                );

                // Step 3: Publish registration event (consumed locally if notification runs here)
                eventPublisher.publishEvent(new UserRegisteredEvent(
                        keycloakUserId,
                        request.username(),
                        request.email(),
                        request.firstName() + " " + request.lastName(),
                        LocalDateTime.now()));

                // Registration should remain successful even if mail delivery fails temporarily.
                try {
                    keycloakRepository.sendVerificationEmail(keycloakUserId);
                } catch (Exception mailException) {
                    log.warn("User registered but verification email could not be sent for user: {}",
                            request.username(), mailException);
                }

            } catch (Exception dbException) {
                // Compensating transaction: Delete the Keycloak user if database save fails
                log.error("Database save failed. Rolling back Keycloak user: {}", keycloakUserId, dbException);
                try {
                    keycloakRepository.deleteUserByKeycloakId(keycloakUserId);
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
                    keycloakRepository.deleteUserByKeycloakId(keycloakUserId);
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
    public void resendVerificationEmail(String email) {
        try {
            User user = userService.getUserEntityByEmail(email);
            keycloakRepository.sendVerificationEmail(user.getKeycloakUserId());
        } catch (Exception e) {
            // Generic response is returned by controller to avoid account enumeration.
            log.warn("Resend verification request handled without email delivery for: {}", email);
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
        // Validate that old and new passwords are different
        if (request.oldPassword().equals(request.newPassword())) {
            throw new IllegalArgumentException("New password must be different from the current password");
        }

        // Step 1: Get user from local database (no Keycloak permission needed!)
        User user = userService.getUserEntityByKeycloakId(keycloakUserId);

        log.info("Found user: {}", user.getUsername());

        // Step 2: Verify the old password is correct by attempting to authenticate
        if (!keycloakRepository.verifyPassword(user.getUsername(), request.oldPassword())) {
            log.warn("Password verification failed for user: {}", user.getUsername());
            throw new AuthenticationException("Current password is incorrect");
        }

        // Step 3: Update to the new password
        try {
            keycloakRepository.updatePassword(keycloakUserId, request.newPassword());
            log.info("Password updated successfully for user: {}", user.getUsername());
        } catch (Exception e) {
            log.error("Failed to update password for user: {}", user.getUsername(), e);
            throw new RuntimeException("Failed to update password. Please try again later.", e);
        }
    }
}
