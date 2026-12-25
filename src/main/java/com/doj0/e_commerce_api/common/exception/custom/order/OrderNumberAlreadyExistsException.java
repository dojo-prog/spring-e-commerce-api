package com.doj0.e_commerce_api.common.exception.custom.order;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class OrderNumberAlreadyExistsException extends ConflictException {

    public OrderNumberAlreadyExistsException(String message) {
        super(message);
    }
}
