package com.app.booking.modules.user.api.dtos;

import com.app.booking.modules.user.domain.model.Role;
import com.app.booking.modules.user.domain.model.User;

import java.time.Instant;
import java.util.UUID;

public record UserResult(
        UUID id,
        String username,
        String email,
        Role role,
        boolean isEmailVerified,
        Boolean deleted,
        Instant deletedAt
) {
    public static UserResult toResponse(User user) {
        return new UserResult(
                user.getId().value(),
                user.getUsername().value(),
                user.getEmail().value(),
                user.getRole(),
                user.getEmailVerified(),
                user.deleted(),
                user.getDeletedAt()
        );
    }
}
