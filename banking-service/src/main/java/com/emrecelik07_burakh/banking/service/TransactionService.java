package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.transaction.TransactionResponse;
import com.emrecelik07_burakh.banking.dto.transaction.TransferRequest;
import com.emrecelik07_burakh.common.dto.PagedResponse;

import java.util.List;
import java.util.UUID;

public interface TransactionService {
    TransactionResponse transfer(TransferRequest request);
    TransactionResponse getTransactionByPublicId(UUID publicId);
    PagedResponse<TransactionResponse> getTransactionsByAccountPublicId(UUID accountPublicId, int page, int size);
    TransactionResponse getTransactionByReference(String reference);
}
