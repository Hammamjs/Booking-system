package com.app.booking.modules.authentication.application.facade;

import com.app.booking.modules.authentication.application.command.LoginCommand;
import com.app.booking.modules.authentication.application.command.RegistrationCommand;
import com.app.booking.modules.authentication.application.dto.LoginResult;
import com.app.booking.modules.authentication.application.usecases.ActivateAccountUseCase;
import com.app.booking.modules.authentication.application.usecases.LoginUseCase;
import com.app.booking.modules.authentication.application.usecases.RegistrationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationFacade {
    private final RegistrationUseCase registration;
    private final LoginUseCase login;
    private final ActivateAccountUseCase activateAccount;

    public String registration(RegistrationCommand command) {
        return registration.execute(command);
    }

    public LoginResult login(LoginCommand command) {
        return login.execute(command);
    }

    public String activate(String token) {
        return activateAccount.execute(token);
    }
}
