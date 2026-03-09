package com.emrecelik07_burakh.common.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerCreatedEvent(
        UUID customerPublicId,
        String fullName,
        String email,
        String keycloakUserId,
        LocalDateTime timestamp) {
}
