package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.port.out.FileStorage;
import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.api.AuthenticationApi;
import com.app.booking.modules.authentication.api.ForbiddenException;
import com.app.booking.modules.provider.application.command.CreateProviderCommand;
import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.exception.ProviderAlreadyExistsException;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.domain.valueObject.UserId;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@RequiredArgsConstructor
@Component
public class CreateProviderUseCase implements UseCase<CreateProviderCommand, ProviderResult> {

    private final ProviderRepository repository;
    private final AuthenticationApi authenticationApi;
    private final FileStorage fileStorage;
    private final ProviderResultMapper mapper;
    private final UserApi userApi;

    @Override
    public ProviderResult execute(CreateProviderCommand command) {

        UUID getCurrentUserId = authenticationApi.getCurrentUserId();

        // we need to ensure the provider not exits
        if (repository.findByOwnerUserId(getCurrentUserId).isPresent()) {
            throw new ProviderAlreadyExistsException();
        }

        // we need to prevent ADMIN to create his own provider profile

        var user = userApi.findById(getCurrentUserId);

        if (user.role() == Role.ADMIN) {
            throw new ForbiddenException();
        }

        String key = null;

        if (command.profileImageContentType() != null && command.profileImage().length > 0) {

            key = "providers/" + UUID.randomUUID();

            if (command.profileImageContentType().equals("application/pdf")) {
                key += ".pdf";
            } else {
                key += ".jpg";
            }

            fileStorage.uploads(
                    key,
                    command.profileImage(),
                    command.profileImageContentType()
            );

        }

        var provider = Provider.create(
                new UserId(getCurrentUserId),
                command.type(),
                command.title(),
                command.description(),
                command.contactEmail(),
                key
        );

        repository.save(provider);


        return mapper.toResult(provider);

    }
}
