package com.app.booking.modules.user.infrastructure.persistence.mapper;

import com.app.booking.core.domain.pagination.PaginationRequest;
import com.app.booking.core.domain.pagination.PaginationResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Map;
import java.util.function.Function;

public final class JpaPaginationMapper {
    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of(
            "createdAt",
            "createdAt",

            "updatedAt",
            "updatedAt",

            "username",
            "username",

            "email",
            "email"
    );


    private JpaPaginationMapper() {
    }

    public static Pageable toPageable(PaginationRequest request) {
        String property = ALLOWED_SORT_FIELDS.get(request.sortBy());

        if (property == null) {
            throw new IllegalArgumentException("Invalid sort field");
        }
        Sort.Direction direction = Sort.Direction.valueOf(request.direction().name());

        return org.springframework.data.domain.PageRequest.of(
                request.page(),
                request.size(),
                Sort.by(direction, property)
        );
    }

    public static <S, T> PaginationResult<T> toResult(
            Page<S> page,
            Function<S, T> mapper
    ) {
        return new PaginationResult<>(
                page.getContent().stream().map(mapper).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.isFirst(),
                page.isLast(),
                page.isEmpty()
        );
    }
}
