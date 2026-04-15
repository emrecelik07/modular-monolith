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

import com.emrecelik07_burakh.banking.dto.transaction.TransactionResponse;
import com.emrecelik07_burakh.banking.dto.transaction.TransferRequest;
import com.emrecelik07_burakh.banking.entities.BankAccount;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.entities.Transaction;
import com.emrecelik07_burakh.banking.enums.Currency;
import com.emrecelik07_burakh.banking.exception.BusinessException;
import com.emrecelik07_burakh.banking.repository.BankAccountRepository;
import com.emrecelik07_burakh.banking.repository.TransactionRepository;
import com.emrecelik07_burakh.common.event.TransferCompletedEvent;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private final String KEYCLOAK_ID = "test-keycloak-id";
    private Customer mockCustomer;
    private BankAccount sourceAccount;
    private BankAccount targetAccount;
    private Transaction mockTransaction;

    @BeforeEach
    void setUp() {
        setupSecurityContext(KEYCLOAK_ID);

        mockCustomer = Customer.builder()
                .publicId(UUID.randomUUID())
                .keycloakUserId(KEYCLOAK_ID)
                .build();

        sourceAccount = BankAccount.builder()
                .publicId(UUID.randomUUID())
                .iban("TR1000")
                .balance(new BigDecimal("500.00"))
                .currency(Currency.TRY)
                .customer(mockCustomer)
                .build();

        targetAccount = BankAccount.builder()
                .publicId(UUID.randomUUID())
                .iban("TR2000")
                .balance(new BigDecimal("100.00"))
                .currency(Currency.TRY)
                .customer(mockCustomer)
                .build();

        mockTransaction = Transaction.builder()
                .publicId(UUID.randomUUID())
                .sourceBankAccount(sourceAccount)
                .targetBankAccount(targetAccount)
                .amount(new BigDecimal("100.00"))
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
    void testTransfer_Success() {
        TransferRequest request = new TransferRequest("TR1000", "TR2000", new BigDecimal("100.00"), "Rent payment");

        when(bankAccountRepository.findByIbanWithLock("TR1000")).thenReturn(Optional.of(sourceAccount));
        when(bankAccountRepository.findByIbanWithLock("TR2000")).thenReturn(Optional.of(targetAccount));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(mockTransaction);

        TransactionResponse response = transactionService.transfer(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("400.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("200.00"), targetAccount.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(eventPublisher, times(1)).publishEvent(any(TransferCompletedEvent.class));
    }

    @Test
    void testTransfer_SameAccount() {
        TransferRequest request = new TransferRequest("TR1000", "TR1000", new BigDecimal("100.00"), "Self transfer");

        assertThrows(BusinessException.class, () -> transactionService.transfer(request));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void testTransfer_InsufficientBalance() {
        TransferRequest request = new TransferRequest("TR1000", "TR2000", new BigDecimal("600.00"), "Too much");

        when(bankAccountRepository.findByIbanWithLock("TR1000")).thenReturn(Optional.of(sourceAccount));
        when(bankAccountRepository.findByIbanWithLock("TR2000")).thenReturn(Optional.of(targetAccount));

        assertThrows(BusinessException.class, () -> transactionService.transfer(request));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void testTransfer_DifferentCurrencies() {
        targetAccount.setCurrency(Currency.USD);
        TransferRequest request = new TransferRequest("TR1000", "TR2000", new BigDecimal("100.00"), "Cross currency");

        when(bankAccountRepository.findByIbanWithLock("TR1000")).thenReturn(Optional.of(sourceAccount));
        when(bankAccountRepository.findByIbanWithLock("TR2000")).thenReturn(Optional.of(targetAccount));

        assertThrows(BusinessException.class, () -> transactionService.transfer(request));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
