package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.model.ProviderSearchQuery;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class FindProvidersUseCase implements UseCase<ProviderSearchQuery, PaginationResult<ProviderResult>> {
    private final ProviderRepository repository;
    private final ProviderResultMapper mapper;

    @Override
    public PaginationResult<ProviderResult> execute(ProviderSearchQuery command) {
        Objects.requireNonNull(command, "Command must not be null");
        var result = repository.findAll(command);
        return new PaginationResult<>(
                result.content().stream().map(mapper::toResult).toList(),
                result.totalElements(),
                result.totalPages(),
                result.page(),
                result.size(),
                result.first(),
                result.last(),
                result.empty()

        );
    }
}
