package com.app.booking.modules.user.presentation.dto;

import com.app.booking.core.domain.pagination.SortDirection;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UserSearchRequest(
        String query,
        Boolean deleted,

        @Min(0)
        Integer page,

        @Min(1)
        @Max(100)
        Integer size,

        String sortBy,

        SortDirection direction
) {
}
