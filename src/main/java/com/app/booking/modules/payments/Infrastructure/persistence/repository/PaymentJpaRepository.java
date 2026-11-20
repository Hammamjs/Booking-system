package com.app.booking.modules.payments.Infrastructure.persistence.repository;


import com.app.booking.modules.payments.Infrastructure.PaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentJpaRepository
        extends JpaRepository<PaymentJpaEntity, UUID> {

    List<PaymentJpaEntity> findByBookingId(UUID bookingId);

    boolean existsByIntentId(UUID intentId);
}