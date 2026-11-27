package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.RefreshTokenCommand;
import com.app.booking.modules.authentication.application.dto.LoginResult;
import com.app.booking.modules.authentication.application.port.out.JwtToken;
import com.app.booking.modules.authentication.application.port.out.RefreshTokenGenerator;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.exception.RefreshTokenNotFoundException;
import com.app.booking.modules.authentication.domain.model.RefreshToken;
import com.app.booking.modules.authentication.domain.repository.RefreshTokenRepository;
import com.app.booking.modules.authentication.domain.valueObject.TokenHash;
import com.app.booking.modules.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Component
@RequiredArgsConstructor
public class RefreshTokenUseCase implements UseCase<RefreshTokenCommand, LoginResult> {
    private final RefreshTokenGenerator tokenGenerator;
    private final JwtToken token;
    private final RefreshTokenRepository repository;
    private final TokenHasher hasher;
    private final UserApi userApi;
    private final Clock clock;

    @Override
    @Transactional
    public LoginResult execute(RefreshTokenCommand command) {
        String tokenHash = hasher.hash(command.rawToken());
        // we need to check if token exists
        RefreshToken refreshToken = repository.findByTokenHashForUpdate(tokenHash).orElseThrow(RefreshTokenNotFoundException::new);

        refreshToken.ensureUsable(clock);
        // sign old token as revoked
        refreshToken.revoke(clock);

        // save revoked token to db
        repository.save(refreshToken);

        var user = userApi.findById(refreshToken.getUserId());


        // generate new refreshToken
        String rawToken = tokenGenerator.generate();
        String newTokenHash = hasher.hash(rawToken);

        // generate access token
        String newAccessToken = token.generateAccessToken(user.id());

        // save new refresh token to db

        RefreshToken newRefreshToken = RefreshToken.create(
                user.id(),
                new TokenHash(newTokenHash),
                clock
        );

        repository.save(newRefreshToken);

        return new LoginResult(
                newAccessToken,
                rawToken,
                user
        );
    }
}
