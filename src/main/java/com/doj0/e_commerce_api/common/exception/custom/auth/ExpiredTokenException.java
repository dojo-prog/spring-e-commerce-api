package com.doj0.e_commerce_api.common.exception.custom.auth;

public class ExpiredTokenException extends InvalidTokenException {

    public ExpiredTokenException(String message) {
        super(message);
    }
}
