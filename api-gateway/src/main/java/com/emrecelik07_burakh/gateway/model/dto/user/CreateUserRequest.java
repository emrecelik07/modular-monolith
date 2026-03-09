package com.emrecelik07_burakh.gateway.model.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest (

        @NotBlank(message = "Keycloak ID is required")
        @Size(min = 36, max = 36, message = "Keycloak ID must be a valid UUID")
        String KeycloakId,

        @NotBlank(message = "Username is required") 
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters") 
        String username,

        @NotBlank(message = "Email is required") 
        @Email(message = "Email must be a valid email address") 
        String email,

        @NotBlank(message = "Password is required") 
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters") 
        String password,

        @NotBlank(message = "Phone number is required") 
        @Size(min = 10, max = 20, message = "Phone number must be between 10 and 20 characters") 
        String phoneNumber,

        @NotBlank(message = "First name is required") 
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters") 
        String firstName,

        @NotBlank(message = "Last name is required") 
        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters") 
        String lastName
) {
    
}
