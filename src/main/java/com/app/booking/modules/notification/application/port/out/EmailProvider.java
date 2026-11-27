package com.app.booking.modules.notification.application.port.out;

import com.app.booking.modules.notification.api.model.Email;

public interface EmailProvider {
    void send(Email email);
}
