package com.emrecelik07_burakh.banking.service.impl;

import com.emrecelik07_burakh.banking.dto.customer.CreateCustomerRequest;
import com.emrecelik07_burakh.banking.dto.customer.CustomerResponse;
import com.emrecelik07_burakh.banking.dto.customer.UpdateCustomerRequest;
import com.emrecelik07_burakh.banking.entities.Customer;
import com.emrecelik07_burakh.banking.enums.CustomerStatus;
import com.emrecelik07_burakh.banking.exception.BusinessException;
import com.emrecelik07_burakh.banking.exception.ResourceNotFoundException;
import com.emrecelik07_burakh.banking.repository.CustomerRepository;
import com.emrecelik07_burakh.banking.service.CustomerService;
import com.emrecelik07_burakh.banking.util.SecurityUtils;
import com.emrecelik07_burakh.common.event.CustomerCreatedEvent;
import com.emrecelik07_burakh.common.event.CustomerDeactivatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.emrecelik07_burakh.common.dto.PagedResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        String keycloakUserId = SecurityUtils.getCurrentKeycloakUserId();
        return createCustomerWithKeycloakId(request, keycloakUserId);
    }

    @Override
    public CustomerResponse createCustomerInternal(CreateCustomerRequest request, String keycloakUserId) {
        return createCustomerWithKeycloakId(request, keycloakUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByPublicId(UUID publicId) {
        Customer customer = customerRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "publicId", publicId));

        verifyOwnership(customer);

        return CustomerResponse.fromEntity(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CustomerResponse> getAllCustomers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Customer> customersPage = customerRepository.findAll(pageable);

        return new PagedResponse<>(
                customersPage.getContent().stream().map(CustomerResponse::fromEntity).toList(),
                customersPage.getNumber(),
                customersPage.getSize(),
                customersPage.getTotalElements(),
                customersPage.getTotalPages(),
                customersPage.isLast()
        );
    }

    @Override
    public CustomerResponse updateCustomer(UUID publicId, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "publicId", publicId));

        verifyOwnership(customer);

        customer.setPhoneNumber(request.phoneNumber());
        Customer updatedCustomer = customerRepository.save(customer);

        return CustomerResponse.fromEntity(updatedCustomer);
    }

    @Override
    public void deactivateCustomerByKeycloakUserId(String keycloakUserId) {
        Customer customer = customerRepository.findByKeycloakUserId(keycloakUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "keycloakUserId", keycloakUserId));

        // Refuse if any account has a non-zero balance
        boolean hasBalance = customer.getAccounts().stream()
                .anyMatch(account -> account.getBalance().compareTo(BigDecimal.ZERO) != 0);

        if (hasBalance) {
            throw new BusinessException(
                    "Cannot deactivate customer with non-zero balance accounts. Please withdraw or transfer all funds first.");
        }

        customer.setCustomerStatus(CustomerStatus.CLOSED);
        customerRepository.save(customer);

        eventPublisher.publishEvent(new CustomerDeactivatedEvent(
                customer.getPublicId(),
                customer.getKeycloakUserId(),
                LocalDateTime.now()));
    }

    // ── Private helpers ─────────────────────────────────────────────────

    private CustomerResponse createCustomerWithKeycloakId(CreateCustomerRequest request, String keycloakUserId) {
        // Prevent duplicate: one Keycloak user = one banking Customer
        if (customerRepository.findByKeycloakUserId(keycloakUserId).isPresent()) {
            throw new BusinessException("A customer profile already exists for this user");
        }

        Customer customer = Customer.builder()
                .keycloakUserId(keycloakUserId)
                .fullName(request.fullName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        eventPublisher.publishEvent(new CustomerCreatedEvent(
                savedCustomer.getPublicId(),
                savedCustomer.getFullName(),
                savedCustomer.getEmail(),
                savedCustomer.getKeycloakUserId(),
                LocalDateTime.now()));

        return CustomerResponse.fromEntity(savedCustomer);
    }

    private void verifyOwnership(Customer customer) {
        String currentUserId = SecurityUtils.getCurrentKeycloakUserId();
        if (!currentUserId.equals(customer.getKeycloakUserId())) {
            throw new BusinessException("You do not have permission to access this resource");
        }
    }
}
