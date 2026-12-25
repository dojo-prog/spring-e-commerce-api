package com.doj0.e_commerce_api.common.exception.custom.category;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class CategoryAlreadyExistsException extends ConflictException {

    public CategoryAlreadyExistsException(String message) {
        super(message);
    }
}
