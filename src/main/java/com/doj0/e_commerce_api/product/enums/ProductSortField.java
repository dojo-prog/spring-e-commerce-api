package com.doj0.e_commerce_api.product.enums;

public enum ProductSortField {
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt"),
    NAME("name"),
    SKU("sku"),
    PRICE("price"),
    ACTIVE("active");

    private final String field;

    ProductSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
