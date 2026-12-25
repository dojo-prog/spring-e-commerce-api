package com.doj0.e_commerce_api.common.exception.custom.category;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class CategoryInUseException extends ConflictException {

    public CategoryInUseException(String message) {
        super(message);
    }
}
