package com.doj0.e_commerce_api.common.exception.custom.address;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class AddressNotFoundException extends ResourceNotFoundException {

    public AddressNotFoundException(String message) {
        super(message);
    }
}
