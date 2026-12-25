package com.doj0.e_commerce_api.common.exception.custom.discount_coupon_usage;

import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;

public class DiscountCouponUsageNotFoundException extends ResourceNotFoundException {

    public DiscountCouponUsageNotFoundException(String message) {
        super(message);
    }
}
