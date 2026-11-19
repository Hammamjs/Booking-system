package com.app.booking.modules.authentication.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        long accessTokenExpiration,
        long refreshTokenExpiration
) {
}
