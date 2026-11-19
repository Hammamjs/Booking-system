package com.app.booking.modules.authentication.application.port.out;

public interface TokenHasher {
    String hash(String token);
}
