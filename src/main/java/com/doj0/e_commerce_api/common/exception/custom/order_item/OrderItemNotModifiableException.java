package com.doj0.e_commerce_api.common.exception.custom.order_item;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class OrderItemNotModifiableException extends BusinessRuleException {

    public OrderItemNotModifiableException(String message) {
        super(message);
    }
}
