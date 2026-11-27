package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.VerifyResetCodeCommand;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredResetCodeException;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredTokenException;
import com.app.booking.modules.authentication.domain.model.StoredToken;
import com.app.booking.modules.authentication.domain.model.TokenStatus;
import com.app.booking.modules.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VerifyResetCodeUseCase implements UseCase<VerifyResetCodeCommand, String> {


    private final UserApi userApi;
    private final TokenStore tokenStore;
    private final TokenHasher hasher;

    @Override
    public String execute(VerifyResetCodeCommand command) {

        var user = userApi.findByEmail(command.email());

        UUID id = user.id();

        StoredToken token = tokenStore.findByUserId(id).orElseThrow(InvalidOrExpiredResetCodeException::new);

        String submittedHash = hasher.hash(command.code());

        // prevent reuse
        if (token.status() == TokenStatus.VERIFIED) {
            throw new InvalidOrExpiredTokenException();
        }

        // compare submitted code with stored hash
        if (!submittedHash.equals(token.tokenHash())) {
            throw new InvalidOrExpiredTokenException();
        }

        StoredToken newTokenStatus = new StoredToken(token.tokenHash(), TokenStatus.VERIFIED);

        // mark status as VERIFIED
        tokenStore.savedByUserId(newTokenStatus, id, Duration.ofMinutes(15));

        return "You can reset your password";
    }
}
