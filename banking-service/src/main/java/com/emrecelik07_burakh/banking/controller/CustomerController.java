package com.emrecelik07_burakh.banking.controller;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;
import com.emrecelik07_burakh.banking.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import com.emrecelik07_burakh.common.dto.PagedResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer management endpoints")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @Operation(summary = "Create customer", description = "Create a new customer profile linked to the authenticated user")
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return new ResponseEntity<>(customerService.createCustomer(request), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all customers", description = "Get a paginated list of all customers (Admin)")
    @Transactional(readOnly = true)
    public ResponseEntity<PagedResponse<CustomerResponse>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(customerService.getAllCustomers(page, size));
    }

    @GetMapping("/{publicId}")
    @Operation(summary = "Get customer by ID", description = "Get a specific customer by public ID (ownership required)")
    @Transactional(readOnly = true)
    public ResponseEntity<CustomerResponse> getCustomerByPublicId(@PathVariable UUID publicId) {
        return ResponseEntity.ok(customerService.getCustomerByPublicId(publicId));
    }

    @PutMapping("/{publicId}")
    @Operation(summary = "Update customer", description = "Update customer details (ownership required)")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable UUID publicId,
            @Valid @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(publicId, request));
    }
}