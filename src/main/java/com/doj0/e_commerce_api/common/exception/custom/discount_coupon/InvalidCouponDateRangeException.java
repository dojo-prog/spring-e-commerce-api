package com.doj0.e_commerce_api.common.exception.custom.discount_coupon;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class InvalidCouponDateRangeException extends BusinessRuleException {

    public InvalidCouponDateRangeException(String message) {
        super(message);
    }
}
