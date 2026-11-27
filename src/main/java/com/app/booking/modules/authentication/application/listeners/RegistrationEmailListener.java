package com.app.booking.modules.authentication.application.listeners;

import com.app.booking.modules.authentication.application.events.RegistrationCompleteEvent;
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
public class RegistrationEmailListener {
    private final NotificationApi notificationApi;


    @EventListener
    @Async("emailExecutor")
    public void handle(RegistrationCompleteEvent event) {
        String activationUrl = event.baseUrl() + "/api/v1/auth/activate?token=" + event.activationToken();

        String html = notificationApi.EmailTemplateService(
                "emails/activation-email", Map.of(
                        "username", event.username(),
                        "activationLink", activationUrl
                )
        );

        Email email = new Email(
                event.email(),
                "Activate Your Account",
                html,
                true,
                List.of(),
                List.of()
        );

        notificationApi.send(email);
    }
}
