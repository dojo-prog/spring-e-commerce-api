package com.doj0.e_commerce_api.address.enums;

public enum AddressSortField {
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt"),
    RECIPIENT_NAME("recipientName"),
    CITY("city"),
    PROVINCE("province");

    private final String field;

    AddressSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
