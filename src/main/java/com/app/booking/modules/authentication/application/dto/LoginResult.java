package com.app.booking.modules.authentication.application.dto;

import com.app.booking.modules.user.api.dtos.UserResult;

public record LoginResult(
        String accessToken,
        String refreshToken,
        UserResult user
) {
}
