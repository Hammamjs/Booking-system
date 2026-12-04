package com.app.booking.modules.provider.application.result;

import java.time.Instant;
import java.util.UUID;

public record ProviderResult(
        UUID id,
        UUID ownerUserId,
        String title,
        String description,
        String profile,
        String contactEmail,
        Instant approvedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
