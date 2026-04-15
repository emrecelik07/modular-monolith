package com.emrecelik07_burakh.gateway.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.emrecelik07_burakh.gateway.client.BankingServiceClient;
import com.emrecelik07_burakh.gateway.model.dto.request.LoginRequest;
import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.response.KeycloakTokenResponse;
import com.emrecelik07_burakh.gateway.repository.KeycloakRepository;
import com.emrecelik07_burakh.gateway.service.UserService;

@ExtendWith(MockitoExtension.class)
class IdentityServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private KeycloakRepository keycloakRepository;

    @Mock
    private BankingServiceClient bankingServiceClient;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private IdentityServiceImpl identityService;

    private RegisterRequest validRegisterRequest;

    @BeforeEach
    void setUp() {
        validRegisterRequest = new RegisterRequest(
            "testuser",
            "test@example.com",
            "password123",
            "1234567890",
            "John",
            "Doe"
        );
    }

    @Test
    void testLogin_Success() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");
        
        KeycloakTokenResponse mockResponse = new KeycloakTokenResponse();
        mockResponse.setAccessToken("access_token");
        mockResponse.setExpiresIn(300);
        mockResponse.setRefreshExpiresIn(300);
        mockResponse.setRefreshToken("refresh_token");
        mockResponse.setTokenType("Bearer");
        mockResponse.setScope("scope");
        
        when(keycloakRepository.login(loginRequest)).thenReturn(mockResponse);

        KeycloakTokenResponse response = identityService.login(loginRequest);

        assertNotNull(response);
        assertEquals("access_token", response.getAccessToken());
        verify(keycloakRepository, times(1)).login(loginRequest);
    }

    @Test
    void testRegister_Success() {
        String mockKeycloakId = "mock-uuid-123";
        when(keycloakRepository.createKeycloakUser(any(RegisterRequest.class))).thenReturn(mockKeycloakId);
        
        assertDoesNotThrow(() -> identityService.register(validRegisterRequest));

        verify(keycloakRepository, times(1)).createKeycloakUser(validRegisterRequest);
        verify(userService, times(1)).createUser(any());
        verify(bankingServiceClient, times(1)).createCustomer(
            eq(mockKeycloakId), eq("John Doe"), eq("test@example.com"), eq("1234567890")
        );
        verify(eventPublisher, times(1)).publishEvent((Object) any());
    }

    @Test
    void testRegister_Rollback_On_Database_Failure() {
        String mockKeycloakId = "mock-uuid-123";
        when(keycloakRepository.createKeycloakUser(any(RegisterRequest.class))).thenReturn(mockKeycloakId);
        
        doThrow(new RuntimeException("Database error")).when(userService).createUser(any());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            identityService.register(validRegisterRequest);
        });

        assertTrue(thrown.getMessage().contains("Database error"));
        
        verify(keycloakRepository, times(1)).createKeycloakUser(validRegisterRequest);
        verify(keycloakRepository, times(1)).deleteUserByKeycloakId(mockKeycloakId);
        verify(bankingServiceClient, never()).createCustomer(any(), any(), any(), any());
    }
}
