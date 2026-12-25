package com.doj0.e_commerce_api.common.exception.custom.product;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class ProductNotFoundException extends ResourceNotFoundException {

    public ProductNotFoundException(String message) {
        super(message);
    }
}
