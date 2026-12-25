package com.doj0.e_commerce_api.common.exception.custom.auth;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidTokenException extends BusinessRuleException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
