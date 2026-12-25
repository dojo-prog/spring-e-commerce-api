package com.doj0.e_commerce_api.common.exception.custom.payment;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidPaymentStatusTransitionException extends BusinessRuleException {

    public InvalidPaymentStatusTransitionException(String message) {
        super(message);
    }
}
