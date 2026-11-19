package com.app.booking.modules.authentication.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required field")
        String password
) {
}
