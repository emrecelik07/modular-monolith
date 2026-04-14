package com.emrecelik07_burakh.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import com.emrecelik07_burakh.gateway.model.dto.user.GetUserResponse;
import com.emrecelik07_burakh.gateway.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public ResponseEntity<GetUserResponse> getById(@AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal) {
        
        String keycloakUserId = principal.getAttribute("sub"); // Get keycloak user ID from token

        return new ResponseEntity<GetUserResponse>
        (userService.getUserByKeycloakUserId(keycloakUserId), HttpStatus.OK);
    }

    @DeleteMapping("/me")
    public ResponseEntity<String> deleteUser(@AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal) {
        
        String keycloakUserId = principal.getAttribute("sub");
        
        userService.deleteUser(keycloakUserId);
        return new ResponseEntity<>("User deleted successfully", HttpStatus.OK);
    }

}
