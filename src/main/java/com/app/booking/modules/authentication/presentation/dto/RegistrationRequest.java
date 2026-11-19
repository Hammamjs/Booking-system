package com.app.booking.modules.authentication.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegistrationRequest(
        @NotBlank(message = "Username is required field")
        String username,

        @NotBlank(message = "Email is required field")
        @Email(message = "Invalid email format")
        String email,


        String password
) {
}
