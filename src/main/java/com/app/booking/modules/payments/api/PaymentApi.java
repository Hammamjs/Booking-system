package com.app.booking.modules.payments.api;



import com.app.booking.modules.payments.api.command.CreatePaymentCommand;
import com.app.booking.modules.payments.api.dtos.PaymentResult;

import java.util.List;
import java.util.UUID;

public interface PaymentApi {

    PaymentResult createPayment(CreatePaymentCommand command);

    PaymentResult findById(UUID id);

    List<PaymentResult> findByBookingId(UUID bookingId);

    boolean existsByIntentId(UUID intentId);
}