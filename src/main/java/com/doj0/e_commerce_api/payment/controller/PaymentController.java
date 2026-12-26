package com.doj0.e_commerce_api.payment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.payment.dto.request.PayOrderRequest;
import com.doj0.e_commerce_api.payment.dto.response.PaymentResponse;
import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.mapper.PaymentMapper;
import com.doj0.e_commerce_api.payment.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payments")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentMapper paymentMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> payOrder(
        Authentication authentication,
        @Valid @RequestBody PayOrderRequest req
    ) {
        Payment payment = paymentService.payOrder(authentication, req);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "Payment processed successfully",
                paymentMapper.toResponse(payment)
            )
        );
    }
}
