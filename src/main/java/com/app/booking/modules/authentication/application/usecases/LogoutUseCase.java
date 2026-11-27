package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.LogoutCommand;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Component
@RequiredArgsConstructor
@Transactional
public class LogoutUseCase implements UseCase<LogoutCommand, Void> {

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenHasher hasher;
    private final Clock clock;

    @Override
    public Void execute(LogoutCommand command) {
        if (command.refreshToken() == null || command.refreshToken().isBlank()) {
            return null;
        }
        String tokenHash = hasher.hash(command.refreshToken());
        refreshTokenRepository.findByTokenHash(tokenHash).
                filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> {
                    token.revoke(clock);
                    refreshTokenRepository.save(token);
                });
        return null;
    }
}
