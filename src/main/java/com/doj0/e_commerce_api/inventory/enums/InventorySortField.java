package com.doj0.e_commerce_api.inventory.enums;

public enum InventorySortField {
    UPDATED_AT("updatedAt"),
    QUANTITY_ON_HAND("quantityOnHand"),
    RESERVED_QUANTITY("reservedQuantity");

    private final String field;

    InventorySortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
