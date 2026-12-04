package com.app.booking.modules.authentication.infrastructure.api;

import com.app.booking.modules.authentication.api.AuthenticationApi;
import com.app.booking.modules.authentication.infrastructure.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthenticationApiImpl implements AuthenticationApi {
    private final CurrentUser currentUser;

    @Override
    public UUID getCurrentUserId() {
        return currentUser.getId();
    }
}
