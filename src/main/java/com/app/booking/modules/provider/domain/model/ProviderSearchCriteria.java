package com.app.booking.modules.provider.domain.model;

public record ProviderSearchQuery(
        String query,
        Type type,
        Boolean approved
) {
}
