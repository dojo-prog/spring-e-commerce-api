package com.doj0.e_commerce_api.common.exception.custom.inventory;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class InventoryNotFoundException extends ResourceNotFoundException {

    public InventoryNotFoundException(String message) {
        super(message);
    }
}
