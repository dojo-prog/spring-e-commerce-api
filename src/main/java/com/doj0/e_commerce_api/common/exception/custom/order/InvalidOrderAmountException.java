package com.doj0.e_commerce_api.common.exception.custom.order;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidOrderAmountException extends BusinessRuleException {

    public InvalidOrderAmountException(String message) {
        super(message);
    }
}
