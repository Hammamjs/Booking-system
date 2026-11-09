package com.app.booking.modules.user.presentation.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record GetByIdRequest(
        @NotBlank(message = "Id is required field")
        UUID id
) {
}
