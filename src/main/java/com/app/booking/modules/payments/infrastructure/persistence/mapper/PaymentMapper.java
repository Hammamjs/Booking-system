package com.app.booking.modules.payments.infrastructure.persistence.mapper;

import com.app.booking.modules.payments.domain.model.Payment;
import com.app.booking.modules.payments.infrastructure.persistence.entity.PaymentJpaEntity;

public class PaymentMapper {
    public static Payment toDomain(PaymentJpaEntity paymentJpa){

        Payment payment=new Payment();
        payment.setAmount(paymentJpa.getAmount());
        payment.setPaymentGateway(paymentJpa.getPaymentGateway());
        payment.setPaymentStatus(paymentJpa.getPaymentStatus());
        payment.setId(paymentJpa.getId());
        payment.setCreatedAt(paymentJpa.getCreatedAt());
        payment.setUpdatedAt(paymentJpa.getUpdatedAt());
        payment.setIntentId(paymentJpa.getIntentId());
//        payment.setBookingId(paymentJpa.getBooking());
        return payment;
    }
    public static PaymentJpaEntity toJpa(Payment payment){


        PaymentJpaEntity entity=new PaymentJpaEntity();

        entity.setAmount(payment.getAmount());
        entity.setPaymentGateway(payment.getPaymentGateway());
        entity.setPaymentStatus(payment.getPaymentStatus());
        entity.setId(payment.getId());
        entity.setIntentId(payment.getIntentId());
        return entity;


    }
}
