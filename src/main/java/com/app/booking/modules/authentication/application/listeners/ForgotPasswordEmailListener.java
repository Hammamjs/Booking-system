package com.app.booking.modules.authentication.application.listeners;

import com.app.booking.modules.authentication.application.events.ForgotPasswordEmailEvent;
import com.app.booking.modules.notification.api.NotificationApi;
import com.app.booking.modules.notification.api.model.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ForgotPasswordEmailListener {
    private final NotificationApi notificationApi;

    @Async("emailExecutor")
    @EventListener
    public void handle(ForgotPasswordEmailEvent event) {
        String html = notificationApi.EmailTemplateService(
                "emails/verification-code",
                Map.of(
                        "verificationCode",
                        event.code(),
                        "expirationMinutes",
                        15,
                        "username",
                        event.username()
                )
        );

        Email email = new Email(
                event.email(),
                "Password reset code verification",
                html,
                true,
                List.of(),
                List.of()
        );

        notificationApi.send(email);
    }
}
