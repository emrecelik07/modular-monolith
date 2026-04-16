package com.emrecelik07_burakh.banking.controller;

import com.emrecelik07_burakh.banking.dto.bank_account.AmountRequest;
import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;
import com.emrecelik07_burakh.banking.service.BankAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import com.emrecelik07_burakh.common.dto.PagedResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Bank Accounts", description = "Bank account management endpoints")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    @PostMapping
    @Operation(summary = "Create account", description = "Create a new bank account for an owned customer")
    public ResponseEntity<BankAccountResponse> createBankAccount(@Valid @RequestBody CreateBankAccountRequest request) {
        return new ResponseEntity<>(bankAccountService.createBankAccount(request), HttpStatus.CREATED);
    }

    @GetMapping("/{publicId}")
    @Operation(summary = "Get account by ID", description = "Get a specific bank account by public ID (ownership required)")
    @Transactional(readOnly = true)
    public ResponseEntity<BankAccountResponse> getAccountByPublicId(@PathVariable UUID publicId) {
        return ResponseEntity.ok(bankAccountService.getAccountByPublicId(publicId));
    }

    @GetMapping("/customer/{customerPublicId}")
    @Operation(summary = "Get accounts by customer", description = "Get all bank accounts for a customer (ownership required)")
    @Transactional(readOnly = true)
    public ResponseEntity<PagedResponse<BankAccountResponse>> getAccountsByCustomerPublicId(
            @PathVariable UUID customerPublicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(bankAccountService.getAccountsByCustomerPublicId(customerPublicId, page, size));
    }

    @GetMapping("/iban/{iban}")
    @Operation(summary = "Get account by IBAN", description = "Get a bank account by IBAN (ownership required)")
    @Transactional(readOnly = true)
    public ResponseEntity<BankAccountResponse> getAccountByIban(@PathVariable String iban) {
        return ResponseEntity.ok(bankAccountService.getAccountByIban(iban));
    }

    @PostMapping("/{publicId}/deposit")
    @Operation(summary = "Deposit", description = "Deposit money into an owned bank account")
    public ResponseEntity<BankAccountResponse> deposit(
            @PathVariable UUID publicId,
            @Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(bankAccountService.deposit(publicId, request.amount()));
    }

    @PostMapping("/{publicId}/withdraw")
    @Operation(summary = "Withdraw", description = "Withdraw money from an owned bank account (requires sufficient balance)")
    public ResponseEntity<BankAccountResponse> withdraw(
            @PathVariable UUID publicId,
            @Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(bankAccountService.withdraw(publicId, request.amount()));
    }
}
