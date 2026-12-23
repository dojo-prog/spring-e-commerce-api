package com.doj0.e_commerce_api.payment.enums;

public enum PaymentSortField {
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt"),
    AMOUNT("amount"),
    STATUS("status");

    private final String field;

    PaymentSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
