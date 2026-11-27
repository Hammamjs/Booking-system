package com.app.booking.modules.authentication.presentation.dto;

import com.app.booking.modules.authentication.presentation.validation.PasswordMatches;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@PasswordMatches
public record ResetPasswordRequest(
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "New password cannot be empty")
        String newPassword,

        @NotBlank(message = "Password confirmation cannot be empty")
        String confirmPassword
) implements PasswordConfirmation {
}
