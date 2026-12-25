package com.doj0.e_commerce_api.common.exception.custom.payment;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidPaymentStatusException extends BusinessRuleException {

    public InvalidPaymentStatusException(String message) {
        super(message);
    }
}
