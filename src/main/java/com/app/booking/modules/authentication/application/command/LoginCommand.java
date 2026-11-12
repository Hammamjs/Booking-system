package com.app.booking.modules.authentication.application.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginCommand(
        @NotBlank(message = "Email is required field")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required field")
        String password
) {
}
