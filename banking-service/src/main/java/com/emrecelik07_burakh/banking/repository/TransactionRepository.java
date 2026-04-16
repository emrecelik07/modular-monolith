package com.emrecelik07_burakh.banking.repository;

import com.emrecelik07_burakh.banking.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByPublicId(UUID publicId);
    Optional<Transaction> findByReference(String reference);
    boolean existsByReference(String reference);

    Page<Transaction> findBySourceBankAccountPublicIdOrTargetBankAccountPublicIdOrderByTransactionDateDesc(
            UUID sourcePublicId, UUID targetPublicId, org.springframework.data.domain.Pageable pageable);
}
