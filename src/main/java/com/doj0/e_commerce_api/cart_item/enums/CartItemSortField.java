package com.doj0.e_commerce_api.cart_item.enums;

public enum CartItemSortField {
    CREATED_AT("createdAt"),
    QUANTITY("quantity"); 

    private String field; 
    
    CartItemSortField(
        String field
    ) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
