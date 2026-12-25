package com.doj0.e_commerce_api.common.exception.custom.discount_coupon_usage;

import com.doj0.e_commerce_api.common.exception.custom.ConflictException;

public class DiscountCouponUsageAlreadyExistsException extends ConflictException {

    public DiscountCouponUsageAlreadyExistsException(String message) {
        super(message);
    }
}
