package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;

import java.util.List;
import java.util.UUID;

public interface CustomerService {
    CustomerResponse createCustomer(CreateCustomerRequest request);
    CustomerResponse getCustomerByPublicId(UUID publicId);
    CustomerResponse updateCustomer(UUID publicId, UpdateCustomerRequest request);
    List<CustomerResponse> getAllCustomers();
}