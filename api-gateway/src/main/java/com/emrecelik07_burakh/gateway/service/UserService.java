package com.emrecelik07_burakh.gateway.service;

import com.emrecelik07_burakh.gateway.model.dto.user.CreateUserRequest;
import com.emrecelik07_burakh.gateway.model.dto.user.GetUserResponse;
import com.emrecelik07_burakh.gateway.model.entity.User;

public interface UserService {

    void createUser(CreateUserRequest request);

    GetUserResponse getUserByKeycloakUserId(String keycloakUserId);

    User getUserEntityByKeycloakId(String keycloakUserId);

    User getUserEntityByEmail(String email);

    void deleteUser(String keycloakUserId);
}
