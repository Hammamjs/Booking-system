package com.app.booking.modules.payments.application.usecases;

import com.app.booking.core.usecase.UseCase;

import com.app.booking.modules.payments.api.dtos.PaymentResult;
import com.app.booking.modules.payments.domain.model.Payment;
import com.app.booking.modules.payments.domain.repository.PaymentRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class FindPaymentsByBookingIdUseCase
        implements UseCase<UUID, List<PaymentResult>> {

    private final PaymentRepository repo;

    public FindPaymentsByBookingIdUseCase(PaymentRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<PaymentResult> execute(UUID bookingId) {

        List<Payment> payments = this.repo.findByBookingId(bookingId);

        return payments.stream()
                .map(PaymentResult::toResponse)
                .toList();
    }
}