package com.app.booking.modules.user.domain.model;

public record UserSearchCriteria(
        String query,
        Boolean deleted
) {
}
