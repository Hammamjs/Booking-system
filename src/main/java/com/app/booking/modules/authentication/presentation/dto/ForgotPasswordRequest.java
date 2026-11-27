package com.app.booking.modules.authentication.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @NotBlank(message = "Email is required field")
        String email
) {
}
