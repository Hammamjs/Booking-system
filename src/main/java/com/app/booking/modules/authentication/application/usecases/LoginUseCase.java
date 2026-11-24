package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.LoginCommand;
import com.app.booking.modules.authentication.application.dto.LoginResult;
import com.app.booking.modules.authentication.application.port.out.JwtToken;
import com.app.booking.modules.authentication.application.port.out.RefreshTokenGenerator;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.exception.InvalidCredentialsException;
import com.app.booking.modules.authentication.domain.model.RefreshToken;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.domain.repository.RefreshTokenRepository;
import com.app.booking.modules.authentication.domain.valueObject.TokenHash;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.exception.EmailNotVerifiedException;
import com.app.booking.modules.user.api.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;

@RequiredArgsConstructor
@Component
public class LoginUseCase implements UseCase<LoginCommand, LoginResult> {

    private final UserApi userApi;

    private final CredentialRepository credentialRepo;
    private final RefreshTokenRepository refreshTokenRepo;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final TokenHasher hasher;
    private final JwtToken token;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;


    @Override
    public LoginResult execute(LoginCommand command) {
        var user = userApi.findByEmail(command.email());

        if (user == null) {
            throw new UserNotFoundException();
        }

        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException();
        }

        var credential = credentialRepo.findByUserId(user.id());

        if (credential.isEmpty()) {
            throw new InvalidCredentialsException();
        }

        boolean isMatch = passwordEncoder.matches(command.password(), credential.get().getPasswordHash().value());

        if (!isMatch) {
            throw new InvalidCredentialsException();
        }

        // we need to issue credentials
        // send to the client
        var accessToken = token.generateAccessToken(user.id());
        // saved to the db
        var rawRefreshToken = refreshTokenGenerator.generate();
        var tokenHash = hasher.hash(rawRefreshToken);


        var refreshToken = RefreshToken.create(
                user.id(),
                new TokenHash(tokenHash),
                clock
        );
        

        // save refresh token
        refreshTokenRepo.save(refreshToken);


        return new LoginResult(accessToken, rawRefreshToken, user);
    }

}
