package com.app.booking.modules.payments.infrastructure.persistence.repostory;

import com.app.booking.modules.payments.infrastructure.persistence.entity.PaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, UUID> {

}
