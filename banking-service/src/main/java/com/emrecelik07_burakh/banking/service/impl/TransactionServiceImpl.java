package com.emrecelik07_burakh.banking.service.impl;

import com.emrecelik07_burakh.banking.dto.transaction.TransactionResponse;
import com.emrecelik07_burakh.banking.dto.transaction.TransferRequest;
import com.emrecelik07_burakh.banking.entities.BankAccount;
import com.emrecelik07_burakh.banking.entities.Transaction;
import com.emrecelik07_burakh.banking.enums.TransactionStatus;
import com.emrecelik07_burakh.banking.exception.BusinessException;
import com.emrecelik07_burakh.banking.exception.ResourceNotFoundException;
import com.emrecelik07_burakh.banking.repository.BankAccountRepository;
import com.emrecelik07_burakh.banking.repository.TransactionRepository;
import com.emrecelik07_burakh.banking.service.TransactionService;
import com.emrecelik07_burakh.banking.util.SecurityUtils;
import com.emrecelik07_burakh.banking.util.UniqueGeneratorHelper;
import com.emrecelik07_burakh.common.event.TransferCompletedEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.emrecelik07_burakh.common.dto.PagedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.emrecelik07_burakh.banking.util.UniqueGeneratorHelper.generateRandomNumber;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionServiceImpl implements TransactionService {

        private final TransactionRepository transactionRepository;
        private final BankAccountRepository bankAccountRepository;
        private final ApplicationEventPublisher eventPublisher;

        @Override
        public TransactionResponse transfer(TransferRequest request) {

                // 1. Validate: source and target must be different
                if (request.sourceIban().equals(request.targetIban())) {
                        throw new BusinessException("Source and target accounts cannot be the same");
                }

                // 2. Acquire pessimistic locks on both accounts (ordered by IBAN to prevent
                // deadlocks)
                String firstIban = request.sourceIban().compareTo(request.targetIban()) < 0
                                ? request.sourceIban()
                                : request.targetIban();
                String secondIban = request.sourceIban().compareTo(request.targetIban()) < 0
                                ? request.targetIban()
                                : request.sourceIban();

                BankAccount firstAccount = bankAccountRepository.findByIbanWithLock(firstIban)
                                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "iban", firstIban));
                BankAccount secondAccount = bankAccountRepository.findByIbanWithLock(secondIban)
                                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "iban", secondIban));

                // Assign source and target based on the request
                BankAccount sourceAccount = request.sourceIban().equals(firstIban) ? firstAccount : secondAccount;
                BankAccount targetAccount = request.targetIban().equals(firstIban) ? firstAccount : secondAccount;

                // Verify: current user must own the source account
                verifyAccountOwnership(sourceAccount);

                // 3. Validate: same currency
                if (sourceAccount.getCurrency() != targetAccount.getCurrency()) {
                        throw new BusinessException(
                                        "Cannot transfer between accounts with different currencies: "
                                                        + sourceAccount.getCurrency() + " → "
                                                        + targetAccount.getCurrency());
                }

                // 4. Validate: sufficient balance
                if (sourceAccount.getBalance().compareTo(request.amount()) < 0) {
                        throw new BusinessException(
                                        "Insufficient balance. Available: " + sourceAccount.getBalance()
                                                        + ", requested: " + request.amount());
                }

                // 5. Execute: debit source, credit target
                sourceAccount.setBalance(sourceAccount.getBalance().subtract(request.amount()));
                targetAccount.setBalance(targetAccount.getBalance().add(request.amount()));

                bankAccountRepository.save(sourceAccount);
                bankAccountRepository.save(targetAccount);

                // 6. Generate unique reference
                String reference = UniqueGeneratorHelper.generateUniqueValue(
                                () -> "TXN" + generateRandomNumber(12),
                                transactionRepository::existsByReference);

                // 7. Record the transaction
                Transaction transaction = Transaction.builder()
                                .sourceBankAccount(sourceAccount)
                                .targetBankAccount(targetAccount)
                                .amount(request.amount())
                                .transactionStatus(TransactionStatus.SUCCESS)
                                .reference(reference)
                                .description(request.description())
                                .build();

                Transaction savedTransaction = transactionRepository.save(transaction);

                eventPublisher.publishEvent(new TransferCompletedEvent(
                                savedTransaction.getPublicId(),
                                sourceAccount.getIban(),
                                targetAccount.getIban(),
                                request.amount(),
                                sourceAccount.getCurrency().name(),
                                reference,
                                LocalDateTime.now()));

                return TransactionResponse.fromEntity(savedTransaction);
        }

        @Override
        @Transactional(readOnly = true)
        public TransactionResponse getTransactionByPublicId(UUID publicId) {
                Transaction transaction = transactionRepository.findByPublicId(publicId)
                                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "publicId", publicId));

                verifyTransactionAccess(transaction);

                return TransactionResponse.fromEntity(transaction);
        }

        @Override
        @Transactional(readOnly = true)
        public PagedResponse<TransactionResponse> getTransactionsByAccountPublicId(UUID accountPublicId, int page, int size) {
                BankAccount account = bankAccountRepository.findByPublicId(accountPublicId)
                        .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "publicId",
                                accountPublicId));

                verifyAccountOwnership(account);

                Pageable pageable = PageRequest.of(page, size);
                Page<Transaction> transactionPage = transactionRepository
                        .findBySourceBankAccountPublicIdOrTargetBankAccountPublicIdOrderByTransactionDateDesc(
                                accountPublicId, accountPublicId, pageable);

                return new PagedResponse<>(
                        transactionPage.getContent().stream().map(TransactionResponse::fromEntity).toList(),
                        transactionPage.getNumber(),
                        transactionPage.getSize(),
                        transactionPage.getTotalElements(),
                        transactionPage.getTotalPages(),
                        transactionPage.isLast()
                );
        }

        @Override
        @Transactional(readOnly = true)
        public TransactionResponse getTransactionByReference(String reference) {
                Transaction transaction = transactionRepository.findByReference(reference)
                                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "reference",
                                                reference));

                verifyTransactionAccess(transaction);

                return TransactionResponse.fromEntity(transaction);
        }

        private void verifyAccountOwnership(BankAccount account) {
                String currentUserId = SecurityUtils.getCurrentKeycloakUserId();
                if (!currentUserId.equals(account.getCustomer().getKeycloakUserId())) {
                        throw new BusinessException("You do not have permission to access this resource");
                }
        }

        private void verifyTransactionAccess(Transaction transaction) {
                String currentUserId = SecurityUtils.getCurrentKeycloakUserId();
                boolean isSource = currentUserId.equals(
                                transaction.getSourceBankAccount().getCustomer().getKeycloakUserId());
                boolean isTarget = currentUserId.equals(
                                transaction.getTargetBankAccount().getCustomer().getKeycloakUserId());
                if (!isSource && !isTarget) {
                        throw new BusinessException("You do not have permission to access this transaction");
                }
        }
}
