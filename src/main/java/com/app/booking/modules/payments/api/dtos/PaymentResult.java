package com.app.booking.modules.payments.api.dtos;



import com.app.booking.modules.payments.domain.enums.PaymentGateway;
import com.app.booking.modules.payments.domain.enums.PaymentStatus;
import com.app.booking.modules.payments.domain.model.Payment;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

public record PaymentResult(
        UUID id,
        PaymentStatus paymentStatus,
        PaymentGateway paymentGateway,
        BigDecimal amount,
        UUID intentId,
        UUID bookingId,
        Date createdAt,
        Date updatedAt
) {

    public static PaymentResult toResponse(Payment payment) {
        return new PaymentResult(
                payment.getId(),
                payment.getPaymentStatus(),
                payment.getPaymentGateway(),
                payment.getAmount(),
                payment.getIntentId(),
                payment.getBookingId(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}