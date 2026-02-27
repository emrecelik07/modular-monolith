package com.emrecelik07_burakh.banking.service.impl;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.exception.ResourceNotFoundException;
import com.emrecelik07_burakh.banking.repository.CustomerRepository;
import com.emrecelik07_burakh.banking.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        Customer customer = Customer.builder()
                .fullName(request.fullName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        return CustomerResponse.fromEntity(savedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        return CustomerResponse.fromEntity(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerResponse::fromEntity)
                .toList();
    }

    @Override
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        customer.setPhoneNumber(request.phoneNumber());
        Customer updatedCustomer = customerRepository.save(customer);

        return CustomerResponse.fromEntity(updatedCustomer);
    }
}
