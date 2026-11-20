package com.app.booking.modules.payments.api;


import com.app.booking.modules.payments.api.command.CreatePaymentCommand;
import com.app.booking.modules.payments.api.dtos.PaymentResult;
import com.app.booking.modules.payments.application.usecases.CreatePaymentUseCase;
import com.app.booking.modules.payments.application.usecases.FindPaymentByIdUseCase;
import com.app.booking.modules.payments.application.usecases.FindPaymentsByBookingIdUseCase;
import com.app.booking.modules.payments.domain.repository.PaymentRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class PaymentApiImpl implements PaymentApi {

    private final FindPaymentByIdUseCase findById;
    private final FindPaymentsByBookingIdUseCase findByBookingId;
    private final CreatePaymentUseCase create;
    private final PaymentRepository repository;

    public PaymentApiImpl(
            FindPaymentByIdUseCase findById,
            FindPaymentsByBookingIdUseCase findByBookingId,
            CreatePaymentUseCase create,
            PaymentRepository repository
    ) {
        this.findById = findById;
        this.findByBookingId = findByBookingId;
        this.create = create;
        this.repository = repository;
    }

    @Override
    public PaymentResult createPayment(CreatePaymentCommand command) {
        return this.create.execute(command);
    }

    @Override
    public PaymentResult findById(UUID id) {
        return this.findById.execute(id);
    }

    @Override
    public List<PaymentResult> findByBookingId(UUID bookingId) {
        return this.findByBookingId.execute(bookingId);
    }

    @Override
    public boolean existsByIntentId(UUID intentId) {
        return this.repository.existsByIntentId(intentId);
    }
}