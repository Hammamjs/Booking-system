package com.app.booking.modules.payments.domain.model;

import com.app.booking.modules.payments.api.enums.PaymentGateway;
import com.app.booking.modules.payments.api.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

public class Payment {
    private  UUID id;

    private PaymentStatus paymentStatus;
    private PaymentGateway paymentGateway;
    private BigDecimal amount;
    private UUID intentId;
    private UUID bookingId;
    private Date createdAt;
    private Date updatedAt;

}
