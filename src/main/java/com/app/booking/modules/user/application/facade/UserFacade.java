package com.app.booking.modules.user.application.facade;

import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.application.command.UpdateUserCommand;
import com.app.booking.modules.user.application.usecases.*;
import com.app.booking.modules.user.domain.model.UserSearchQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserFacade {
    private final FindAllUsersUseCase findAll;
    private final CreateUserUseCase createUser;
    private final FindByIdUseCase findById;
    private final DeleteUserByIdUseCase deleteById;
    private final UpdateUserUseCase update;


    public UserResult create(CreateUserCommand dto) {
        return this.createUser.execute(dto);
    }

    public PaginationResult<UserResult> findAll(UserSearchQuery query) {
        return this.findAll.execute(query);
    }

    public UserResult findById(UUID id) {
        return this.findById.execute(id);
    }

    public void deleteById(UUID id) {
        this.deleteById.execute(id);
    }

    public UserResult updateById(UpdateUserCommand command) {
        return this.update.execute(command);
    }
}
