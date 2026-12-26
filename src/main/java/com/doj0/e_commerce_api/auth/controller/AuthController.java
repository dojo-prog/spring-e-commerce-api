package com.doj0.e_commerce_api.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.auth.dto.request.LoginRequest;
import com.doj0.e_commerce_api.auth.dto.request.RefreshTokenRequest;
import com.doj0.e_commerce_api.auth.dto.request.RegisterRequest;
import com.doj0.e_commerce_api.auth.dto.response.AuthResponse;
import com.doj0.e_commerce_api.auth.dto.response.TokenResponse;
import com.doj0.e_commerce_api.auth.service.AuthService;
import com.doj0.e_commerce_api.common.dto.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
        @Valid @RequestBody RegisterRequest req
    ) {
        AuthResponse response = authService.register(req);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "User registered successfully",
                response
            )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
        @Valid @RequestBody LoginRequest req
    ) {
        AuthResponse response = authService.login(req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Login successful",
                response
            )
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(
        @Valid @RequestBody RefreshTokenRequest req
    ) {
        TokenResponse response = authService.refresh(req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Token refreshed successfully",
                response
            )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
        @Valid @RequestBody RefreshTokenRequest req
    ) {
        authService.logout(req);

        return ResponseEntity.ok(
            ApiResponse.success("Logged out successfully")
        );
    }
}
