package com.app.booking.modules.user.presentation.mapper;

import com.app.booking.core.domain.pagination.PaginationRequest;
import com.app.booking.core.domain.pagination.SortDirection;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.application.command.UpdateUserCommand;
import com.app.booking.modules.user.domain.model.UserSearchCriteria;
import com.app.booking.modules.user.domain.model.UserSearchQuery;
import com.app.booking.modules.user.presentation.dto.CreateUserRequest;
import com.app.booking.modules.user.presentation.dto.UpdateUserRequest;
import com.app.booking.modules.user.presentation.dto.UserSearchRequest;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserRequestMapper {
    public CreateUserCommand toCreateCommand(
            CreateUserRequest request
    ) {
        return new CreateUserCommand(request.email(), request.username(), request.role());
    }

    public UpdateUserCommand toUpdateCommand(UUID id, UpdateUserRequest request) {
        return new UpdateUserCommand(id, request.username());
    }

    public UserSearchQuery toSearchQuery(UserSearchRequest request) {
        var criteria = new UserSearchCriteria(request.query(), request.deleted());

        var pagination = new PaginationRequest(
                request.page() != null ? request.page() : 0,
                request.size() != null ? request.size() : 10,
                request.sortBy() != null ? request.sortBy() : "createdAt",
                request.direction() != null ? request.direction() : SortDirection.DESC
        );
        return new UserSearchQuery(criteria, pagination);
    }

    ;
}
