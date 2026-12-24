package com.doj0.e_commerce_api.discount_coupon_usage.specification;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.discount_coupon_usage.entity.DiscountCouponUsage;

public class DiscountCouponUsageSpecification {

    public static Specification<DiscountCouponUsage> hasCoupon(UUID couponId) {
        return (root, query, cb) ->
            cb.equal(root.get("coupon").get("id"), couponId);
    }

    public static Specification<DiscountCouponUsage> hasUser(UUID userId) {
        return (root, query, cb) ->
            cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<DiscountCouponUsage> hasOrder(UUID orderId) {
        return (root, query, cb) ->
            cb.equal(root.get("order").get("id"), orderId);
    }

    public static Specification<DiscountCouponUsage> usedFrom(Instant usedFrom) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("usedAt"), usedFrom);
    }

    public static Specification<DiscountCouponUsage> usedTo(Instant usedTo) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("usedAt"), usedTo);
    }
}
