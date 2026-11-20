package com.app.booking.modules.payments.api.exception;

import com.app.booking.core.exceptions.AppException;
import com.app.booking.core.exceptions.ErrorCode;

public class PaymentNotFoundException extends AppException {

    public PaymentNotFoundException() {
        super(ErrorCode.PAYMENT_NOT_FOUND);
    }
}