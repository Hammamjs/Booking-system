package com.app.booking.core.domain.pagination;

public record PaginationRequest(
        int page,
        int size,
        String sortBy,
        SortDirection direction
) {

    public PaginationRequest {

        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }

        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "createdAt";
        }

        if (direction == null) {
            direction = SortDirection.DESC;
        }
    }

}
