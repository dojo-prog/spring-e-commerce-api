package com.doj0.e_commerce_api.common.exception.custom.discount_coupon_usage;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class CouponAlreadyUsedByUserException extends ConflictException {

    public CouponAlreadyUsedByUserException(String message) {
        super(message);
    }
}
