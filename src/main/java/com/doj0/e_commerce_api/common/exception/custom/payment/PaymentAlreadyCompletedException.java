package com.doj0.e_commerce_api.common.exception.custom.payment;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class PaymentAlreadyCompletedException extends BusinessRuleException {

    public PaymentAlreadyCompletedException(String message) {
        super(message);
    }
}
