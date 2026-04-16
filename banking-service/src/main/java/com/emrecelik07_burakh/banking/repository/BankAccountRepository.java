package com.emrecelik07_burakh.banking.repository;

import com.emrecelik07_burakh.banking.entities.BankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    boolean existsByBankAccountNumber(String bankAccountNumber);

    boolean existsByIban(String iban);

    Optional<BankAccount> findByPublicId(UUID publicId);

    Page<BankAccount> findByCustomerPublicId(UUID customerPublicId, org.springframework.data.domain.Pageable pageable);

    Optional<BankAccount> findByIban(String iban);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ba FROM BankAccount ba WHERE ba.iban = :iban")
    Optional<BankAccount> findByIbanWithLock(@Param("iban") String iban);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ba FROM BankAccount ba WHERE ba.publicId = :publicId")
    Optional<BankAccount> findByPublicIdForUpdate(@Param("publicId") UUID publicId);
}
