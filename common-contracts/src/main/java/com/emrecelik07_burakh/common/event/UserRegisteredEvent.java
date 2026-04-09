package com.emrecelik07_burakh.common.event;

import java.time.LocalDateTime;

public record UserRegisteredEvent(
        String keycloakUserId,
        String username,
        String email,
        String fullName,
        LocalDateTime timestamp) {
}
