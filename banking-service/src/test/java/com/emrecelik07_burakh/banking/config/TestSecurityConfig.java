package com.emrecelik07_burakh.banking.config;

import java.time.Instant;
import java.util.Map;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/**
 * Provides a mock JwtDecoder so the system tests never reach Keycloak.
 * Every token string passed in the Authorization header is decoded into
 * a Jwt whose "sub" claim equals the token value itself — this lets the
 * test choose the keycloak-user-id simply by setting the Bearer token.
 */
@TestConfiguration
public class TestSecurityConfig {

    @Bean
    public JwtDecoder jwtDecoder() {
        return token -> new Jwt(
                token,
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "none"),
                Map.of("sub", token)   // token value == keycloak user id
        );
    }
}
