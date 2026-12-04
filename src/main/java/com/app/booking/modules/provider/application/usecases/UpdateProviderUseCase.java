package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.port.out.FileStorage;
import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.api.AuthenticationApi;
import com.app.booking.modules.provider.application.command.UpdateProviderCommand;
import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.exception.ProviderNotExistException;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Transactional
@RequiredArgsConstructor
public class UpdateProviderUseCase implements UseCase<UpdateProviderCommand, ProviderResult> {
    private final Logger logger = LoggerFactory.getLogger(UpdateProviderUseCase.class);

    private final ProviderRepository repository;
    private final AuthenticationApi authenticationApi;
    private final FileStorage fileStorage;
    private final ProviderResultMapper mapper;

    @Override
    public ProviderResult execute(UpdateProviderCommand command) {
        var provider = repository.findByOwnerUserId(authenticationApi.getCurrentUserId()).orElseThrow(ProviderNotExistException::new);

        if (command.title() != null) {
            provider.updateTitle(command.title());
        }

        if (command.description() != null) {
            provider.updateDescription(command.description());
        }

        if (command.contactEmail() != null) {
            provider.updateContactEmail(command.contactEmail());
        }

        String oldImageKey = provider.getProfileImgKey();

        if (command.contentType() != null && command.content().length > 0) {

            String newKey = "providers/" + UUID.randomUUID() + ".jpg";

            fileStorage.uploads(newKey, command.content(), command.contentType());

            provider.updateProfileImgKey(newKey);


        }
        Provider savedProvider = repository.save(provider);

        if (oldImageKey != null && !oldImageKey.isBlank() && !oldImageKey.equals(provider.getProfileImgKey())) {
            try {
                // remove old image
                fileStorage.delete(oldImageKey);
            } catch (RuntimeException ex) {
                // we should log the error
                logger.warn("Failed to delete old provider image key {}", oldImageKey, ex);
            }
        }

        return mapper.toResult(savedProvider);
    }

}
