package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.port.out.ActivationTokenStore;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.exception.InvalidActivationLinkException;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredTokenException;
import com.app.booking.modules.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivateAccountUseCase implements UseCase<String, String> {
    private final ActivationTokenStore tokenStore;
    private final UserApi userApi;
    private final TokenHasher hasher;

    @Override
    public String execute(String token) {

        if (token == null || token.isBlank()) {
            throw new InvalidActivationLinkException();
        }

        String tokenHash = hasher.hash(token);

        UUID userId = tokenStore.findByTokenHash(tokenHash).orElseThrow(InvalidOrExpiredTokenException::new);

        var user = userApi.findById(userId);

        if (!user.isEmailVerified()) {
            userApi.setVerified(userId);
        }

        // Remove from cache
        tokenStore.deleteByTokenHash(tokenHash);

        return "Account has been verified";
    }
}
