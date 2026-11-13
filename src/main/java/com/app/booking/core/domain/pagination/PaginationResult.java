package com.app.booking.core.domain.pagination;

import java.util.List;

public record PaginationResult<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int page,
        int size,
        boolean first,
        boolean last,
        boolean empty
) {
}
