package com.doj0.e_commerce_api.discount_coupon.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.discount_coupon.dto.request.DiscountCouponSearchRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.response.DiscountCouponResponse;
import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;
import com.doj0.e_commerce_api.discount_coupon.mapper.DiscountCouponMapper;
import com.doj0.e_commerce_api.discount_coupon.service.DiscountCouponService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class DiscountCouponController {

    private final DiscountCouponService discountCouponService;
    private final DiscountCouponMapper discountCouponMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DiscountCouponResponse>>> getCoupons(
        @Valid @ModelAttribute DiscountCouponSearchRequest req
    ) {
        Page<DiscountCouponResponse> response = discountCouponService
            .getCoupons(req)
            .map(discountCouponMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Discount coupons retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscountCouponResponse>> getCouponById(
        @PathVariable UUID id
    ) {
        DiscountCoupon coupon = discountCouponService.getCouponById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Discount coupon retrieved successfully",
                discountCouponMapper.toResponse(coupon)
            )
        );
    }
}
