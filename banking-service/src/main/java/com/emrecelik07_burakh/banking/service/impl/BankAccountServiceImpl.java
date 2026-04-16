package com.emrecelik07_burakh.banking.service.impl;

import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;
import com.emrecelik07_burakh.banking.entities.BankAccount;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.exception.BusinessException;
import com.emrecelik07_burakh.banking.exception.ResourceNotFoundException;
import com.emrecelik07_burakh.banking.repository.BankAccountRepository;
import com.emrecelik07_burakh.banking.repository.CustomerRepository;
import com.emrecelik07_burakh.banking.service.BankAccountService;
import com.emrecelik07_burakh.banking.util.SecurityUtils;
import com.emrecelik07_burakh.banking.util.UniqueGeneratorHelper;
import com.emrecelik07_burakh.common.event.DepositCompletedEvent;
import com.emrecelik07_burakh.common.event.WithdrawCompletedEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.emrecelik07_burakh.common.dto.PagedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.emrecelik07_burakh.banking.util.UniqueGeneratorHelper.generateRandomNumber;

@Service
@RequiredArgsConstructor
@Transactional
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public BankAccountResponse createBankAccount(CreateBankAccountRequest request) {

        Customer customer = customerRepository.findByPublicId(request.customerPublicId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "publicId", request.customerPublicId()));

        verifyCustomerOwnership(customer);

        String accountNumber = UniqueGeneratorHelper.generateUniqueValue(
                () -> generateRandomNumber(10),
                bankAccountRepository::existsByBankAccountNumber);

        String iban = UniqueGeneratorHelper.generateUniqueValue(
                () -> "TR" + generateRandomNumber(24),
                bankAccountRepository::existsByIban);

        BankAccount bankAccount = BankAccount.builder()
                .bankAccountNumber(accountNumber)
                .iban(iban)
                .currency(request.currency())
                .bankAccountType(request.bankAccountType())
                .customer(customer)
                .build();

        BankAccount savedAccount = bankAccountRepository.save(bankAccount);

        return BankAccountResponse.fromEntity(savedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponse getAccountByPublicId(UUID publicId) {
        BankAccount bankAccount = bankAccountRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "publicId", publicId));

        verifyAccountOwnership(bankAccount);

        return BankAccountResponse.fromEntity(bankAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<BankAccountResponse> getAccountsByCustomerPublicId(UUID customerPublicId, int page, int size) {
        Customer customer = customerRepository.findByPublicId(customerPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "publicId", customerPublicId));

        verifyCustomerOwnership(customer);

        Pageable pageable = PageRequest.of(page, size);
        Page<BankAccount> bankAccountPage = bankAccountRepository.findByCustomerPublicId(customerPublicId, pageable);

        return new PagedResponse<>(
                bankAccountPage.getContent().stream().map(BankAccountResponse::fromEntity).toList(),
                bankAccountPage.getNumber(),
                bankAccountPage.getSize(),
                bankAccountPage.getTotalElements(),
                bankAccountPage.getTotalPages(),
                bankAccountPage.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponse getAccountByIban(String iban) {
        BankAccount bankAccount = bankAccountRepository.findByIban(iban)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "iban", iban));

        verifyAccountOwnership(bankAccount);

        return BankAccountResponse.fromEntity(bankAccount);
    }

    @Override
    public BankAccountResponse deposit(UUID publicId, BigDecimal amount) {
        BankAccount bankAccount = bankAccountRepository.findByPublicIdForUpdate(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "publicId", publicId));

        verifyAccountOwnership(bankAccount);

        bankAccount.setBalance(bankAccount.getBalance().add(amount));
        BankAccount savedAccount = bankAccountRepository.save(bankAccount);

        eventPublisher.publishEvent(new DepositCompletedEvent(
                savedAccount.getPublicId(),
                savedAccount.getIban(),
                amount,
                savedAccount.getBalance(),
                LocalDateTime.now()));

        return BankAccountResponse.fromEntity(savedAccount);
    }

    @Override
    public BankAccountResponse withdraw(UUID publicId, BigDecimal amount) {
        BankAccount bankAccount = bankAccountRepository.findByPublicIdForUpdate(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "publicId", publicId));

        verifyAccountOwnership(bankAccount);

        if (bankAccount.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("Insufficient balance");
        }

        bankAccount.setBalance(bankAccount.getBalance().subtract(amount));
        BankAccount savedAccount = bankAccountRepository.save(bankAccount);

        eventPublisher.publishEvent(new WithdrawCompletedEvent(
                savedAccount.getPublicId(),
                savedAccount.getIban(),
                amount,
                savedAccount.getBalance(),
                LocalDateTime.now()));

        return BankAccountResponse.fromEntity(savedAccount);
    }

    private void verifyCustomerOwnership(Customer customer) {
        String currentUserId = SecurityUtils.getCurrentKeycloakUserId();
        if (!currentUserId.equals(customer.getKeycloakUserId())) {
            throw new BusinessException("You do not have permission to access this resource");
        }
    }

    private void verifyAccountOwnership(BankAccount bankAccount) {
        verifyCustomerOwnership(bankAccount.getCustomer());
    }
}
