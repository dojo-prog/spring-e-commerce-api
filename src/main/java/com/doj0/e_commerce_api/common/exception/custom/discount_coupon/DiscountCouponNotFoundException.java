package com.doj0.e_commerce_api.common.exception.custom.discount_coupon;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class DiscountCouponNotFoundException extends ResourceNotFoundException {

    public DiscountCouponNotFoundException(String message) {
        super(message);
    }
}
