package com.app.booking.modules.notification.application.port.out;

import com.app.booking.modules.notification.domain.model.Email;

public interface EmailProvider {
    void send(Email email);
}
