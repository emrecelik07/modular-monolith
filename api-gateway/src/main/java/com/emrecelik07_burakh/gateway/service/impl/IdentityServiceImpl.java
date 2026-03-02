package com.emrecelik07_burakh.gateway.service.impl;

import java.util.Collections;

import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import jakarta.servlet.http.Cookie;
import jakarta.ws.rs.core.Response;

import com.emrecelik07_burakh.gateway.config.KeycloakAdminConfig;
import com.emrecelik07_burakh.gateway.constants.KeycloakConstants;
import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;
import com.emrecelik07_burakh.gateway.service.IdentityService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityServiceImpl implements IdentityService {

    private final KeycloakAdminConfig keycloakAdminConfig;
    private final RestTemplate restTemplate;

    @Override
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

        } catch (Exception e) {
            log.error("Login failed for user: {}", request.getUsername(), e);
            throw new RuntimeException("Login failed");
        }
    }

    @Override
    public void register(RegisterRequest request) {

        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(true);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getPassword());
        credential.setTemporary(false);

        user.setCredentials(Collections.singletonList(credential));

        try (Response response = keycloakAdminConfig.keycloak().realm(keycloakAdminConfig.getRealm()).users()
                .create(user)) {

            switch (response.getStatus()) {
                case 201:
                    log.info("User created successfully: {}", request.getUsername());
                    break;
                case 409:
                    log.warn("User already exists: {}", request.getUsername());
                    throw new RuntimeException("User already exists: " + request.getUsername());
                default:
                    log.error("Failed to create user: {}. Status: {}", request.getUsername(), response.getStatus());
                    throw new RuntimeException("Failed to create user. Status: " + response.getStatus());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("An unexpected error occurred while creating user: {}", request.getUsername(), e);
            throw new RuntimeException("Failed to create user", e);
        }
    }

    @Override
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
        } catch (Exception e) {
            log.error("Token refresh failed", e);
            throw new RuntimeException("Token refresh failed");
        }
    }

    @Override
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
}
