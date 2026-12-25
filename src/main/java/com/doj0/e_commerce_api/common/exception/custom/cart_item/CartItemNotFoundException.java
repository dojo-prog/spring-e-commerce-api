package com.doj0.e_commerce_api.common.exception.custom.cart_item;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class CartItemNotFoundException extends ResourceNotFoundException {

    public CartItemNotFoundException(String message) {
        super(message);
    }
}
