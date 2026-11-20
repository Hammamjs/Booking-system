package com.app.booking.modules.payments.Infrastructure.persistence.mapper;

import com.app.booking.modules.payments.Infrastructure.PaymentJpaEntity;
import com.app.booking.modules.payments.domain.model.Payment;

public class PaymentMapper {

    public static Payment toDomain(PaymentJpaEntity entity) {

        Payment payment = new Payment();

        payment.setId(entity.getId());
        payment.setPaymentStatus(entity.getPaymentStatus());
        payment.setPaymentGateway(entity.getPaymentGateway());
        payment.setAmount(entity.getAmount());
        payment.setIntentId(entity.getIntentId());
        payment.setBookingId(entity.getBookingId());
        payment.setCreatedAt(entity.getCreatedAt());
        payment.setUpdatedAt(entity.getUpdatedAt());

        return payment;
    }

    public static PaymentJpaEntity toJpa(Payment payment) {

        PaymentJpaEntity entity = new PaymentJpaEntity();

        entity.setId(payment.getId());
        entity.setPaymentStatus(payment.getPaymentStatus());
        entity.setPaymentGateway(payment.getPaymentGateway());
        entity.setAmount(payment.getAmount());
        entity.setIntentId(payment.getIntentId());
        entity.setBookingId(payment.getBookingId());

        return entity;
    }
}