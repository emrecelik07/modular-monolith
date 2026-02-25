package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;

public interface CustomerService {
    CreateCustomerResponse createCustomer(CreateCustomerRequest request);
    CreateCustomerResponse getCustomerById(Long id);
    CreateCustomerResponse updateCustomer(Long id, UpdateCustomerRequest request);
}