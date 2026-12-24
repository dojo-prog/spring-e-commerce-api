package com.doj0.e_commerce_api.auth.dto.response;

public record TokenResponse(

    String accessToken, 

    String refreshToken, 

    String type
) {}
