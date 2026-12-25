package com.doj0.e_commerce_api.common.exception.custom.refresh_token;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class RefreshTokenAlreadyExistsException extends ConflictException {

    public RefreshTokenAlreadyExistsException(String message) {
        super(message);
    }
}
