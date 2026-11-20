
package com.app.booking.modules.payments.domain.model;

import com.app.booking.modules.payments.domain.enums.PaymentGateway;
import com.app.booking.modules.payments.domain.enums.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;
@Getter
@Setter
public class Payment {

    private UUID id;

    private PaymentStatus paymentStatus;

    private PaymentGateway paymentGateway;

    private BigDecimal amount;

    private UUID intentId;

    private UUID bookingId;

    private Date createdAt;

    private Date updatedAt;

    public Payment() {
    }

    public Payment(
            UUID bookingId,
            BigDecimal amount,
            PaymentGateway paymentGateway
    ) {
        if (bookingId == null) {
            throw new IllegalArgumentException(
                    "Booking ID is required"
            );
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        if (paymentGateway == null) {
            throw new IllegalArgumentException(
                    "Payment gateway is required"
            );
        }

        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentGateway = paymentGateway;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    public void markAsProcessing(UUID intentId) {
        if (this.paymentStatus != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment must be pending before processing"
            );
        }

        this.intentId = intentId;
        this.paymentStatus = PaymentStatus.PROCESSING;
    }

    public void markAsCompleted() {
        if (this.paymentStatus != PaymentStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only processing payments can be completed"
            );
        }

        this.paymentStatus = PaymentStatus.COMPLETED;
    }

    public void markAsFailed() {
        if (this.paymentStatus != PaymentStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only processing payments can fail"
            );
        }

        this.paymentStatus = PaymentStatus.FAILED;
    }

    // Getters and setters
}
