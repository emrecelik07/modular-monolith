package com.emrecelik07_burakh.banking.util;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Utility to extract user identity from the JWT in the current security context.
 */
public class SecurityUtils {

    private SecurityUtils() {}

    /**
     * Returns the Keycloak user ID (the 'sub' claim) from the current JWT.
     */
    public static String getCurrentKeycloakUserId() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return jwt.getSubject();
    }
}
