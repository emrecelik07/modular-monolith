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

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class BankAccountController {

    private final BankAccountService bankAccountService;

    @PostMapping
    public ResponseEntity<BankAccountResponse> createBankAccount(@Valid @RequestBody CreateBankAccountRequest request) {
        return new ResponseEntity<>(bankAccountService.createBankAccount(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BankAccountResponse> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(bankAccountService.getAccountById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<BankAccountResponse>> getAccountsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(bankAccountService.getAccountsByCustomerId(customerId));
    }

    @GetMapping("/iban/{iban}")
    public ResponseEntity<BankAccountResponse> getAccountByIban(@PathVariable String iban) {
        return ResponseEntity.ok(bankAccountService.getAccountByIban(iban));
    }
}
