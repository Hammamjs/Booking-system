package com.app.booking.core.application.port.out;

public interface FileStorage {
    void uploads(String key, byte[] content, String contentType);

    byte[] download(String key);

    void delete(String key);

}
