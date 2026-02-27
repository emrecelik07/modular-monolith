package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.transaction.TransactionResponse;
import com.emrecelik07_burakh.banking.dto.transaction.TransferRequest;

import java.util.List;
import java.util.UUID;

public interface TransactionService {
    TransactionResponse transfer(TransferRequest request);
    TransactionResponse getTransactionByPublicId(UUID publicId);
    List<TransactionResponse> getTransactionsByAccountPublicId(UUID accountPublicId);
    TransactionResponse getTransactionByReference(String reference);
}
