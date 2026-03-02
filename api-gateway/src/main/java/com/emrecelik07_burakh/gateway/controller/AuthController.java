package com.emrecelik07_burakh.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RefreshTokenRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.TokenResponse;
import com.emrecelik07_burakh.gateway.service.IdentityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication and registration endpoints")
public class AuthController {
    private final IdentityService identityService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Create a new user account")
    @SecurityRequirements // No auth required for registration
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        identityService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and get access token")
    @SecurityRequirements // No auth required for login
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse tokenResponse = identityService.login(request);

        return ResponseEntity.ok(tokenResponse);
    }

    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Invalidate user session and token")
    @SecurityRequirements // No auth required for logout
    public ResponseEntity<String> logout(@Valid @RequestBody LogoutRequest request) {
        identityService.logout(request);

        return ResponseEntity.ok("User logged out successfully");
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            TokenResponse tokens = identityService.refreshToken(request.refreshToken());
            return ResponseEntity.ok(tokens);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired refresh token");
        }
    }
}
