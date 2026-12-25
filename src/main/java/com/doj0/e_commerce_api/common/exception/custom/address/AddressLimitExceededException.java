package com.doj0.e_commerce_api.common.exception.custom.address;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class AddressLimitExceededException extends BusinessRuleException {

    public AddressLimitExceededException(String message) {
        super(message);
    }
}
