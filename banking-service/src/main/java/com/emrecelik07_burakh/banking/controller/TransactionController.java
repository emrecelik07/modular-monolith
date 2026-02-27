package com.emrecelik07_burakh.banking.controller;

import com.emrecelik07_burakh.banking.dto.transaction.TransactionResponse;
import com.emrecelik07_burakh.banking.dto.transaction.TransferRequest;
import com.emrecelik07_burakh.banking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request) {
        return new ResponseEntity<>(transactionService.transfer(request), HttpStatus.CREATED);
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<TransactionResponse> getTransactionByPublicId(@PathVariable UUID publicId) {
        return ResponseEntity.ok(transactionService.getTransactionByPublicId(publicId));
    }

    @GetMapping("/account/{accountPublicId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByAccountPublicId(@PathVariable UUID accountPublicId) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccountPublicId(accountPublicId));
    }

    @GetMapping("/reference/{reference}")
    public ResponseEntity<TransactionResponse> getTransactionByReference(@PathVariable String reference) {
        return ResponseEntity.ok(transactionService.getTransactionByReference(reference));
    }
}
