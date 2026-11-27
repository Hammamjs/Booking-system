package com.app.booking.modules.notification.infrastructure.NotificationApiImpl;

import com.app.booking.modules.notification.api.NotificationApi;
import com.app.booking.modules.notification.api.model.Email;
import com.app.booking.modules.notification.application.service.EmailTemplateService;
import com.app.booking.modules.notification.infrastructure.email.provider.SmtpEmailProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationApiImpl implements NotificationApi {
    private final SmtpEmailProvider smtpEmailProvider;
    private final EmailTemplateService emailTemplateService;

    @Override
    public void send(Email email) {
        smtpEmailProvider.send(email);
    }

    @Override
    public String EmailTemplateService(String templateName, Map<String, Object> variables) {
        return emailTemplateService.process(templateName, variables);
    }
}
