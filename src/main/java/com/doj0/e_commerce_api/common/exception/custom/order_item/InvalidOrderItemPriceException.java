package com.doj0.e_commerce_api.common.exception.custom.order_item;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidOrderItemPriceException extends BusinessRuleException {

    public InvalidOrderItemPriceException(String message) {
        super(message);
    }
}
