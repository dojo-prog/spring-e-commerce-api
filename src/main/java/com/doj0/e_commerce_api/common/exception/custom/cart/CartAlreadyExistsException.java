package com.doj0.e_commerce_api.common.exception.custom.cart;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class CartAlreadyExistsException extends ConflictException {

    public CartAlreadyExistsException(String message) {
        super(message);
    }
}
