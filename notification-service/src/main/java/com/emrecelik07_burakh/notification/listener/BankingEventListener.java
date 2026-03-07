package com.emrecelik07_burakh.notification.listener;

import com.emrecelik07_burakh.common.event.CustomerCreatedEvent;
import com.emrecelik07_burakh.common.event.DepositCompletedEvent;
import com.emrecelik07_burakh.common.event.TransferCompletedEvent;
import com.emrecelik07_burakh.common.event.WithdrawCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BankingEventListener {

    private static final Logger log = LoggerFactory.getLogger(BankingEventListener.class);

    @EventListener
    public void handleCustomerCreated(CustomerCreatedEvent event) {
        log.info("[NOTIFICATION] Customer created: {} ({}) — Keycloak: {}",
                event.fullName(), event.email(), event.keycloakUserId());
    }

    @EventListener
    public void handleTransferCompleted(TransferCompletedEvent event) {
        log.info("[NOTIFICATION] Transfer completed: {} → {} | Amount: {} {} | Ref: {}",
                event.sourceIban(), event.targetIban(),
                event.amount(), event.currency(), event.reference());
    }

    @EventListener
    public void handleDepositCompleted(DepositCompletedEvent event) {
        log.info("[NOTIFICATION] Deposit: {} to IBAN {} | New balance: {}",
                event.amount(), event.iban(), event.newBalance());
    }

    @EventListener
    public void handleWithdrawCompleted(WithdrawCompletedEvent event) {
        log.info("[NOTIFICATION] Withdrawal: {} from IBAN {} | New balance: {}",
                event.amount(), event.iban(), event.newBalance());
    }
}
