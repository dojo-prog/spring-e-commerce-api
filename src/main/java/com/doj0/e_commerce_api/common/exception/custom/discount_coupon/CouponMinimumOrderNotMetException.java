package com.doj0.e_commerce_api.common.exception.custom.discount_coupon;

import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;

public class CouponMinimumOrderNotMetException extends BusinessRuleException {

    public CouponMinimumOrderNotMetException(String message) {
        super(message);
    }
}
