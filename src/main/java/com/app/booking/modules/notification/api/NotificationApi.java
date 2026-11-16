package com.app.booking.modules.notification.api;

import com.app.booking.modules.notification.domain.model.Email;

public interface NotificationApi {
    void send(Email email);
}
