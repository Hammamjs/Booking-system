package com.app.booking.modules.notification.domain.model;

import java.util.List;

public record Email(
        String recipient,
        String subject,
        String body,
        boolean html,
        List<String> cc,
        List<String> bcc
) {
}