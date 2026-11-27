package com.app.booking.modules.notification.api;

import com.app.booking.modules.notification.api.model.Email;

import java.util.Map;

public interface NotificationApi {
    void send(Email email);

    String EmailTemplateService(String templateName, Map<String, Object> variables);
}
