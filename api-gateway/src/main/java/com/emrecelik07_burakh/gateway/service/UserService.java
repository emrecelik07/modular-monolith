package com.emrecelik07_burakh.gateway.service;

import com.emrecelik07_burakh.gateway.model.dto.user.CreateUserRequest;
import com.emrecelik07_burakh.gateway.model.dto.user.GetUserResponse;

public interface UserService {

    void createUser(CreateUserRequest request);

    GetUserResponse getUserByKeycloakUserId(String keycloakUserId);
}
