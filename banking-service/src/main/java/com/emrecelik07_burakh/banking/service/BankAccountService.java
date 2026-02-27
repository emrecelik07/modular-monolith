package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;

import java.util.List;
import java.util.UUID;

public interface BankAccountService {
    BankAccountResponse createBankAccount(CreateBankAccountRequest request);
    BankAccountResponse getAccountByPublicId(UUID publicId);
    List<BankAccountResponse> getAccountsByCustomerPublicId(UUID customerPublicId);
    BankAccountResponse getAccountByIban(String iban);
}
