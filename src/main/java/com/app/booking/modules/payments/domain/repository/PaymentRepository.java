package com.app.booking.modules.payments.domain.repository;

import com.app.booking.modules.payments.domain.model.Payment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface PaymentRepository {


    Payment save(Payment payment);

    Optional<Payment> findById(UUID id);

    List<Payment> findByBookingId(UUID bookingId);

    boolean existsByIntentId(UUID intentId);
}
