package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredTokenException;
import com.app.booking.modules.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ActivateAccountUseCase implements UseCase<String, String> {
    private final TokenStore tokenStore;
    private final UserApi userApi;
    private final TokenHasher hasher;

    @Override
    public String execute(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidOrExpiredTokenException();
        }

        String tokenHash = hasher.hash(rawToken);


        UUID userId = tokenStore.findByTokenHash(tokenHash).orElseThrow(InvalidOrExpiredTokenException::new);

        var user = userApi.findById(userId);

        if (!user.isEmailVerified()) {
            userApi.setVerified(user.id());
        }

        // Remove from cache
        tokenStore.deleteByTokenHash(tokenHash);

        return "Account has been verified";
    }
}
