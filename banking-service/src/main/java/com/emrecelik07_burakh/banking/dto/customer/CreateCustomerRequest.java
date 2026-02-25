package com.emrecelik07_burakh.banking.dto.customer;

public record CreateCustomerRequest(
        String fullName,
        String email,
        String phoneNumber
) {}