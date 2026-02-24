package com.emrecelik07_burakh.identity.controller;

import org.apache.hc.core5.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emrecelik07_burakh.identity.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.identity.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.identity.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.identity.model.dto.response.TokenResponse;
import com.emrecelik07_burakh.identity.service.IdentityService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IdentityService identityService;

    @PostMapping("/api/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        identityService.register(request);

        return ResponseEntity.status(HttpStatus.SC_CREATED).body("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse tokenResponse = identityService.login(request);

        return ResponseEntity.ok(tokenResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@Valid @RequestBody LogoutRequest request) {
        identityService.logout(request);

        return ResponseEntity.ok("User logged out successfully");
    }
}
