package com.emrecelik07_burakh.gateway.service;

import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.UpdatePasswordRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;

public interface IdentityService {

    KeycloakTokenResponse login(LoginRequest request);

    void register(RegisterRequest request);

    void resendVerificationEmail(String email);

    KeycloakTokenResponse refreshToken(String refreshToken);

    void logout(LogoutRequest request);

    void updatePassword(String keycloakUserId, UpdatePasswordRequest request);
}
