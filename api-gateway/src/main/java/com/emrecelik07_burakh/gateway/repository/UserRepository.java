package com.emrecelik07_burakh.gateway.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.emrecelik07_burakh.gateway.model.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    User findByKeycloakUserId(String keycloakUserId);

    void deleteByKeycloakUserId(String keycloakUserId);
}
