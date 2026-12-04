package com.app.booking.modules.provider.presentation.dto;

import com.app.booking.core.domain.pagination.SortDirection;
import com.app.booking.modules.provider.domain.model.Type;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ProviderQueryRequest(
        String query,

        @Min(0)
        Integer page,

        @Min(0)
        @Max(100)
        Integer size,

        String sortBy,

        Type type,

        SortDirection sortDirection
) {
}
