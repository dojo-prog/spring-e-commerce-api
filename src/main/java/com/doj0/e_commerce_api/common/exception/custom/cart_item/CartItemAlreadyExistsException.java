package com.doj0.e_commerce_api.common.exception.custom.cart_item;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class CartItemAlreadyExistsException extends ConflictException {

    public CartItemAlreadyExistsException(String message) {
        super(message);
    }
}
