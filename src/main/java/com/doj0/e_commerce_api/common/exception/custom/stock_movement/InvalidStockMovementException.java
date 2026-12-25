package com.doj0.e_commerce_api.common.exception.custom.stock_movement;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidStockMovementException extends BusinessRuleException {

    public InvalidStockMovementException(String message) {
        super(message);
    }
}
