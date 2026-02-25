package com.emrecelik07_burakh.banking.dto.customer;

import com.emrecelik07_burakh.common.enums.CustomerStatus;

public record CreateCustomerResponse(
        Long id,
        String fullName,
        String email,
        String phoneNumber,
        CustomerStatus customerStatus
) {}