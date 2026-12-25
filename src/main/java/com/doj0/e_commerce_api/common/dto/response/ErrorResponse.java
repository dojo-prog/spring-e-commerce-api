package com.doj0.e_commerce_api.common.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String error, 
    String message, 
    Map<String, String> fieldErrors
) {
}
