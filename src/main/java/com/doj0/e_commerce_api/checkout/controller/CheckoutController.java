package com.doj0.e_commerce_api.checkout.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.checkout.dto.request.CheckoutRequest;
import com.doj0.e_commerce_api.checkout.dto.response.CheckoutResponse;
import com.doj0.e_commerce_api.checkout.service.CheckoutService;
import com.doj0.e_commerce_api.common.dto.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/checkout")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping
    public ResponseEntity<ApiResponse<CheckoutResponse>> checkout(
        Authentication authentication,
        @Valid @RequestBody CheckoutRequest req
    ) {
        CheckoutResponse response = checkoutService.checkout(
            authentication,
            req
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "Checkout completed successfully",
                response
            )
        );
    }
}
