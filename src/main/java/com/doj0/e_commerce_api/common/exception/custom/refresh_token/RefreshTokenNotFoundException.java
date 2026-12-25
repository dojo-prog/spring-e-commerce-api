package com.doj0.e_commerce_api.common.exception.custom.refresh_token;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class RefreshTokenNotFoundException extends ResourceNotFoundException {

    public RefreshTokenNotFoundException(String message) {
        super(message);
    }
}
