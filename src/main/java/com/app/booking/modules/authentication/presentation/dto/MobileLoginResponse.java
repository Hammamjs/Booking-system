package com.app.booking.modules.authentication.presentation.dto;

import com.app.booking.modules.user.api.dtos.UserResult;

public record MobileLoginResponse(
        String accessToken,
        String refreshToken,
        UserResult user
) {
}
