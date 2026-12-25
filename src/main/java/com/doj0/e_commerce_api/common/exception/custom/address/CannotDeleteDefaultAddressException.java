package com.doj0.e_commerce_api.common.exception.custom.address;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class CannotDeleteDefaultAddressException extends BusinessRuleException {

    public CannotDeleteDefaultAddressException(String message) {
        super(message);
    }
}
