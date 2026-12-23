package com.doj0.e_commerce_api.category.enums;

public enum CategorySortField {
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt"),
    NAME("name"),
    ACTIVE("active");

    private final String field;

    CategorySortField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
