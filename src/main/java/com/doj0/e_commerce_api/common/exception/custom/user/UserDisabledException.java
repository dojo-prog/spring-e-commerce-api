package com.doj0.e_commerce_api.common.exception.custom.user;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class UserDisabledException extends BusinessRuleException {

    public UserDisabledException(String message) {
        super(message);
    }
}
