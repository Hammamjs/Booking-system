package com.app.booking.modules.provider.presentation.mapper;

import com.app.booking.core.domain.pagination.PaginationRequest;
import com.app.booking.core.domain.pagination.SortDirection;
import com.app.booking.modules.provider.application.command.CreateProviderCommand;
import com.app.booking.modules.provider.application.command.UpdateProviderCommand;
import com.app.booking.modules.provider.domain.model.ProviderSearchCriteria;
import com.app.booking.modules.provider.domain.model.ProviderSearchQuery;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import com.app.booking.modules.provider.presentation.dto.CreateProviderRequest;
import com.app.booking.modules.provider.presentation.dto.MarkApprovedRequest;
import com.app.booking.modules.provider.presentation.dto.ProviderQueryRequest;
import com.app.booking.modules.provider.presentation.dto.UpdateProviderRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ProviderRequestMapper {
    public CreateProviderCommand toCreateCommand(CreateProviderRequest request) throws IOException {

        return new CreateProviderCommand(
                request.type(),
                request.profileImage().getBytes(),
                request.profileImage().getContentType(),
                request.title(),
                request.description(),
                request.contactEmail()
        );
    }

    public ProviderSearchQuery toSearchQuery(ProviderQueryRequest request) {
        var criteria = new ProviderSearchCriteria(
                request.query()
        );

        var pagination = new PaginationRequest(
                request.page() != null ? request.page() : 0,
                request.size() != null ? request.size() : 10,
                request.sortBy() != null ? request.sortBy() : "createdAt",
                request.sortDirection() != null ? request.sortDirection() : SortDirection.DESC
        );

        return new ProviderSearchQuery(criteria, pagination);
    }

    public UpdateProviderCommand toUpdateProviderCommand(UpdateProviderRequest request) {
        return new UpdateProviderCommand(request.contactEmail(), request.title(), request.description(), request.content(), request.contentType());
    }

    public ProviderId toMarkProviderCommand(MarkApprovedRequest request) {
        return new ProviderId(request.id());
    }


}
