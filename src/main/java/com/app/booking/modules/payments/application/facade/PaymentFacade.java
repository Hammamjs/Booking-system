package com.app.booking.modules.payments.application.facade;


import com.app.booking.modules.payments.api.command.CreatePaymentCommand;
import com.app.booking.modules.payments.api.dtos.PaymentResult;
import com.app.booking.modules.payments.application.usecases.CreatePaymentUseCase;
import com.app.booking.modules.payments.application.usecases.FindPaymentByIdUseCase;
import com.app.booking.modules.payments.application.usecases.FindPaymentsByBookingIdUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentFacade {

    private final CreatePaymentUseCase createPayment;
    private final FindPaymentByIdUseCase findById;
    private final FindPaymentsByBookingIdUseCase findByBookingId;

    public PaymentResult create(CreatePaymentCommand command) {
        return this.createPayment.execute(command);
    }

    public PaymentResult findById(UUID id) {
        return this.findById.execute(id);
    }

    public List<PaymentResult> findByBookingId(UUID bookingId) {
        return this.findByBookingId.execute(bookingId);
    }
}