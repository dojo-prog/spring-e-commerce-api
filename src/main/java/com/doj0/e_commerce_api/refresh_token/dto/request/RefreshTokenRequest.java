package com.doj0.e_commerce_api.refresh_token.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenRequest {
    
    @NotBlank(message = "No refresh token provided")
    private String refreshToken; 
}
