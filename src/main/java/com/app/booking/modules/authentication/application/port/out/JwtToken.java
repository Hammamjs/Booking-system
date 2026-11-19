package com.app.booking.modules.authentication.application.port.out;

import java.util.UUID;

public interface JwtToken {
    String generateAccessToken(UUID userId);

    String extractSubject(String token);

    boolean isValid(String token);

}
