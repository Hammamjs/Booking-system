package com.app.booking.modules.payments.api.exception;

import com.app.booking.core.exceptions.ErrorCode;

public enum PaymentError  {

    PAYMENT_NOT_FOUND(
            "PAYMENT_NOT_FOUND",
            "Payment not found"
    );

    private final String code;
    private final String message;

    PaymentError(String code, String message) {
        this.code = code;
        this.message = message;
    }


}