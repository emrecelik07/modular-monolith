package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;

import java.util.List;

public interface BankAccountService {
    BankAccountResponse createBankAccount(CreateBankAccountRequest request);
    BankAccountResponse getAccountById(Long id);
    List<BankAccountResponse> getAccountsByCustomerId(Long customerId);
    BankAccountResponse getAccountByIban(String iban);
}
