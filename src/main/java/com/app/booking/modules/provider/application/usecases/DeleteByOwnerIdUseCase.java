package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.infrastructure.security.CurrentUser;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeleteByOwnerIdUseCase implements UseCase<Void, Void> {
    private final ProviderRepository repository;
    private final CurrentUser currentUser;

    @Override
    @Transactional
    public Void execute(Void input) {
        UUID userId = currentUser.getId();

        repository.deleteByOwnerUserId(userId);
        return null;
    }
}
