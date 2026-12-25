package com.doj0.e_commerce_api.common.exception.custom.order_item;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class OrderItemNotFoundException extends ResourceNotFoundException {

    public OrderItemNotFoundException(String message) {
        super(message);
    }
}
