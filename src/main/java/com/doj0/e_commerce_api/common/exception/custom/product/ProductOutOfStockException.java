package com.doj0.e_commerce_api.common.exception.custom.product;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class ProductOutOfStockException extends BusinessRuleException {

    public ProductOutOfStockException(String message) {
        super(message);
    }
}
