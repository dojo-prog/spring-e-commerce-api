package com.doj0.e_commerce_api.order.enums;

public enum OrderSortField {
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt"),
    ORDER_NUMBER("orderNumber"),
    STATUS("status"),
    TOTAL_AMOUNT("totalAmount");

    private final String field;

    OrderSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
