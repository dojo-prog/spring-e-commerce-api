package com.doj0.e_commerce_api.discount_coupon.enums;

public enum DiscountCouponSortField {
    CODE("code"),
    VALUE("value"),
    USAGE_COUNT("usageCount"),
    START_DATE("startDate"),
    END_DATE("endDate"),
    ACTIVE("active");

    private final String field;

    DiscountCouponSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
