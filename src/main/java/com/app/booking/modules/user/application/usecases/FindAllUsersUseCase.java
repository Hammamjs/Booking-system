package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.domain.model.UserSearchQuery;
import com.app.booking.modules.user.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class FindAllUsersUseCase implements UseCase<UserSearchQuery, PaginationResult<UserResult>> {
    private final UserRepository repo;

    public FindAllUsersUseCase(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public PaginationResult<UserResult> execute(UserSearchQuery command) {

        var result = this.repo.findAll(command.criteria(), command.request());

        return new PaginationResult<>(
                result.content().stream().map(UserResult::toResponse).toList(),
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
