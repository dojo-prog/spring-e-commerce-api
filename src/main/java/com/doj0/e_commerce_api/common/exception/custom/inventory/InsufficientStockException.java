package com.doj0.e_commerce_api.common.exception.custom.inventory;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InsufficientStockException extends BusinessRuleException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
