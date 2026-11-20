package com.app.booking.modules.payments.api.command;



import com.app.booking.modules.payments.domain.enums.PaymentGateway;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePaymentCommand(
        UUID bookingId,
        BigDecimal amount,
        PaymentGateway paymentGateway
) {
}