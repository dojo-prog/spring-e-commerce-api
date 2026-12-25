package com.doj0.e_commerce_api.common.exception.custom.inventory;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidInventoryQuantityException extends BusinessRuleException {

    public InvalidInventoryQuantityException(String message) {
        super(message);
    }
}
