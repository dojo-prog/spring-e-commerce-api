package com.doj0.e_commerce_api.discount_coupon_usage.enums;

public enum DiscountCouponUsageSortField {
    USED_AT("usedAt");

    private final String field;

    DiscountCouponUsageSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
