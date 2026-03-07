package com.emrecelik07_burakh.common.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record WithdrawCompletedEvent(
        UUID accountPublicId,
        String iban,
        BigDecimal amount,
        BigDecimal newBalance,
        LocalDateTime timestamp) {
}
