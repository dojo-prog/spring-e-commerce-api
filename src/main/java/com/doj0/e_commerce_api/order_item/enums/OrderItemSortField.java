package com.doj0.e_commerce_api.order_item.enums;

public enum OrderItemSortField {
    PRODUCT_NAME("productName"),
    SKU("sku"),
    UNIT_PRICE("unitPrice"),
    QUANTITY("quantity"),
    LINE_TOTAL("lineTotal");

    private final String field;

    OrderItemSortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
