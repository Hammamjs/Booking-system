package com.app.booking.modules.payments.application.usecases;

import com.app.booking.core.usecase.UseCase;

import com.app.booking.modules.payments.api.dtos.PaymentResult;
import com.app.booking.modules.payments.api.exception.PaymentNotFoundException;
import com.app.booking.modules.payments.domain.model.Payment;
import com.app.booking.modules.payments.domain.repository.PaymentRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FindPaymentByIdUseCase
        implements UseCase<UUID, PaymentResult> {

    private final PaymentRepository repo;

    public FindPaymentByIdUseCase(PaymentRepository repo) {
        this.repo = repo;
    }

    @Override
    public PaymentResult execute(UUID id) {

        Payment payment = this.repo.findById(id)
                .orElseThrow(PaymentNotFoundException::new);

        return PaymentResult.toResponse(payment);
    }
}