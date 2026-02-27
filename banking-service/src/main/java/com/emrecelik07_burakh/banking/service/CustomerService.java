package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;

import java.util.List;

public interface CustomerService {
    CustomerResponse createCustomer(CreateCustomerRequest request);
    CustomerResponse getCustomerById(Long id);
    CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request);
    List<CustomerResponse> getAllCustomers();
}