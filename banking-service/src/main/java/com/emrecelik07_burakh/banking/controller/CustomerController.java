package com.emrecelik07_burakh.banking.controller;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;
import com.emrecelik07_burakh.banking.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return new ResponseEntity<>(customerService.createCustomer(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<CustomerResponse> getCustomerByPublicId(@PathVariable UUID publicId) {
        return ResponseEntity.ok(customerService.getCustomerByPublicId(publicId));
    }

    @PutMapping("/{publicId}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable UUID publicId,
            @Valid @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(publicId, request));
    }
}