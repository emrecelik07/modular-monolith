package com.emrecelik07_burakh.banking.repository;

import com.emrecelik07_burakh.banking.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankAccountRepository extends JpaRepository<Customer, Long> {
}
