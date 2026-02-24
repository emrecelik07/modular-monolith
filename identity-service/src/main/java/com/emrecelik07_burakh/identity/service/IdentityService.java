package com.emrecelik07_burakh.identity.service;

import com.emrecelik07_burakh.identity.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.identity.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.identity.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.identity.model.dto.response.TokenResponse;

public interface IdentityService {

    TokenResponse login(LoginRequest request);

    void register(RegisterRequest request);

    void logout(LogoutRequest request);
}
