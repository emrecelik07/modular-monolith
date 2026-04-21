package com.emrecelik07_burakh.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

                http
                                // TODO: PRODUCTION - Consider enabling CSRF for cookie-based endpoints
                                // (/refresh)
                                .csrf(csrf -> csrf.disable())
                                .authorizeHttpRequests(auth -> auth
                                                // TODO: PRODUCTION - Consider removing Swagger endpoints from public access
                                                .requestMatchers(
                                                                "/api/auth/register",
                                                                "/api/auth/verify",
                                                                "/api/auth/login",
                                                                "/api/auth/refresh",
                                                                "/api/auth/logout",
                                                                "/swagger-ui/**",
                                                                "/v3/api-docs/**",
                                                                "/swagger-ui.html"
                                                        )
                                                .permitAll()
                                                .anyRequest().authenticated())
                                // MODE 1: Validates JWT tokens from Authorization header (for APIs)
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .opaqueToken(Customizer.withDefaults()));
                                // MODE 2: Enables browser-based login flow (Hybrid)
                                // TODO: PRODUCTION - Consider removing formLogin and oauth2Login for pure API gateway (?)
                                // .oauth2Login(Customizer.withDefaults());

                return http.build();
        }
}
