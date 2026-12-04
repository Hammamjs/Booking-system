package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DeleteProviderUseCase implements UseCase<ProviderId, Void> {

    private final ProviderRepository repository;

    @Override
    @Transactional
    public Void execute(ProviderId providerId) {
        repository.delete(providerId.value());
        return null;
    }
}
