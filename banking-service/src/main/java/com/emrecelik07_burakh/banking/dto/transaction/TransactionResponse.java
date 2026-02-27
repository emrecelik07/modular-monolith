package com.emrecelik07_burakh.banking.dto.transaction;

import com.emrecelik07_burakh.banking.entities.Transaction;
import com.emrecelik07_burakh.banking.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID publicId,
        String sourceIban,
        String targetIban,
        BigDecimal amount,
        LocalDateTime transactionDate,
        TransactionStatus transactionStatus,
        String reference,
        String description
) {
    public static TransactionResponse fromEntity(Transaction transaction) {
        return new TransactionResponse(
                transaction.getPublicId(),
                transaction.getSourceBankAccount().getIban(),
                transaction.getTargetBankAccount().getIban(),
                transaction.getAmount(),
                transaction.getTransactionDate(),
                transaction.getTransactionStatus(),
                transaction.getReference(),
                transaction.getDescription()
        );
    }
}
