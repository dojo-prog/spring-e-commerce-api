package com.doj0.e_commerce_api.common.exception.custom.auth;

public class TokenRevokedException extends InvalidTokenException {

    public TokenRevokedException(String message) {
        super(message);
    }
}
