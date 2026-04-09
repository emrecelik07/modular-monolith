package com.emrecelik07_burakh.banking.controller;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers/internal")
@RequiredArgsConstructor
public class InternalCustomerController {

    private final CustomerService customerService;

    @PostMapping("/{keycloakUserId}")
    public ResponseEntity<CustomerResponse> createCustomerInternal(
            @PathVariable String keycloakUserId,
            @RequestBody CreateCustomerRequest request) {
        CustomerResponse response = customerService.createCustomerInternal(request, keycloakUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{keycloakUserId}")
    public ResponseEntity<Void> deactivateCustomerInternal(@PathVariable String keycloakUserId) {
        customerService.deactivateCustomerByKeycloakUserId(keycloakUserId);
        return ResponseEntity.noContent().build();
    }
}
