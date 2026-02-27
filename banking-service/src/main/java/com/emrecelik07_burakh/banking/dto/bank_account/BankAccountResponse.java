package com.emrecelik07_burakh.banking.dto.bank_account;


import com.emrecelik07_burakh.banking.entities.BankAccount;
import com.emrecelik07_burakh.banking.enums.BankAccountType;
import com.emrecelik07_burakh.banking.enums.Currency;

import java.math.BigDecimal;

public record BankAccountResponse(
        Long id,
        Long customerId,
        String bankAccountNumber,
        String iban,
        BigDecimal balance,
        Currency currency,
        BankAccountType bankAccountType
) {
    public static BankAccountResponse fromEntity(BankAccount bankAccount) {
        return new BankAccountResponse(
                bankAccount.getId(),
                bankAccount.getCustomer().getId(),
                bankAccount.getBankAccountNumber(),
                bankAccount.getIban(),
                bankAccount.getBalance(),
                bankAccount.getCurrency(),
                bankAccount.getBankAccountType()
        );
    }
}
