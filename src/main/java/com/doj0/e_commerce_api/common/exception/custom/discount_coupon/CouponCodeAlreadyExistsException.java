package com.doj0.e_commerce_api.common.exception.custom.discount_coupon;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class CouponCodeAlreadyExistsException extends ConflictException {

    public CouponCodeAlreadyExistsException(String message) {
        super(message);
    }
}
