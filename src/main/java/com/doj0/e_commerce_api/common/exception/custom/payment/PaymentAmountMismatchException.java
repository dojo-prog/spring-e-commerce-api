package com.doj0.e_commerce_api.common.exception.custom.payment;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class PaymentAmountMismatchException extends BusinessRuleException {

    public PaymentAmountMismatchException(String message) {
        super(message);
    }
}
