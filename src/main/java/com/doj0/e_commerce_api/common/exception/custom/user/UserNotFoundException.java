package com.doj0.e_commerce_api.common.exception.custom.user;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
