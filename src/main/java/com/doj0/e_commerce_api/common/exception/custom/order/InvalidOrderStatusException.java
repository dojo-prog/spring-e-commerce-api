package com.doj0.e_commerce_api.common.exception.custom.order;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidOrderStatusException extends BusinessRuleException {

    public InvalidOrderStatusException(String message) {
        super(message);
    }
}
