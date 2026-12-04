package com.app.booking.modules.provider.application.facade;

import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.modules.provider.application.command.CreateProviderCommand;
import com.app.booking.modules.provider.application.command.UpdateProviderCommand;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.application.usecases.*;
import com.app.booking.modules.provider.domain.model.ProviderSearchQuery;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProviderFacade {
    private final CreateProviderUseCase createProvider;
    private final FindProvidersUseCase findProviders;
    private final DeleteByOwnerIdUseCase deleteByOwnerId;
    private final DeleteProviderUseCase deleteProvider;
    private final MarkProviderAsApprovedUseCase markProviderAsApproved;
    private final UpdateProviderUseCase updateProvider;


    public ProviderResult create(CreateProviderCommand command) {
        return createProvider.execute(command);
    }

    public PaginationResult<ProviderResult> findAll(ProviderSearchQuery query) {
        return findProviders.execute(query);
    }

    public void deleteByOwnerId() {
        deleteByOwnerId.execute(null);
    }

    public void delete(ProviderId id) {
        deleteProvider.execute(id);
    }

    public ProviderResult markProviderAsApproved(ProviderId id) {
        return markProviderAsApproved.execute(id);
    }

    public ProviderResult updateProvider(UpdateProviderCommand command) {
        return updateProvider.execute(command);
    }

}
