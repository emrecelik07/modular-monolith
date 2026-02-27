package com.emrecelik07_burakh.banking.dto.bank_account;


import com.emrecelik07_burakh.banking.enums.BankAccountType;
import com.emrecelik07_burakh.banking.enums.Currency;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateBankAccountRequest(

        @NotNull(message = "Customer public ID is required")
        UUID customerPublicId,

        @NotNull(message = "Currency is required")
        Currency currency,

        @NotNull(message = "Bank account type is required")
        BankAccountType bankAccountType
) {}