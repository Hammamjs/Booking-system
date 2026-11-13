package com.app.booking.core.application.usecase;

public interface UseCase<I, O> {
    O execute(I input);
}
