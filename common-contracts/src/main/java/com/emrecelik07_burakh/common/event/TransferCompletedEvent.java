package com.emrecelik07_burakh.common.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferCompletedEvent(
        UUID transactionPublicId,
        String sourceIban,
        String targetIban,
        BigDecimal amount,
        String currency,
        String reference,
        LocalDateTime timestamp) {
}
