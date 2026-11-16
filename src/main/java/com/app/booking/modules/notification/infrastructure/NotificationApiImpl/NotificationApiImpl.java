package com.app.booking.modules.notification.infrastructure.NotificationApiImpl;

import com.app.booking.modules.notification.api.NotificationApi;
import com.app.booking.modules.notification.domain.model.Email;
import com.app.booking.modules.notification.infrastructure.email.provider.SmtpEmailProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationApiImpl implements NotificationApi {
    private final SmtpEmailProvider smtpEmailProvider;

    @Override
    public void send(Email email) {
        smtpEmailProvider.send(email);
    }
}
