package com.app.booking.modules.authentication.infrastructure.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CurrentUser {
    public UUID getId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (
                authentication == null ||
                        !authentication.isAuthenticated() ||
                        !((authentication.getPrincipal()) instanceof String userId)
        ) {
            throw new IllegalArgumentException("User is not authentication");
        }

        return UUID.fromString(authentication.getName());
    }
}
