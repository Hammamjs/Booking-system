package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.events.ForgotPasswordEmailEvent;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.model.StoredToken;
import com.app.booking.modules.authentication.domain.model.TokenStatus;
import com.app.booking.modules.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class ForgotPasswordUseCase implements UseCase<String, Void> {
    private final SecureRandom secureRandom = new SecureRandom();

    private final UserApi userApi;
    private final TokenHasher hasher;
    private final TokenStore tokenStore;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public Void execute(String email) {

        var user = userApi.findByEmail(email);

        if (user.deleted() || user.deletedAt() != null) {
            return null;
        }

        String code = generateCode();

        String codeHash = hasher.hash(code);

        int EXPIRATION_MINUTES = 15;

        StoredToken token = new StoredToken(codeHash, TokenStatus.PENDING);

        tokenStore.savedByUserId(token, user.id(), Duration.ofMinutes(EXPIRATION_MINUTES));

        applicationEventPublisher.publishEvent(
                new ForgotPasswordEmailEvent(user.email(), user.username(), code, EXPIRATION_MINUTES)
        );

        return null;
    }

    private String generateCode() {

        int code = secureRandom.nextInt(1_000_000);

        return String.format("%06d", code);
    }
}
