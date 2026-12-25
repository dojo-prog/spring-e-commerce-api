package com.doj0.e_commerce_api.common.exception.custom.category;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class CategoryNotFoundException extends ResourceNotFoundException {

    public CategoryNotFoundException(String message) {
        super(message);
    }
}
