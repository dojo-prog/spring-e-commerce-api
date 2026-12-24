package com.doj0.e_commerce_api.discount_coupon_usage.dto.response;

import com.doj0.e_commerce_api.discount_coupon.dto.response.DiscountCouponReference;
import com.doj0.e_commerce_api.order.dto.response.OrderReference;
import com.doj0.e_commerce_api.user.dto.response.UserReference;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DiscountCouponUsageResponse {

    private UUID id;

    private DiscountCouponReference coupon;

    private UserReference user;

    private OrderReference order;

    private Instant usedAt;
}
