package com.doj0.e_commerce_api.common.exception.custom.auth;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidCredentialsException extends BusinessRuleException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
