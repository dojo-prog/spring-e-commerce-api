package com.doj0.e_commerce_api.common.exception.custom.product;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidProductPriceException extends BusinessRuleException {

    public InvalidProductPriceException(String message) {
        super(message);
    }
}
