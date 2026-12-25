package com.doj0.e_commerce_api.common.exception.custom.cart_item;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidCartItemQuantityException extends BusinessRuleException {

    public InvalidCartItemQuantityException(String message) {
        super(message);
    }
}
