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

import static com.emrecelik07_burakh.banking.util.UniqueGeneratorHelper.generateRandomNumber;

@Service
@RequiredArgsConstructor
@Transactional
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;

    @Override
    public BankAccountResponse createBankAccount(CreateBankAccountRequest request) {

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", request.customerId()));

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
    public BankAccountResponse getAccountById(Long id) {
        BankAccount bankAccount = bankAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "id", id));

        return BankAccountResponse.fromEntity(bankAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountResponse> getAccountsByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", "id", customerId);
        }

        return bankAccountRepository.findByCustomerId(customerId)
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
