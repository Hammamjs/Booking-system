package com.app.booking.modules.payments.application.usecases;

import com.app.booking.core.usecase.UseCase;

import com.app.booking.modules.payments.api.command.CreatePaymentCommand;
import com.app.booking.modules.payments.api.dtos.PaymentResult;
import com.app.booking.modules.payments.domain.model.Payment;
import com.app.booking.modules.payments.domain.repository.PaymentRepository;
import org.springframework.stereotype.Component;

@Component
public class CreatePaymentUseCase
        implements UseCase<CreatePaymentCommand, PaymentResult> {

    private final PaymentRepository repo;

    public CreatePaymentUseCase(PaymentRepository repo) {
        this.repo = repo;
    }

    @Override
    public PaymentResult execute(CreatePaymentCommand command) {

        Payment payment = new Payment(
                command.bookingId(),
                command.amount(),
                command.paymentGateway()
        );

        Payment savedPayment = this.repo.save(payment);

        return PaymentResult.toResponse(savedPayment);
    }
}
//Receive CreatePaymentCommand.
//
//
//
//Create a new Payment domain object.
//
//
//
//Its initial status becomes PENDING.
//
//
//
//Save the payment using the repository interface.
//
//
//
//Convert the saved payment to PaymentResult.
//
//
//
//Return the result.