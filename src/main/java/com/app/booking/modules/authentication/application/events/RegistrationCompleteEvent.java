package com.app.booking.modules.authentication.application.events;

import java.util.UUID;

public record RegistrationCompleteEvent(UUID id, String email, String username, String activationToken,
                                        String baseUrl) {
}
