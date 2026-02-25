package com.emrecelik07_burakh.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // POST istekleri atabilmek için CSRF'i kapatıyoruz
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // Şimdilik tüm isteklere açık hale getiriyoruz
                );
        return http.build();
    }
}