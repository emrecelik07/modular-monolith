package com.emrecelik07_burakh.banking.repository;

import com.emrecelik07_burakh.banking.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByPublicId(UUID publicId);
    boolean existsByPublicId(UUID publicId);
    Optional<Customer> findByKeycloakUserId(String keycloakUserId);
}
