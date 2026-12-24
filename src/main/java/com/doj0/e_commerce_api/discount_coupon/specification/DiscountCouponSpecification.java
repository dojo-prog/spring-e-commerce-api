package com.doj0.e_commerce_api.discount_coupon.specification;

import java.time.LocalDate;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;
import com.doj0.e_commerce_api.discount_coupon.enums.DiscountType;

public class DiscountCouponSpecification {

    public static Specification<DiscountCoupon> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.like(cb.lower(root.get("code")), pattern);
        };
    }

    public static Specification<DiscountCoupon> hasType(DiscountType type) {
        return (root, query, cb) ->
            cb.equal(root.get("type"), type);
    }

    public static Specification<DiscountCoupon> active(boolean isActive) {
        return (root, query, cb) ->
            cb.equal(root.get("active"), isActive);
    }

    public static Specification<DiscountCoupon> validOn(LocalDate date) {
        return (root, query, cb) ->
            cb.and(
                cb.lessThanOrEqualTo(root.get("startDate"), date),
                cb.greaterThanOrEqualTo(root.get("endDate"), date)
            );
    }
}
