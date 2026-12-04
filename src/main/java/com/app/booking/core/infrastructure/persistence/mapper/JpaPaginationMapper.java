package com.app.booking.core.infrastructure.persistence.mapper;

import com.app.booking.core.domain.pagination.PaginationRequest;
import com.app.booking.core.domain.pagination.PaginationResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class JpaPaginationMapper {

    private JpaPaginationMapper() {
    }

    public static Pageable toPageable(PaginationRequest request, Set<String> allowedSortFields) {
        return toPageable(request, toIdentityMap(allowedSortFields));
    }

    public static Pageable toPageable(PaginationRequest request, Map<String, String> allowedSortFields) {
        String property = allowedSortFields.get(request.sortBy());

        if (property == null) {
            throw new IllegalArgumentException("Invalid sort field");
        }
        Sort.Direction direction = Sort.Direction.valueOf(request.direction().name());

        return PageRequest.of(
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

    private static Map<String, String> toIdentityMap(Set<String> fields) {
        return fields.stream().collect(
                Collectors.toUnmodifiableMap(
                        Function.identity(),
                        Function.identity()
                )
        );
    }
}
