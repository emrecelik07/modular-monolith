package com.emrecelik07_burakh.gateway.repository;

import java.util.Collections;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import jakarta.ws.rs.core.Response;

import com.emrecelik07_burakh.gateway.config.KeycloakAdminConfig;
import com.emrecelik07_burakh.gateway.constants.KeycloakConstants;
import com.emrecelik07_burakh.gateway.exception.AuthenticationException;
import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;
import com.emrecelik07_burakh.gateway.exception.InvalidTokenException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Repository
@RequiredArgsConstructor
public class KeycloakRepository {

    private final Keycloak keycloak;
    private final KeycloakAdminConfig keycloakAdminConfig;
    private final RestTemplate restTemplate;

    public KeycloakTokenResponse login(LoginRequest request) {
        try {
            // Create headers and body for login POST request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", keycloakAdminConfig.getClientId());
            body.add("client_secret", keycloakAdminConfig.getClientSecret());
            body.add("grant_type", "password");
            body.add("username", request.getUsername());
            body.add("password", request.getPassword());

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

            String tokenUrl = KeycloakConstants.getTokenUrl(keycloakAdminConfig.getServerUrl(),
                    keycloakAdminConfig.getRealm());

            // Receive response
            ResponseEntity<KeycloakTokenResponse> response = restTemplate.postForEntity(tokenUrl, entity,
                    KeycloakTokenResponse.class);

            return response.getBody();

        } catch (HttpClientErrorException.Unauthorized e) {
            String responseBody = e.getResponseBodyAsString();

            // Keycloak returns this when a required action (VERIFY_EMAIL) blocks password grant login.
            if (responseBody != null
                    && (responseBody.contains("Account is not fully set up")
                            || responseBody.contains("not fully set up"))) {
                log.warn("Login blocked for user: {} because email is not verified", request.getUsername());
                throw new AuthenticationException("Email is not verified. Please verify your email first.");
            }

            log.warn("Login failed for user: {} due to invalid credentials", request.getUsername());
            throw new AuthenticationException("Incorrect username or password");
        } catch (Exception e) {
            log.error("Login failed for user: {}", request.getUsername(), e);
            throw new RuntimeException("Login failed");
        }

    }

    public String createKeycloakUser(RegisterRequest request) {

        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setRequiredActions(Collections.singletonList("VERIFY_EMAIL"));

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.password());
        credential.setTemporary(false);

        user.setCredentials(Collections.singletonList(credential));

        Response response = keycloak.realm(keycloakAdminConfig.getRealm()).users()
                .create(user);

        // Step 3: Check the response, rollback if != 201
        if (response.getStatus() != 201) {
            log.error("Failed to create user in Keycloak: {}. Status: {}", request.username(),
                    response.getStatus());
            response.close();
            throw new RuntimeException("Failed to create user in Keycloak. Status: " + response.getStatus());
        }

        return CreatedResponseUtil.getCreatedId(response);
    }

    public void sendVerificationEmail(String keycloakUserId) {
        keycloak
                .realm(keycloakAdminConfig.getRealm())
                .users()
                .get(keycloakUserId)
                .executeActionsEmail(Collections.singletonList("VERIFY_EMAIL"));

        log.info("Verification email sent for Keycloak user ID: {}", keycloakUserId);
    }

    public KeycloakTokenResponse refreshToken(String refreshToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "refresh_token");
            body.add("refresh_token", refreshToken);
            body.add("client_id", keycloakAdminConfig.getClientId());
            body.add("client_secret", keycloakAdminConfig.getClientSecret());

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);
            String tokenUrl = KeycloakConstants.getTokenUrl(
                    keycloakAdminConfig.getServerUrl(),
                    keycloakAdminConfig.getRealm());

            ResponseEntity<KeycloakTokenResponse> response = restTemplate.postForEntity(tokenUrl, entity,
                    KeycloakTokenResponse.class);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("Token refresh failed due to client error: {} - {}", e.getStatusCode(), e.getMessage());
            throw new InvalidTokenException("Invalid or expired refresh token");
        } catch (Exception e) {
            log.error("Token refresh failed due to an unexpected error", e);
            throw new RuntimeException("Token refresh failed");
        }
    }

    public void logout(LogoutRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", keycloakAdminConfig.getClientId());
            body.add("client_secret", keycloakAdminConfig.getClientSecret());
            body.add("refresh_token", request.getRefreshToken());

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);
            String logoutUrl = KeycloakConstants.getLogoutUrl(keycloakAdminConfig.getServerUrl(),
                    keycloakAdminConfig.getRealm());

            restTemplate.postForEntity(logoutUrl, entity, Void.class);
            log.info("User logged out successfully");
        } catch (Exception e) {
            log.error("Logout failed", e);
            throw new RuntimeException("Logout failed");
        }
    }

    public boolean verifyPassword(String username, String password) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", keycloakAdminConfig.getClientId());
            body.add("client_secret", keycloakAdminConfig.getClientSecret());
            body.add("grant_type", "password");
            body.add("username", username);
            body.add("password", password);

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

            String tokenUrl = KeycloakConstants.getTokenUrl(
                    keycloakAdminConfig.getServerUrl(),
                    keycloakAdminConfig.getRealm());

            // Try to authenticate with old password
            restTemplate.postForEntity(tokenUrl, entity, KeycloakTokenResponse.class);

            log.info("Old password verified successfully for user: {}", username);

            return true;

        } catch (Exception e) {
            log.error("Old password verification failed for user: {}", username, e);
            return false;
        }
    }

    public void updatePassword(String keycloakUserId, String newPassword) {

        CredentialRepresentation newCredential = new CredentialRepresentation();
        newCredential.setType(CredentialRepresentation.PASSWORD);
        newCredential.setValue(newPassword);
        newCredential.setTemporary(false);

        keycloak
                .realm(keycloakAdminConfig.getRealm())
                .users()
                .get(keycloakUserId)
                .resetPassword(newCredential);
    }

    public void deleteUserByKeycloakId(String keycloakUserId) {
        try {
            keycloak.realm(keycloakAdminConfig.getRealm()).users().get(keycloakUserId).remove();
            log.info("Successfully deleted Keycloak user with ID: {}", keycloakUserId);
        } catch (Exception e) {
            log.error("Failed to delete Keycloak user with ID: {}", keycloakUserId, e);
        }
    }

}
