package com.doj0.e_commerce_api.common.exception.custom.user;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidUserRoleException extends BusinessRuleException {

    public InvalidUserRoleException(String message) {
        super(message);
    }
}
