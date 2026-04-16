package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;
import com.emrecelik07_burakh.common.dto.PagedResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BankAccountService {
    BankAccountResponse createBankAccount(CreateBankAccountRequest request);

    BankAccountResponse getAccountByPublicId(UUID publicId);

    PagedResponse<BankAccountResponse> getAccountsByCustomerPublicId(UUID customerPublicId, int page, int size);

    BankAccountResponse getAccountByIban(String iban);

    BankAccountResponse deposit(UUID publicId, BigDecimal amount);

    BankAccountResponse withdraw(UUID publicId, BigDecimal amount);
}
