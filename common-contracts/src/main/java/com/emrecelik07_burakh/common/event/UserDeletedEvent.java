package com.emrecelik07_burakh.common.event;

import java.time.LocalDateTime;

public record UserDeletedEvent(
        String keycloakUserId,
        String username,
        LocalDateTime timestamp) {
}
