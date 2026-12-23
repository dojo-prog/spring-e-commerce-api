package com.doj0.e_commerce_api.stock_movement.enums;

public enum StockMovementSortField {
    CREATED_AT("createdAt"),
    TYPE("type"),
    QUANTITY("quantity");

    private final String field;

    StockMovementSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
