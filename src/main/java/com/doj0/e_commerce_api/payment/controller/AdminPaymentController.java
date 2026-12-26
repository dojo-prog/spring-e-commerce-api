package com.doj0.e_commerce_api.payment.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.payment.dto.request.PaymentSearchRequest;
import com.doj0.e_commerce_api.payment.dto.response.PaymentResponse;
import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.mapper.PaymentMapper;
import com.doj0.e_commerce_api.payment.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/payments")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final PaymentService paymentService;
    private final PaymentMapper paymentMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<PaymentResponse>>> getPayments(
        @Valid @ModelAttribute PaymentSearchRequest req
    ) {
        Page<PaymentResponse> response = paymentService
            .getPayments(req)
            .map(paymentMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Payments retrieved successfully",
                response
            )
        );
    }

    @PostMapping("/orders/{orderId}/confirm-cod")
    public ResponseEntity<ApiResponse<PaymentResponse>> confirmCashOnDeliveryPaid(
        @PathVariable UUID orderId
    ) {
        Payment payment = paymentService.confirmCashOnDeliveryPaid(
            orderId
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "Cash on delivery payment confirmed successfully",
                paymentMapper.toResponse(payment)
            )
        );
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
        @PathVariable UUID paymentId
    ) {
        Payment payment = paymentService.refundPayment(paymentId);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Payment refunded successfully",
                paymentMapper.toResponse(payment)
            )
        );
    }
}
