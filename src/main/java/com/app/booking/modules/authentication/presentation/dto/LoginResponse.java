package com.app.booking.modules.authentication.presentation.dto;

import com.app.booking.modules.user.api.dtos.UserResult;

public record LoginResponse(
        String accessToken,
        UserResult user
) {
}
