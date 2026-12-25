package com.doj0.e_commerce_api.common.exception.custom.payment;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class PaymentNotFoundException extends ResourceNotFoundException {

    public PaymentNotFoundException(String message) {
        super(message);
    }
}
