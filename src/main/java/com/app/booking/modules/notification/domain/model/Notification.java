package com.app.booking.modules.notification.domain.model;

import java.util.UUID;

public class Notification {
    private boolean read;
    private UUID id;
    private UUID userId;
    private String title;
    private String message;
    private NotificationType type;
}
