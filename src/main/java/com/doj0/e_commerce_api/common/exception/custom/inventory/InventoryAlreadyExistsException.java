package com.doj0.e_commerce_api.common.exception.custom.inventory;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class InventoryAlreadyExistsException extends ConflictException {

    public InventoryAlreadyExistsException(String message) {
        super(message);
    }
}
