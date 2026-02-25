package com.emrecelik07_burakh.banking.service.impl;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.exception.ResourceNotFoundException;
import com.emrecelik07_burakh.banking.repository.CustomerRepository;
import com.emrecelik07_burakh.banking.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public CreateCustomerResponse createCustomer(CreateCustomerRequest request) {
        Customer customer = Customer.builder()
                .fullName(request.fullName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        return mapToResponse(savedCustomer);
    }

    @Override
    public CreateCustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        return mapToResponse(customer);
    }

    @Override
    public CreateCustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        customer.setPhoneNumber(request.phoneNumber());
        Customer updatedCustomer = customerRepository.save(customer);

        return mapToResponse(updatedCustomer);
    }

    private CreateCustomerResponse mapToResponse(Customer customer) {
        return new CreateCustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getCustomerStatus()
        );
    }
}