package com.doj0.e_commerce_api.common.exception.custom.payment;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class PaymentAlreadyExistsException extends ConflictException {

    public PaymentAlreadyExistsException(String message) {
        super(message);
    }
}
