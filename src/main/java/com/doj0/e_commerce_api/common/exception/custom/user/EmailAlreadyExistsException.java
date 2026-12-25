package com.doj0.e_commerce_api.common.exception.custom.user;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class EmailAlreadyExistsException extends ConflictException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
