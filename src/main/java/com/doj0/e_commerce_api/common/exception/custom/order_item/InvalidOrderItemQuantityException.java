package com.doj0.e_commerce_api.common.exception.custom.order_item;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidOrderItemQuantityException extends BusinessRuleException {

    public InvalidOrderItemQuantityException(String message) {
        super(message);
    }
}
