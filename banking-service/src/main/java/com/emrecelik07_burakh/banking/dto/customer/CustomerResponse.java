package com.emrecelik07_burakh.banking.dto.customer;


import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.enums.CustomerStatus;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phoneNumber,
        CustomerStatus customerStatus
) {
    public static CustomerResponse fromEntity(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getCustomerStatus()
        );
    }
}
