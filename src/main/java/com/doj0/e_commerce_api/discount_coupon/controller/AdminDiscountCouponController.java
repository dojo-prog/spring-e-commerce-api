package com.doj0.e_commerce_api.discount_coupon.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.discount_coupon.dto.request.CreateDiscountCouponRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.request.DiscountCouponSearchRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.request.UpdateDiscountCouponRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.response.DiscountCouponResponse;
import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;
import com.doj0.e_commerce_api.discount_coupon.mapper.DiscountCouponMapper;
import com.doj0.e_commerce_api.discount_coupon.service.AdminDiscountCouponService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/coupons")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminDiscountCouponController {

    private final AdminDiscountCouponService adminDiscountCouponService;
    private final DiscountCouponMapper discountCouponMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DiscountCouponResponse>>> getCoupons(
        @Valid @ModelAttribute DiscountCouponSearchRequest req
    ) {
        Page<DiscountCouponResponse> response = adminDiscountCouponService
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
        DiscountCoupon coupon = adminDiscountCouponService
            .getCouponById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Discount coupon retrieved successfully",
                discountCouponMapper.toResponse(coupon)
            )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DiscountCouponResponse>> createCoupon(
        @Valid @RequestBody CreateDiscountCouponRequest req
    ) {
        DiscountCoupon coupon = adminDiscountCouponService
            .createCoupon(req);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "Discount coupon created successfully",
                discountCouponMapper.toResponse(coupon)
            )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscountCouponResponse>> updateCoupon(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateDiscountCouponRequest req
    ) {
        DiscountCoupon coupon = adminDiscountCouponService
            .updateCoupon(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Discount coupon updated successfully",
                discountCouponMapper.toResponse(coupon)
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(
        @PathVariable UUID id
    ) {
        adminDiscountCouponService.deleteCoupon(id);

        return ResponseEntity.ok(
            ApiResponse.<Void>success(
                "Discount coupon deleted successfully"
            )
        );
    }
}
