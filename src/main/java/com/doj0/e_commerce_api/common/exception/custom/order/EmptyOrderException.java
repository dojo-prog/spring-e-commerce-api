package com.doj0.e_commerce_api.common.exception.custom.order;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class EmptyOrderException extends BusinessRuleException {

    public EmptyOrderException(String message) {
        super(message);
    }
}
