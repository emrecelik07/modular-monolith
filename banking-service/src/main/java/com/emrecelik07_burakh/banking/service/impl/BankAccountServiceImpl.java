package com.emrecelik07_burakh.banking.service.impl;

import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;
import com.emrecelik07_burakh.banking.entities.BankAccount;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.exception.ResourceNotFoundException;
import com.emrecelik07_burakh.banking.repository.BankAccountRepository;
import com.emrecelik07_burakh.banking.repository.CustomerRepository;
import com.emrecelik07_burakh.banking.service.BankAccountService;
import com.emrecelik07_burakh.banking.util.UniqueGeneratorHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.emrecelik07_burakh.banking.util.UniqueGeneratorHelper.generateRandomNumber;

@Service
@RequiredArgsConstructor
@Transactional
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;

    @Override
    public BankAccountResponse createBankAccount(CreateBankAccountRequest request) {

        Customer customer = customerRepository.findByPublicId(request.customerPublicId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "publicId", request.customerPublicId()));

        String accountNumber = UniqueGeneratorHelper.generateUniqueValue(
                () -> generateRandomNumber(10),
                bankAccountRepository::existsByBankAccountNumber
        );

        String iban = UniqueGeneratorHelper.generateUniqueValue(
                () -> "TR" + generateRandomNumber(24),
                bankAccountRepository::existsByIban
        );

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

        return BankAccountResponse.fromEntity(bankAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountResponse> getAccountsByCustomerPublicId(UUID customerPublicId) {
        if (!customerRepository.existsByPublicId(customerPublicId)) {
            throw new ResourceNotFoundException("Customer", "publicId", customerPublicId);
        }

        return bankAccountRepository.findByCustomerPublicId(customerPublicId)
                .stream()
                .map(BankAccountResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponse getAccountByIban(String iban) {
        BankAccount bankAccount = bankAccountRepository.findByIban(iban)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "iban", iban));

        return BankAccountResponse.fromEntity(bankAccount);
    }
}
