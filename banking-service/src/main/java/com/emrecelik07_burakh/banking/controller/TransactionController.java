package com.emrecelik07_burakh.banking.controller;

import com.emrecelik07_burakh.banking.dto.transaction.TransactionResponse;
import com.emrecelik07_burakh.banking.dto.transaction.TransferRequest;
import com.emrecelik07_burakh.banking.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import com.emrecelik07_burakh.common.dto.PagedResponse;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction and transfer endpoints")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    @Operation(summary = "Transfer", description = "Transfer money between accounts (source account ownership required)")
    @RateLimiter(name = "transactionRateLimiter")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request) {
        return new ResponseEntity<>(transactionService.transfer(request), HttpStatus.CREATED);
    }

    @GetMapping("/{publicId}")
    @Operation(summary = "Get transaction by ID", description = "Get a specific transaction by public ID (must be sender or receiver)")
    @Transactional(readOnly = true)
    public ResponseEntity<TransactionResponse> getTransactionByPublicId(@PathVariable UUID publicId) {
        return ResponseEntity.ok(transactionService.getTransactionByPublicId(publicId));
    }

    @GetMapping("/account/{accountPublicId}")
    @Operation(summary = "Get transactions by account", description = "Get all transactions for a bank account (ownership required)")
    @Transactional(readOnly = true)
    public ResponseEntity<PagedResponse<TransactionResponse>> getTransactionsByAccountPublicId(
            @PathVariable UUID accountPublicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccountPublicId(accountPublicId, page, size));
    }

    @GetMapping("/reference/{reference}")
    @Operation(summary = "Get transaction by reference", description = "Get a transaction by its reference number (must be sender or receiver)")
    @Transactional(readOnly = true)
    public ResponseEntity<TransactionResponse> getTransactionByReference(@PathVariable String reference) {
        return ResponseEntity.ok(transactionService.getTransactionByReference(reference));
    }
}
