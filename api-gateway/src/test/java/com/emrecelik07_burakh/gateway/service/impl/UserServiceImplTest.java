package com.emrecelik07_burakh.gateway.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.emrecelik07_burakh.gateway.client.BankingServiceClient;
import com.emrecelik07_burakh.gateway.exception.UserNotFoundException;
import com.emrecelik07_burakh.gateway.model.dto.user.GetUserResponse;
import com.emrecelik07_burakh.gateway.model.entity.User;
import com.emrecelik07_burakh.gateway.repository.KeycloakRepository;
import com.emrecelik07_burakh.gateway.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private KeycloakRepository keycloakRepository;

    @Mock
    private BankingServiceClient bankingServiceClient;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private UserServiceImpl userService;

    private User mockUser;
    private final String KEYCLOAK_ID = "mock-keycloak-id";

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(UUID.randomUUID())
                .keycloakUserId(KEYCLOAK_ID)
                .username("testuser")
                .fullName("John Doe")
                .email("test@example.com")
                .phoneNumber("1234567890")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetUserByKeycloakUserId_Success() {
        when(userRepository.findByKeycloakUserId(KEYCLOAK_ID)).thenReturn(mockUser);

        GetUserResponse response = userService.getUserByKeycloakUserId(KEYCLOAK_ID);

        assertNotNull(response);
        assertEquals(mockUser.getId(), response.id());
        assertEquals("testuser", response.username());
    }

    @Test
    void testGetUserByKeycloakUserId_NotFound() {
        when(userRepository.findByKeycloakUserId(KEYCLOAK_ID)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            userService.getUserByKeycloakUserId(KEYCLOAK_ID);
        });
    }

    @Test
    void testDeleteUser_Success() {
        when(userRepository.findByKeycloakUserId(KEYCLOAK_ID))
            .thenReturn(mockUser)   // first call validation
            .thenReturn(null);      // second call to verify if deleted

        assertDoesNotThrow(() -> userService.deleteUser(KEYCLOAK_ID));

        verify(bankingServiceClient, times(1)).deactivateCustomer(KEYCLOAK_ID);
        verify(userRepository, times(1)).deleteByKeycloakUserId(KEYCLOAK_ID);
        verify(keycloakRepository, times(1)).deleteUserByKeycloakId(KEYCLOAK_ID);
        verify(eventPublisher, times(1)).publishEvent((Object) any());
    }
}
