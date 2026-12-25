package com.doj0.e_commerce_api.common.exception.custom.payment;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidPaymentAmountException extends BusinessRuleException {

    public InvalidPaymentAmountException(String message) {
        super(message);
    }
}
