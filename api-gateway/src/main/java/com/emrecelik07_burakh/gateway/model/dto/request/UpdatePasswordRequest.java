package com.emrecelik07_burakh.gateway.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePasswordRequest (

        @NotBlank(message = "Old password is required")
        @Size(min = 8, max = 100, message = "Invalid old password") 
        String oldPassword,
    
        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100, message = "Invalid new password") 
        String newPassword
) {}
