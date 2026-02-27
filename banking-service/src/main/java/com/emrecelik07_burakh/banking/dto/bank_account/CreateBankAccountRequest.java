package com.emrecelik07_burakh.banking.dto.bank_account;


import com.emrecelik07_burakh.banking.enums.BankAccountType;
import com.emrecelik07_burakh.banking.enums.Currency;
import jakarta.validation.constraints.NotNull;

public record CreateBankAccountRequest(

        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotNull(message = "Currency is required")
        Currency currency,

        @NotNull(message = "Bank account type is required")
        BankAccountType bankAccountType
) {}