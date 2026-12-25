package com.doj0.e_commerce_api.common.exception.custom.cart;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class CartNotFoundException extends ResourceNotFoundException {

    public CartNotFoundException(String message) {
        super(message);
    }
}
