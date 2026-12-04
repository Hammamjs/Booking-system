package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.exception.ProviderNotExistException;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
public class MarkProviderAsApprovedUseCase implements UseCase<ProviderId, ProviderResult> {
    private final ProviderRepository repository;
    private final ProviderResultMapper mapper;

    @Override
    public ProviderResult execute(ProviderId id) {
        var provider = repository.findById(id.value()).orElseThrow(ProviderNotExistException::new);

        provider.approve();

        var savedProvider = repository.save(provider);

        return mapper.toResult(savedProvider);
    }
}
