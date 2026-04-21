package com.emrecelik07_burakh.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.LogoutRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.ResendVerificationRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.UpdatePasswordRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.LoginResponse;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;
import com.emrecelik07_burakh.gateway.service.IdentityService;
import com.emrecelik07_burakh.gateway.util.CookieUtil;
import com.emrecelik07_burakh.gateway.exception.InvalidTokenException;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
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
    @RateLimiter(name = "authRateLimiter")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {

        identityService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    @PostMapping("/verify")
    @Operation(summary = "Resend email verification", description = "Resend verification email if account exists")
    @SecurityRequirements // No auth required for resend
    @RateLimiter(name = "authRateLimiter")
    public ResponseEntity<String> resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        identityService.resendVerificationEmail(request.email());

        return ResponseEntity.ok("If the account exists, verification email has been sent.");
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and get access token")
    @SecurityRequirements // No auth required for login
    @RateLimiter(name = "authRateLimiter")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        KeycloakTokenResponse tokenResponse = identityService.login(request);

        // Set refresh token in HttpOnly cookie
        Cookie refreshCookie = CookieUtil.getRefreshedCookie(tokenResponse.getRefreshToken(), tokenResponse.getRefreshExpiresIn());

        response.addCookie(refreshCookie);

        // Return only access token in response body
        LoginResponse loginResponse = new LoginResponse(
                tokenResponse.getAccessToken(),
                tokenResponse.getExpiresIn(),
                tokenResponse.getTokenType());

        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Invalidate user session and token")
    @SecurityRequirements // No auth required for logout
    public ResponseEntity<String> logout(@CookieValue(name = "REFRESH_TOKEN", required = false) String refreshToken,
            HttpServletResponse response) {

        // Clear the refresh token cookie
        Cookie expiredCookie = CookieUtil.getExpiredCookie();
        response.addCookie(expiredCookie);

        // Logout from Keycloak if refresh token exists
        if (refreshToken != null) {
            LogoutRequest logoutRequest = new LogoutRequest();
            logoutRequest.setRefreshToken(refreshToken);
            identityService.logout(logoutRequest);
        }

        return ResponseEntity.ok("User logged out successfully");
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Get new access token using refresh token from cookie")
    @SecurityRequirements // No auth required for refresh token
    @RateLimiter(name = "authRateLimiter")
    public ResponseEntity<?> refreshToken(@CookieValue(name = "REFRESH_TOKEN", required = false) String refreshToken,
            HttpServletResponse response) {

        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No refresh token found");
        }

        try {
            KeycloakTokenResponse tokens = identityService.refreshToken(refreshToken);

            // Rotate refresh token - set new one in cookie
            Cookie newRefreshCookie = CookieUtil.getRefreshedCookie(tokens.getRefreshToken(), tokens.getRefreshExpiresIn());
            response.addCookie(newRefreshCookie);

            // Return only new access token
            LoginResponse loginResponse = new LoginResponse(
                    tokens.getAccessToken(),
                    tokens.getExpiresIn(),
                    tokens.getTokenType());

            return ResponseEntity.ok(loginResponse);

        } catch (InvalidTokenException e) {
            // Token was revoked (rotation failure) or expired. Clear cookie to logout completely.
            Cookie expiredCookie = CookieUtil.getExpiredCookie();
            response.addCookie(expiredCookie);

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired refresh token. Please log in again.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred while refreshing the token");
        }
    }

    @PutMapping("/password")
    @Operation(summary = "Update password",
        description = "Update user's password (requires authentication)")
    @RateLimiter(name = "authRateLimiter")
    public ResponseEntity<String> updatePassword(
            @Valid @RequestBody UpdatePasswordRequest request,
            @AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal) {

        String keycloakUserId = principal.getAttribute("sub"); // Get keycloak user ID from token

        identityService.updatePassword(keycloakUserId, request);

        return ResponseEntity.ok("Password updated successfully");
    }

}
