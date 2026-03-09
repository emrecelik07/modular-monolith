package com.emrecelik07_burakh.gateway.service.impl;

import org.springframework.stereotype.Service;

import com.emrecelik07_burakh.gateway.mapper.UserMapper;
import com.emrecelik07_burakh.gateway.model.dto.user.CreateUserRequest;
import com.emrecelik07_burakh.gateway.model.dto.user.GetUserResponse;
import com.emrecelik07_burakh.gateway.model.entity.User;
import com.emrecelik07_burakh.gateway.repository.UserRepository;
import com.emrecelik07_burakh.gateway.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public void createUser(CreateUserRequest request) {
        // Map request to user entity
        User user = UserMapper.toUser(request);

        // Save user to database
        userRepository.save(user);
        
        log.info("User created successfully with ID: {} and Keycloak ID: {}", user.getId(), user.getKeycloakUserId());
    }

    @Override
    public GetUserResponse getUserByKeycloakUserId(String keycloakUserId) {
        
        // TODO: Implement username
        User user = userRepository.findByKeycloakUserId(keycloakUserId);
        
        if (user == null) {
            log.warn("User not found for Keycloak ID: {}", keycloakUserId);
            throw new RuntimeException("User not found");
        }
        
        return UserMapper.toGetUserResponse(user);
    }

}
