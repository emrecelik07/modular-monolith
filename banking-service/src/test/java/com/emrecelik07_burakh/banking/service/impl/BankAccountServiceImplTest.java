package com.emrecelik07_burakh.banking.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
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

import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;
import com.emrecelik07_burakh.banking.entities.BankAccount;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.enums.BankAccountType;
import com.emrecelik07_burakh.banking.enums.Currency;
import com.emrecelik07_burakh.banking.exception.BusinessException;
import com.emrecelik07_burakh.banking.repository.BankAccountRepository;
import com.emrecelik07_burakh.banking.repository.CustomerRepository;
import com.emrecelik07_burakh.common.event.DepositCompletedEvent;
import com.emrecelik07_burakh.common.event.WithdrawCompletedEvent;

@ExtendWith(MockitoExtension.class)
class BankAccountServiceImplTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private BankAccountServiceImpl bankAccountService;

    private final String KEYCLOAK_ID = "test-keycloak-id";
    private Customer mockCustomer;
    private BankAccount mockAccount;

    @BeforeEach
    void setUp() {
        setupSecurityContext(KEYCLOAK_ID);

        mockCustomer = Customer.builder()
                .publicId(UUID.randomUUID())
                .keycloakUserId(KEYCLOAK_ID)
                .build();

        mockAccount = BankAccount.builder()
                .publicId(UUID.randomUUID())
                .bankAccountNumber("1234567890")
                .iban("TR1234567890")
                .balance(new BigDecimal("100.00"))
                .currency(Currency.TRY)
                .customer(mockCustomer)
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
    void testCreateBankAccount_Success() {
        CreateBankAccountRequest request = new CreateBankAccountRequest(mockCustomer.getPublicId(), Currency.TRY, BankAccountType.CHECKING);

        when(customerRepository.findByPublicId(mockCustomer.getPublicId())).thenReturn(Optional.of(mockCustomer));
        when(bankAccountRepository.save(any(BankAccount.class))).thenReturn(mockAccount);

        BankAccountResponse response = bankAccountService.createBankAccount(request);

        assertNotNull(response);
        assertEquals(Currency.TRY, response.currency());
        verify(bankAccountRepository, times(1)).save(any(BankAccount.class));
    }

    @Test
    void testCreateBankAccount_WrongOwner() {
        setupSecurityContext("other-user-id"); // Authenticated as someone else
        CreateBankAccountRequest request = new CreateBankAccountRequest(mockCustomer.getPublicId(), Currency.TRY, BankAccountType.CHECKING);

        when(customerRepository.findByPublicId(mockCustomer.getPublicId())).thenReturn(Optional.of(mockCustomer));

        assertThrows(BusinessException.class, () -> bankAccountService.createBankAccount(request));
        verify(bankAccountRepository, never()).save(any(BankAccount.class));
    }

    @Test
    void testDeposit_Success() {
        when(bankAccountRepository.findByPublicIdForUpdate(mockAccount.getPublicId())).thenReturn(Optional.of(mockAccount));
        when(bankAccountRepository.save(any(BankAccount.class))).thenReturn(mockAccount);

        BankAccountResponse response = bankAccountService.deposit(mockAccount.getPublicId(), new BigDecimal("50.00"));

        assertEquals(new BigDecimal("150.00"), response.balance());
        verify(eventPublisher, times(1)).publishEvent(any(DepositCompletedEvent.class));
    }

    @Test
    void testWithdraw_Success() {
        when(bankAccountRepository.findByPublicIdForUpdate(mockAccount.getPublicId())).thenReturn(Optional.of(mockAccount));
        when(bankAccountRepository.save(any(BankAccount.class))).thenReturn(mockAccount);

        BankAccountResponse response = bankAccountService.withdraw(mockAccount.getPublicId(), new BigDecimal("50.00"));

        assertEquals(new BigDecimal("50.00"), response.balance());
        verify(eventPublisher, times(1)).publishEvent(any(WithdrawCompletedEvent.class));
    }

    @Test
    void testWithdraw_InsufficientFunds() {
        when(bankAccountRepository.findByPublicIdForUpdate(mockAccount.getPublicId())).thenReturn(Optional.of(mockAccount));

        assertThrows(BusinessException.class, () -> bankAccountService.withdraw(mockAccount.getPublicId(), new BigDecimal("150.00")));
        verify(bankAccountRepository, never()).save(any(BankAccount.class));
    }
}
