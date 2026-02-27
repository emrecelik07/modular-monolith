package com.emrecelik07_burakh.banking.controller;

import com.emrecelik07_burakh.banking.dto.bank_account.BankAccountResponse;
import com.emrecelik07_burakh.banking.dto.bank_account.CreateBankAccountRequest;
import com.emrecelik07_burakh.banking.service.BankAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class BankAccountController {

    private final BankAccountService bankAccountService;

    @PostMapping
    public ResponseEntity<BankAccountResponse> createBankAccount(@Valid @RequestBody CreateBankAccountRequest request) {
        return new ResponseEntity<>(bankAccountService.createBankAccount(request), HttpStatus.CREATED);
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<BankAccountResponse> getAccountByPublicId(@PathVariable UUID publicId) {
        return ResponseEntity.ok(bankAccountService.getAccountByPublicId(publicId));
    }

    @GetMapping("/customer/{customerPublicId}")
    public ResponseEntity<List<BankAccountResponse>> getAccountsByCustomerPublicId(@PathVariable UUID customerPublicId) {
        return ResponseEntity.ok(bankAccountService.getAccountsByCustomerPublicId(customerPublicId));
    }

    @GetMapping("/iban/{iban}")
    public ResponseEntity<BankAccountResponse> getAccountByIban(@PathVariable String iban) {
        return ResponseEntity.ok(bankAccountService.getAccountByIban(iban));
    }
}
