package com.doj0.e_commerce_api.common.exception.custom.order;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidOrderStatusTransitionException extends BusinessRuleException {

    public InvalidOrderStatusTransitionException(String message) {
        super(message);
    }
}
