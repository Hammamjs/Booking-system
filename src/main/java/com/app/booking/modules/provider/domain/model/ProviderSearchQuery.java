package com.app.booking.modules.provider.domain.model;

import com.app.booking.core.domain.pagination.PaginationRequest;

public record ProviderSearchQuery(
        ProviderSearchCriteria criteria,
        PaginationRequest pagination
) {
}
