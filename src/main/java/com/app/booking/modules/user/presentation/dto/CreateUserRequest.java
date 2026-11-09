package com.app.booking.modules.user.presentation.dto;

import com.app.booking.modules.user.domain.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "User email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "User name is required")
        @Size(min = 3, max = 30, message = "User must be between 3 and 30 characters")
        String username,

        @NotNull(message = "Role is required")
        Role role
) {
}
