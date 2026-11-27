package com.app.booking.modules.authentication.application.facade;

import com.app.booking.modules.authentication.application.command.*;
import com.app.booking.modules.authentication.application.dto.LoginResult;
import com.app.booking.modules.authentication.application.usecases.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationFacade {
    private final RegistrationUseCase registration;
    private final LoginUseCase login;
    private final ActivateAccountUseCase activateAccount;
    private final RefreshTokenUseCase refreshToken;
    private final UpdatePasswordUseCase updatePassword;
    private final LogoutUseCase logout;

    private final ForgotPasswordUseCase forgotPassword;
    private final VerifyResetCodeUseCase verifyResetCode;
    private final ResetPasswordUseCase resetPassword;

    public String registration(RegistrationCommand command) {
        return registration.execute(command);
    }

    public LoginResult login(LoginCommand command) {
        return login.execute(command);
    }

    public String activate(String tokenHash) {
        return activateAccount.execute(tokenHash);
    }

    public LoginResult refresh(RefreshTokenCommand command) {
        return refreshToken.execute(command);
    }

    public String updatePassword(UpdatePasswordCommand command) {
        return updatePassword.execute(command);
    }

    public void logout(LogoutCommand command) {
        logout.execute(command);
    }

    public void forgotPassword(String email) {
        forgotPassword.execute(email);
    }

    public String verifyResetCode(VerifyResetCodeCommand command) {
        return verifyResetCode.execute(command);
    }

    public String resetPassword(ResetPasswordCommand command) {
        return resetPassword.execute(command);
    }
}
