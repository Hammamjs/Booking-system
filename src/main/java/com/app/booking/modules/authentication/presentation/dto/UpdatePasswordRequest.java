package com.app.booking.modules.authentication.presentation.dto;

import com.app.booking.modules.authentication.presentation.validation.PasswordMatches;
import jakarta.validation.constraints.NotBlank;

@PasswordMatches
public record UpdatePasswordRequest(
        @NotBlank(message = "Current password is missing")
        String currentPassword,

        @NotBlank(message = "new password is missing")
        String newPassword,

        @NotBlank(message = "Password confirmation is missing")
        String confirmPassword
) implements PasswordConfirmation {
}
