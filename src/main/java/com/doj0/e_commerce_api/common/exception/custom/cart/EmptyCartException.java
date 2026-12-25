package com.doj0.e_commerce_api.common.exception.custom.cart;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class EmptyCartException extends BusinessRuleException {

    public EmptyCartException(String message) {
        super(message);
    }
}
