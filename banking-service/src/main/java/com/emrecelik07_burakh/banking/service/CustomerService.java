package com.emrecelik07_burakh.banking.service;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;
import com.emrecelik07_burakh.common.dto.PagedResponse;
import java.util.List;
import java.util.UUID;

public interface CustomerService {
    CustomerResponse createCustomer(CreateCustomerRequest request);
    CustomerResponse createCustomerInternal(CreateCustomerRequest request, String keycloakUserId);
    CustomerResponse getCustomerByPublicId(UUID publicId);
    CustomerResponse updateCustomer(UUID publicId, UpdateCustomerRequest request);
    PagedResponse<CustomerResponse> getAllCustomers(int page, int size);
    void deactivateCustomerByKeycloakUserId(String keycloakUserId);
}