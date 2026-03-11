package com.emrecelik07_burakh.gateway.mapper;

import java.util.UUID;

import com.emrecelik07_burakh.gateway.model.dto.request.RegisterRequest;
import com.emrecelik07_burakh.gateway.model.dto.user.CreateUserRequest;
import com.emrecelik07_burakh.gateway.model.dto.user.GetUserResponse;
import com.emrecelik07_burakh.gateway.model.entity.User;

public class UserMapper {

    public static CreateUserRequest toCreateUserRequest(RegisterRequest registerRequest, String keycloakId) {
        return new CreateUserRequest(
                keycloakId,
                registerRequest.username(),
                registerRequest.email(),
                registerRequest.password(),
                registerRequest.phoneNumber(),
                registerRequest.firstName(),
                registerRequest.lastName()
        );
    }

    public static User toUser(CreateUserRequest request) {
        return User.builder()
                .id(UUID.randomUUID())
                .keycloakUserId(request.KeycloakId())
                .username(request.username())
                .fullName(request.firstName() + " " + request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .build();
    }

    public static GetUserResponse toGetUserResponse(User user) {
        return new GetUserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber()
            );
    }
}
