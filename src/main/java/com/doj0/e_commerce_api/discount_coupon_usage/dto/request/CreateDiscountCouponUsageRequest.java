package com.doj0.e_commerce_api.discount_coupon_usage.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateDiscountCouponUsageRequest {

    @NotNull(message = "Coupon ID is required")
    private UUID couponId;

    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotNull(message = "Order ID is required")
    private UUID orderId;
}
