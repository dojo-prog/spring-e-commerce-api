package com.doj0.e_commerce_api.common.exception.custom.discount_coupon;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidCouponUsageLimitException extends BusinessRuleException {

    public InvalidCouponUsageLimitException(String message) {
        super(message);
    }
}
