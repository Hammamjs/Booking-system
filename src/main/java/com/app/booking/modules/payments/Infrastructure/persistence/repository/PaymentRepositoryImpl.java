package com.app.booking.modules.payments.Infrastructure.persistence.repository;


import com.app.booking.modules.payments.Infrastructure.PaymentJpaEntity;
import com.app.booking.modules.payments.Infrastructure.persistence.mapper.PaymentMapper;
import com.app.booking.modules.payments.domain.model.Payment;
import com.app.booking.modules.payments.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaymentRepositoryImpl implements PaymentRepository {

    private final PaymentJpaRepository repository;

    @Override
    public Payment save(Payment payment) {

        PaymentJpaEntity entity = PaymentMapper.toJpa(payment);

        PaymentJpaEntity saved = repository.save(entity);

        return PaymentMapper.toDomain(saved);
    }

    @Override
    public Optional<Payment> findById(UUID id) {

        return repository.findById(id)
                .map(PaymentMapper::toDomain);
    }

    @Override
    public List<Payment> findByBookingId(UUID bookingId) {

        return repository.findByBookingId(bookingId)
                .stream()
                .map(PaymentMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByIntentId(UUID intentId) {

        return repository.existsByIntentId(intentId);
    }
}