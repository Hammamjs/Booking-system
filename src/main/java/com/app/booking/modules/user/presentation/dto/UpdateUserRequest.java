package com.app.booking.modules.user.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
        @NotBlank(message = "username is required field")
        String username
) {
}
