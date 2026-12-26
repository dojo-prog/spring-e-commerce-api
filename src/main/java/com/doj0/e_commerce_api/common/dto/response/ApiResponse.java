package com.doj0.e_commerce_api.common.dto.response;

public record ApiResponse<T>(
    boolean success, 
    String message, 
    T data
) {
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<T>(true, message, data);
    }

    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<T>(true, message, null);
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<T>(true, null, data);
    }
}
