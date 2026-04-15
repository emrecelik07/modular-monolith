package com.emrecelik07_burakh.banking.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.entities.BankAccount;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.enums.CustomerStatus;
import com.emrecelik07_burakh.banking.exception.BusinessException;
import com.emrecelik07_burakh.banking.repository.CustomerRepository;
import com.emrecelik07_burakh.common.event.CustomerCreatedEvent;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private final String KEYCLOAK_ID = "test-keycloak-id";
    private Customer mockCustomer;

    @BeforeEach
    void setUp() {
        setupSecurityContext(KEYCLOAK_ID);

        mockCustomer = Customer.builder()
                .id(1L)
                .publicId(UUID.randomUUID())
                .keycloakUserId(KEYCLOAK_ID)
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phoneNumber("1234567890")
                .customerStatus(CustomerStatus.ACTIVE)
                .build();
    }

    private void setupSecurityContext(String keycloakId) {
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        Jwt jwt = mock(Jwt.class);
        lenient().when(jwt.getSubject()).thenReturn(keycloakId);
        lenient().when(authentication.getPrincipal()).thenReturn(jwt);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testCreateCustomer_Success() {
        CreateCustomerRequest request = new CreateCustomerRequest("John Doe", "john.doe@example.com", "1234567890");

        when(customerRepository.findByKeycloakUserId(KEYCLOAK_ID)).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenReturn(mockCustomer);

        CustomerResponse response = customerService.createCustomer(request);

        assertNotNull(response);
        assertEquals("John Doe", response.fullName());
        verify(customerRepository, times(1)).save(any(Customer.class));
        verify(eventPublisher, times(1)).publishEvent(any(CustomerCreatedEvent.class));
    }

    @Test
    void testCreateCustomer_Failure_AlreadyExists() {
        CreateCustomerRequest request = new CreateCustomerRequest("John Doe", "john.doe@example.com", "1234567890");

        when(customerRepository.findByKeycloakUserId(KEYCLOAK_ID)).thenReturn(Optional.of(mockCustomer));

        assertThrows(BusinessException.class, () -> customerService.createCustomer(request));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void testDeactivateCustomer_WithZeroBalance() {
        BankAccount account = BankAccount.builder().balance(BigDecimal.ZERO).build();
        mockCustomer.setAccounts(List.of(account));

        when(customerRepository.findByKeycloakUserId(KEYCLOAK_ID)).thenReturn(Optional.of(mockCustomer));

        assertDoesNotThrow(() -> customerService.deactivateCustomerByKeycloakUserId(KEYCLOAK_ID));
        
        assertEquals(CustomerStatus.CLOSED, mockCustomer.getCustomerStatus());
        verify(customerRepository, times(1)).save(mockCustomer);
    }

    @Test
    void testDeactivateCustomer_WithNonZeroBalance() {
        BankAccount account = BankAccount.builder().balance(BigDecimal.TEN).build();
        mockCustomer.setAccounts(List.of(account));

        when(customerRepository.findByKeycloakUserId(KEYCLOAK_ID)).thenReturn(Optional.of(mockCustomer));

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> customerService.deactivateCustomerByKeycloakUserId(KEYCLOAK_ID));
        
        assertTrue(exception.getMessage().contains("non-zero balance"));
        verify(customerRepository, never()).save(any(Customer.class));
    }
}
