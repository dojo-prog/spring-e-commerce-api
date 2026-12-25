package com.doj0.e_commerce_api.common.exception.custom.product;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class ProductAlreadyExistsException extends ConflictException {

    public ProductAlreadyExistsException(String message) {
        super(message);
    }
}
