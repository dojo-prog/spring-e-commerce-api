package com.doj0.e_commerce_api.common.exception.custom.product;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class ProductUnavailableException extends BusinessRuleException {

    public ProductUnavailableException(String message) {
        super(message);
    }
}
