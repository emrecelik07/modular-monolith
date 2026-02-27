package com.emrecelik07_burakh.banking.repository;

import com.emrecelik07_burakh.banking.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    boolean existsByBankAccountNumber(String bankAccountNumber);
    boolean existsByIban(String iban);

    List<BankAccount> findByCustomerId(Long customerId);
    Optional<BankAccount> findByIban(String iban);
}
