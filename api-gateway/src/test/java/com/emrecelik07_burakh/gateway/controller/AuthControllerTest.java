package com.emrecelik07_burakh.gateway.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.emrecelik07_burakh.gateway.exception.GlobalExceptionHandler;
import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;
import com.emrecelik07_burakh.gateway.service.IdentityService;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private IdentityService identityService;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Test
    void testRegister_Success() throws Exception {
        RegisterRequest request = new RegisterRequest(
            "testuser",
            "test@example.com",
            "password123",
            "1234567890",
            "John",
            "Doe"
        );

        doNothing().when(identityService).register(any(RegisterRequest.class));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully"));
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password");
        
        KeycloakTokenResponse tokenResponse = new KeycloakTokenResponse();
        tokenResponse.setAccessToken("access_token");
        tokenResponse.setExpiresIn(300);
        tokenResponse.setRefreshExpiresIn(300);
        tokenResponse.setRefreshToken("refresh_token");
        tokenResponse.setTokenType("Bearer");
        tokenResponse.setScope("scope");
        
        when(identityService.login(any(LoginRequest.class))).thenReturn(tokenResponse);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").value("access_token"))
                .andExpect(cookie().exists("REFRESH_TOKEN"))
                .andExpect(cookie().httpOnly("REFRESH_TOKEN", true));
    }
}
