package com.doj0.e_commerce_api.auth.dto.response;

import com.doj0.e_commerce_api.user.dto.response.UserResponse;

public record AuthResponse(

    UserResponse user,

    TokenResponse tokens
) {}
