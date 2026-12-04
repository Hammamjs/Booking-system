package com.app.booking.modules.provider.presentation.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MarkApprovedRequest(
        @NotNull
        UUID id
) {
}
