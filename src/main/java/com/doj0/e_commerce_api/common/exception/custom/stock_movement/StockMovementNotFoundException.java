package com.doj0.e_commerce_api.common.exception.custom.stock_movement;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class StockMovementNotFoundException extends ResourceNotFoundException {

    public StockMovementNotFoundException(String message) {
        super(message);
    }
}
