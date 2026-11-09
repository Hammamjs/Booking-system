package com.app.booking.core.usecase;

public interface UseCase<I, O> {
    O execute(I input);
}
