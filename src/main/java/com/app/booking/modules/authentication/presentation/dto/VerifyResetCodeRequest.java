package com.app.booking.modules.authentication.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VerifyResetCodeRequest(
        @NotBlank(message = "Reset code is missing")
        String code,

        @Email(message = "Email is missing")
        String email
) {
}
