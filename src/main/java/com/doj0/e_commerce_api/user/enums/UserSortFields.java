package com.doj0.e_commerce_api.user.enums;

public enum UserSortFields {
    NAME("firstName"), 
    CREATED_AT("createdAt"); 

    private String field; 

    UserSortFields(
        String field
    ) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
