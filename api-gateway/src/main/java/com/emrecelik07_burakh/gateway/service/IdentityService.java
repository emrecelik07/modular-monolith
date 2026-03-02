package com.emrecelik07_burakh.gateway.service;

import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.TokenResponse;

public interface IdentityService {

    TokenResponse login(LoginRequest request);

    void register(RegisterRequest request);

    TokenResponse refreshToken(String refreshToken);

    void logout(LogoutRequest request);
}
