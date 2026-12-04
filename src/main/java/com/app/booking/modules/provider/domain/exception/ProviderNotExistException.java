package com.app.booking.modules.provider.domain.exception;

public class ProviderNotExistException extends RuntimeException {
  public ProviderNotExistException(String message) {
    super(message);
  }
}
