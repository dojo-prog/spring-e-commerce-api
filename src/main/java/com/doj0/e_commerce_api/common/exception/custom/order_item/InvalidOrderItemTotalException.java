package com.doj0.e_commerce_api.common.exception.custom.order_item;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidOrderItemTotalException extends BusinessRuleException {

    public InvalidOrderItemTotalException(String message) {
        super(message);
    }
}
