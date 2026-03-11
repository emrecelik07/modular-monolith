package com.emrecelik07_burakh.gateway.model.dto.user;

import java.util.UUID;

public record GetUserResponse (
    UUID id,
    String username,
    String fullName,
    String email,
    String phoneNumber
) {}
