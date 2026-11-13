package com.app.booking.modules.user.domain.model;

import com.app.booking.core.domain.pagination.PaginationRequest;

public record UserSearchQuery(
        UserSearchCriteria criteria,
        PaginationRequest request
) {
}
