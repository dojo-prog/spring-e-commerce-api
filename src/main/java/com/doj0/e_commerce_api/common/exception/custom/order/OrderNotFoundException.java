package com.doj0.e_commerce_api.common.exception.custom.order;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class OrderNotFoundException extends ResourceNotFoundException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
