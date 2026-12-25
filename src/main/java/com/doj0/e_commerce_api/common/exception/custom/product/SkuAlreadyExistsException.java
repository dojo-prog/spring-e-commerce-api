package com.doj0.e_commerce_api.common.exception.custom.product;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class SkuAlreadyExistsException extends ConflictException {

    public SkuAlreadyExistsException(String message) {
        super(message);
    }
}
