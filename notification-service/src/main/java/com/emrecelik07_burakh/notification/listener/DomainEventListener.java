package com.emrecelik07_burakh.notification.listener;

import com.emrecelik07_burakh.common.event.CustomerCreatedEvent;
import com.emrecelik07_burakh.common.event.CustomerDeactivatedEvent;
import com.emrecelik07_burakh.common.event.DepositCompletedEvent;
import com.emrecelik07_burakh.common.event.TransferCompletedEvent;
import com.emrecelik07_burakh.common.event.UserDeletedEvent;
import com.emrecelik07_burakh.common.event.UserRegisteredEvent;
import com.emrecelik07_burakh.common.event.WithdrawCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

@Component
public class DomainEventListener {

    private static final Logger log = LoggerFactory.getLogger(DomainEventListener.class);

    // ── Banking Events ──────────────────────────────────────────────────

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @RateLimiter(name = "notificationRateLimiter", fallbackMethod = "fallbackNotification")
    public void handleCustomerCreated(CustomerCreatedEvent event) {
        log.info("[NOTIFICATION] Customer created: {} ({}) — Keycloak: {}",
                event.fullName(), event.email(), event.keycloakUserId());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @RateLimiter(name = "notificationRateLimiter", fallbackMethod = "fallbackNotification")
    public void handleTransferCompleted(TransferCompletedEvent event) {
        log.info("[NOTIFICATION] Transfer completed: {} → {} | Amount: {} {} | Ref: {}",
                event.sourceIban(), event.targetIban(),
                event.amount(), event.currency(), event.reference());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @RateLimiter(name = "notificationRateLimiter", fallbackMethod = "fallbackNotification")
    public void handleDepositCompleted(DepositCompletedEvent event) {
        log.info("[NOTIFICATION] Deposit: {} to IBAN {} | New balance: {}",
                event.amount(), event.iban(), event.newBalance());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @RateLimiter(name = "notificationRateLimiter", fallbackMethod = "fallbackNotification")
    public void handleWithdrawCompleted(WithdrawCompletedEvent event) {
        log.info("[NOTIFICATION] Withdrawal: {} from IBAN {} | New balance: {}",
                event.amount(), event.iban(), event.newBalance());
    }

    // ── Gateway / User Lifecycle Events ─────────────────────────────────

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @RateLimiter(name = "notificationRateLimiter", fallbackMethod = "fallbackNotification")
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("[NOTIFICATION] User registered: {} ({}) — Keycloak: {}",
                event.fullName(), event.email(), event.keycloakUserId());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @RateLimiter(name = "notificationRateLimiter", fallbackMethod = "fallbackNotification")
    public void handleUserDeleted(UserDeletedEvent event) {
        log.info("[NOTIFICATION] User deleted: {} — Keycloak: {}",
                event.username(), event.keycloakUserId());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @RateLimiter(name = "notificationRateLimiter", fallbackMethod = "fallbackNotification")
    public void handleCustomerDeactivated(CustomerDeactivatedEvent event) {
        log.info("[NOTIFICATION] Customer deactivated: {} — Keycloak: {}",
                event.customerPublicId(), event.keycloakUserId());
    }

    public void fallbackNotification(Object event, Throwable t) {
        log.warn("[NOTIFICATION FALLBACK] Rate limit exceeded, delaying or dropping notification processing for event: {}", event.getClass().getSimpleName());
    }
}
