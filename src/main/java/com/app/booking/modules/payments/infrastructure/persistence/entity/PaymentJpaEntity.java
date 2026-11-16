package com.app.booking.modules.payments.infrastructure.persistence.entity;

import com.app.booking.modules.booking.domin.model.Booking;
import com.app.booking.modules.payments.api.enums.PaymentGateway;
import com.app.booking.modules.payments.api.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@Entity
@Data
@Table(name = "payments")
public class PaymentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID intentId;
    @OneToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
private PaymentGateway paymentGateway;
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;
    @CreationTimestamp()
    @Column(nullable = false, updatable = false)
    private Date createdAt;
    @UpdateTimestamp
    private Date updatedAt;
}
