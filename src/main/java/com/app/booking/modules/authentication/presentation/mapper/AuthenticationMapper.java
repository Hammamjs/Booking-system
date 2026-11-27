package com.app.booking.modules.authentication.presentation.mapper;


import com.app.booking.modules.authentication.application.command.*;
import com.app.booking.modules.authentication.presentation.dto.*;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthenticationMapper {

    public LoginCommand toLoginCommand(LoginRequest request) {
        return new LoginCommand(request.email(), request.password());
    }

    public RegistrationCommand toRegistrationCommand(RegistrationRequest request, String baseUrl) {
        return new RegistrationCommand(request.username(), request.email(), request.password(), baseUrl);
    }

    public UpdatePasswordCommand toUpdatePasswordCommand(UpdatePasswordRequest request, UUID userId) {
        return new UpdatePasswordCommand(
                userId,
                request.currentPassword(),
                request.newPassword()
        );
    }

    public VerifyResetCodeCommand toVerifyCodeCommand(VerifyResetCodeRequest request) {
        return new VerifyResetCodeCommand(
                request.email(),
                request.code()
        );
    }

    public ResetPasswordCommand toResetPasswordCommand(ResetPasswordRequest command) {
        return new ResetPasswordCommand(
                command.email(),
                command.newPassword()
        );
    }

}
